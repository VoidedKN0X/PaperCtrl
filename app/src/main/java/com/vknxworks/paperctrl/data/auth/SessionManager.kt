package com.vknxworks.paperctrl.data.auth

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vknxworks.paperctrl.data.api.ApiJson
import com.vknxworks.paperctrl.data.api.MAX_API_VERSION
import com.vknxworks.paperctrl.data.api.PaperlessClient
import com.vknxworks.paperctrl.data.save
import com.vknxworks.paperctrl.data.settings.SettingsRepository
import com.vknxworks.paperctrl.data.lock.LockVault
import com.vknxworks.paperctrl.data.lock.SealNow
import com.vknxworks.paperctrl.data.net.CleartextPolicy
import com.vknxworks.paperctrl.data.net.PinnedTrust
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import java.util.UUID

/** A saved Paperless-ngx server and the account used on it. The token never leaves the Keystore-encrypted store. */
@Serializable
data class Server(
    val id: String,
    /** Main address, used anywhere (usually the HTTPS domain). Ends in "/". */
    val url: String,
    /** Optional home-network address. Only used while the user has picked it ([useLan]). Ends in "/". */
    val lanUrl: String? = null,
    /**
     * True when the user picked the home-network address. PaperCtrl never changes this by itself;
     * servers saved by older versions don't have it and stay on the main address.
     */
    val useLan: Boolean = false,
    val username: String,
    val displayName: String = username,
    val userId: Int = 0,
    val isSuperuser: Boolean = false,
    /** API token, encrypted with the Android Keystore. */
    val tokenEnc: String,
    /** Certificates the user confirmed by fingerprint, by origin ("https://host:port" → SHA-256). */
    val pins: Map<String, String> = emptyMap(),
    val apiVersion: Int = MAX_API_VERSION,
    val serverVersion: String? = null,
) {
    val host: String get() = url.toHttpUrlOrNull()?.host ?: url

    /** The address the user picked: the home-network one when chosen (and saved), otherwise the main one. */
    val activeUrl: String get() = lanUrl?.takeIf { useLan } ?: url
    val usesLan: Boolean get() = useLan && lanUrl != null
    fun isEncrypted(address: String = url) = address.startsWith("https://", ignoreCase = true)
}

/** The server in use and a client for the address the user picked for it. */
data class ActiveSession(val server: Server, val client: PaperlessClient, val viaLan: Boolean) {
    val address: String get() = client.baseUrl
}

/** A saved token that can't be opened. [busy]: the phone's secure storage only doesn't answer now; otherwise its key is lost. */
data class ShutSignIn(val server: Server, val busy: Boolean)

/** See [SessionManager.cantOpen]. [none]: the list was read, and there is no server in it. */
internal suspend fun cantOpen(active: Flow<ActiveSession?>, shut: Flow<ShutSignIn?>, none: Flow<Boolean>): Boolean =
    combine(active, shut, none) { a, s, n -> if (a != null) false else if (n || s != null && !s.busy) true else null }.filterNotNull().first()

/** The list as it is saved. Throws when it is damaged. */
internal fun savedServers(text: String): List<Server> = ApiJson.decodeFromString(ListSerializer(Server.serializer()), text)

/**
 * Saved servers and the active one. Each server is reached on the address the user picked (main or
 * home-network); the app never probes addresses or switches between them on its own.
 */
class SessionManager(
    private val context: Context,
    private val settings: SettingsRepository,
    private val baseHttp: OkHttpClient,
    private val vault: LockVault,
    private val scope: CoroutineScope,
) {
    val connector = ServerConnector(baseHttp)

    private val safe = settings.safe
    private val serversKey = stringPreferencesKey("servers")
    private val activeKey = stringPreferencesKey("active_server")

    /** The setting of the lock from before the PIN. See [LastList.find]. */
    private val oldLockKey = booleanPreferencesKey("app_lock")
    private val last = settings.lastServers

    /** The list came from the copy, and couldn't be saved in the settings yet. */
    private var rescued = false

    private fun mayKeep(prefs: Preferences) = vault.enabled || prefs[oldLockKey] != true
    private val mutex = Mutex()

    private val _servers = MutableStateFlow<List<Server>>(emptyList())
    val servers: StateFlow<List<Server>> = _servers.asStateFlow()

    private val _active = MutableStateFlow<ActiveSession?>(null)
    val active: StateFlow<ActiveSession?> = _active.asStateFlow()

    private val _shut = MutableStateFlow<ShutSignIn?>(null)

    /** The chosen server's token can't be opened, and so there is no session. It stays saved until you sign in again. */
    val shut: StateFlow<ShutSignIn?> = _shut.asStateFlow()

    private val texts = SavedTexts(
        KeystoreCrypto,
        object : Sealer {
            override val isOpen get() = vault.isOpen
            override fun isSealed(plain: String) = LockVault.isSealed(plain)
            override fun seal(plain: String) = vault.seal(plain)
            override fun open(sealed: String) = vault.open(sealed)
        },
    )

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    /**
     * Waits until the sign-in is open (false), or can't be opened or was in a list that is damaged (true: no page of the app
     * is shown then). While the app is locked and while the phone's key is busy neither is known: it goes on waiting, so
     * that nothing is deleted on a guess.
     */
    suspend fun cantOpen(): Boolean = cantOpen(_active, _shut, _ready.map { it && _servers.value.isEmpty() })

    /** One OkHttp client per set of trust settings; they share the base client's connection pool. */
    private val clients = mutableMapOf<String?, OkHttpClient>()

    /** The server last chosen as active, kept so the session can be opened again after unlocking. */
    @Volatile private var activeId: String? = null

    /** A saved list of servers that couldn't be read. */
    @Volatile private var damaged: String? = null

    private suspend fun load() {
        // Not with the mutex: this waits while the settings can't be read, and "Forgot PIN?" has to work then too.
        // And for the settings themselves: they say how something is loaded, and with a session things are loaded.
        settings.real.first { it }
        mutex.withLock {
            if (_ready.value) return
            val prefs = safe.data.first()
            val found = last.find(prefs[serversKey], mayKeep(prefs), ::savedServers)
            // Damaged: kept, or the next change would take its place. With a full storage, together with that change.
            damaged = found.damaged
            found.damaged?.let { saved -> runCatching { safe.save { it.keepAside(ASIDE, saved, System.currentTimeMillis()) } } }
            val list = found.list
            rescued = found.fromCopy && runCatching { write(list, prefs[activeKey]) }.isFailure
            _servers.value = list
            val server = list.firstOrNull { it.id == prefs[activeKey] } ?: list.firstOrNull()
            activeId = server?.id
            // With the app lock on, the token can only be decrypted after unlocking; onUnlocked() opens it then.
            if (server != null && !(vault.enabled && !vault.isOpen)) {
                runCatching { sealAll() }
                withContext(Dispatchers.IO) { activate(server(server.id) ?: server) }
            }
            _ready.value = true
        }
    }

    /** A list of servers couldn't be read once and is kept aside: one that is missing here may be in it. */
    suspend fun mayMissSome(): Boolean = safe.data.first().asMap().keys.any { it.name.startsWith(ASIDE) }

    /** Whether a token saved now is sealed with the app lock. Asked with [mutex] held, until the token is saved. */
    val sealNow = SealNow { vault.enabled }

    /** Encrypts a token for saving: with the Keystore, and also with the app lock's key when it's on. Call with [mutex] held. */
    private fun storeToken(token: String): String = texts.write(token, seal = sealNow()).orEmpty()

    private fun none() {
        _active.value = null
        _shut.value = null
    }

    /** "Try again": opens the chosen server once more. */
    suspend fun retry() = mutex.withLock { openShut() }

    private suspend fun openShut() {
        val id = _shut.value?.server?.id ?: return
        val server = server(id) ?: _servers.value.firstOrNull() ?: return
        withContext(Dispatchers.IO) { activate(server) }
    }

    /** The phone's secure storage was busy: asked again by itself, further and further apart. */
    private var asking: Job? = null

    // Below everything above: load() runs on another thread, and must not find one of them missing.
    init {
        scope.launch { load() }
    }

    private fun askAgain() {
        if (asking?.isActive == true) return
        asking = scope.launch {
            for (pause in PAUSES) {
                delay(pause)
                mutex.withLock { if (!sealedShut && _shut.value?.busy == true) openShut() }
                if (_shut.value?.busy != true) break
            }
        }
    }

    /** True while the app lock keeps the tokens encrypted (locked, key wiped). */
    val sealedShut: Boolean get() = vault.enabled && !vault.isOpen

    /** The app locked: drop the open session (and its token) until the next unlock. */
    fun onLocked() {
        if (!vault.enabled) return
        none()
    }

    /** The app unlocked: decrypt the token and open the session again, before the screens show. */
    fun onUnlocked() {
        if (_active.value != null) return
        val list = _servers.value
        val server = list.firstOrNull { it.id == activeId } ?: list.firstOrNull() ?: return
        activate(server)
    }

    /**
     * The app lock was turned on, or the app was unlocked: encrypt every saved token that isn't sealed yet
     * with the lock's key too. On unlock this finishes the job if PaperCtrl was stopped right after the lock
     * was turned on, before the tokens were sealed. Only while unlocked; tokens already sealed stay as they are.
     */
    suspend fun sealTokens(): Unit = mutex.withLock { sealAll() }

    /**
     * Saves every token the way it should be now: sealed with the app lock's key when that is on, and with a key of today.
     * One that can't be opened or sealed now stays as it is and doesn't keep the others from it. Call with [mutex] held.
     */
    private suspend fun sealAll() {
        if (sealedShut) return
        val seal = sealNow()
        save(_servers.value.map { s -> runCatching { s.with(texts.again(s.tokenEnc, seal)) }.getOrDefault(s) })
    }

    /**
     * The app lock is being turned off (while unlocked): back to Keystore-only encryption. Throws when that can't be done
     * now; the lock has to stay on then, or the tokens would be lost with it.
     */
    suspend fun unsealTokens() = mutex.withLock {
        save(_servers.value.map { s -> s.with(texts.again(s.tokenEnc, seal = false)) })
    }

    private fun Server.with(text: String?) = if (text == null || text == tokenEnc) this else copy(tokenEnc = text)

    /** The same servers with their tokens saved another way. */
    private suspend fun save(list: List<Server>) {
        if (list == _servers.value) return
        persist(list, activeId)
        _active.value?.let { a -> list.firstOrNull { it.id == a.server.id }?.let { _active.value = a.copy(server = it) } }
    }

    /** "Forgot PIN?": every server goes, also a list that couldn't be read. [wipe] throws when that isn't possible. */
    suspend fun forgetAll(wipe: suspend () -> Unit) = mutex.withLock {
        last.change(null) { wipe(); false }
        rescued = false
        none()
        damaged = null
        activeId = null
        _servers.value = emptyList()
        _ready.value = true
    }

    /** The saved servers, also while the settings can't be read: for "Forgot PIN?", which has to know what there is. */
    fun knownIds(): List<String> =
        _servers.value.ifEmpty { last.find(null, mayKeep = true, ::savedServers).list }.map { it.id }

    /** Waits until the saved servers have been read. False: they can't be now. */
    suspend fun readyOrNot(): Boolean = combine(_ready, safe.unreadable) { ready, not -> if (ready) true else if (not) false else null }.filterNotNull().first()

    /** Waits until saved servers have been loaded (background work can start before the UI). */
    suspend fun awaitReady() {
        ready.first { it }
    }

    fun server(id: String): Server? = _servers.value.firstOrNull { it.id == id }

    /**
     * A client for [serverId] on the address the user picked for it: the active session's, or a new
     * one for another saved server. Null when the server was removed or its token can't be opened now
     * (it may be later: nothing is thrown away for it).
     */
    fun clientFor(serverId: String): PaperlessClient? {
        _active.value?.let { if (it.server.id == serverId) return it.client }
        val s = server(serverId) ?: return null
        val token = (texts.read(s.tokenEnc) as? Secret.Text)?.value ?: return null
        CleartextPolicy.allowServer(s.activeUrl)
        return client(s, s.activeUrl, token)
    }

    /**
     * A call for an image request (thumbnails). Requests to the active server's address go through
     * its own client (pinned certificate) with its token; anything else gets the base client and no
     * credentials.
     */
    fun imageCall(request: okhttp3.Request): okhttp3.Call {
        val s = _active.value
        if (s != null && request.url.toString().startsWith(s.client.baseUrl)) return s.client.http.newCall(s.client.authorize(request))
        return baseHttp.newCall(request)
    }

    /** OkHttp client that trusts the system's CAs plus the one certificate pinned for [origin] (if any). */
    fun httpFor(server: Server, address: String): OkHttpClient {
        val pin = server.pins[originOf(address)]
        return synchronized(clients) {
            clients.getOrPut(pin) {
                val trust = PinnedTrust(pin)
                baseHttp.newBuilder()
                    .sslSocketFactory(trust.sslSocketFactory, trust.trustManager)
                    .hostnameVerifier(trust.hostnameVerifier)
                    .build()
            }
        }
    }

    /**
     * Saves a verified sign-in (replacing an earlier one for the same address and user) and makes it
     * the active server. [lanUrl] and [pins] come from the setup screen, already verified.
     */
    suspend fun save(connected: Connected, lanUrl: String?, pins: Map<String, String>): Server = mutex.withLock {
        val user = connected.settings.user
        val existing = _servers.value.firstOrNull { it.url == connected.baseUrl && it.username == user.username }
        val relevantOrigins = listOfNotNull(connected.baseUrl, lanUrl).map(::originOf).toSet()
        val server = Server(
            id = existing?.id ?: UUID.randomUUID().toString(),
            url = connected.baseUrl,
            lanUrl = lanUrl,
            // A new sign-in starts on the main address; signing in again keeps the address the user picked.
            useLan = existing?.useLan == true && lanUrl != null && existing.lanUrl == lanUrl,
            username = user.username,
            displayName = user.displayName,
            userId = user.id,
            isSuperuser = user.isSuperuser,
            tokenEnc = storeToken(connected.token),
            pins = pins.filterKeys { it in relevantOrigins },
            apiVersion = connected.apiVersion,
            serverVersion = connected.serverVersion,
        )
        val updated = _servers.value.filterNot { it.id == server.id } + server
        persist(updated, server.id)
        activate(server)
        server
    }

    suspend fun switchTo(id: String) = mutex.withLock {
        val server = _servers.value.firstOrNull { it.id == id } ?: return@withLock
        safe.save { it[activeKey] = id }
        withContext(Dispatchers.IO) { activate(server) }
    }

    /**
     * Makes [useLan] the address used for server [id] (home-network address when true, main address
     * when false) and keeps it until the user picks again. Ignored for a server without a home address.
     */
    suspend fun useAddress(id: String, useLan: Boolean) {
        mutex.withLock {
            val current = _servers.value.firstOrNull { it.id == id } ?: return
            if (useLan && current.lanUrl == null) return
            if (current.useLan == useLan) return
            val updated = current.copy(useLan = useLan)
            val activeId = _active.value?.server?.id
            persist(_servers.value.map { if (it.id == id) updated else it }, activeId)
            if (activeId == id) activate(updated)
        }
    }

    /** Forgets a server and its token on this phone. The token itself stays valid on the server. */
    suspend fun remove(id: String) {
        mutex.withLock {
            val remaining = _servers.value.filterNot { it.id == id }
            val stillActive = _active.value?.server?.takeIf { it.id != id }
            val next = stillActive ?: remaining.firstOrNull()
            persist(remaining, next?.id, signedOut = true)
            when {
                next == null -> none()
                stillActive == null -> activate(next)
                else -> Unit
            }
        }
    }

    /** Refreshes the saved name, rights and version after the server reports them again. */
    suspend fun refreshDetails(id: String, displayName: String, isSuperuser: Boolean, serverVersion: String?) {
        mutex.withLock {
            val current = _servers.value.firstOrNull { it.id == id } ?: return
            val updated = current.copy(
                displayName = displayName,
                isSuperuser = isSuperuser,
                serverVersion = serverVersion ?: current.serverVersion,
            )
            if (updated == current) return
            persist(_servers.value.map { if (it.id == id) updated else it }, _active.value?.server?.id)
            val session = _active.value
            if (session != null && session.server.id == id) _active.value = session.copy(server = updated)
        }
    }

    private fun activate(server: Server) {
        activeId = server.id
        val token = texts.read(server.tokenEnc)
        if (token !is Secret.Text) {
            // Nothing is thrown away: it may open again later, and otherwise the user signs in again.
            val shut = (token as? Secret.Unreadable)?.let { ShutSignIn(server, it.busy) }
            _shut.value = shut
            _active.value = null
            if (shut?.busy == true) askAgain()
            return
        }
        // Reconnects always use the saved address and scheme; never switch an https server to http.
        val address = server.activeUrl
        CleartextPolicy.allowServer(address)
        _active.value = ActiveSession(server, client(server, address, token.value), viaLan = server.usesLan)
        _shut.value = null
    }

    private fun client(server: Server, address: String, token: String) =
        PaperlessClient(address, token, server.apiVersion, httpFor(server, address))

    /** [signedOut]: you signed out yourself. With the last one what was set aside goes too: no other sign-in can be in it any more. */
    private suspend fun persist(list: List<Server>, activeId: String?, signedOut: Boolean = false) {
        // Not cut off halfway when the screen that asked for it is closed.
        withContext(NonCancellable) {
            val none = signedOut && list.isEmpty()
            if (none) withContext(Dispatchers.IO) { settings.dropAsides() }
            // Saved before the copy goes, or a stop in between would lose it.
            if (rescued) write(_servers.value, activeId)
            rescued = false
            last.change(encode(list)) { write(list, activeId, dropAsides = none) }
            damaged = null
            _servers.value = list
            this@SessionManager.activeId = activeId
        }
    }

    private fun encode(list: List<Server>) = ApiJson.encodeToString(ListSerializer(Server.serializer()), list)

    /** Into the settings only. When that fails, everything stays as it was. True: there may be a copy, see [LastList.find]. */
    private suspend fun write(list: List<Server>, activeId: String?, dropAsides: Boolean = false): Boolean {
        var mayKeep = false
        safe.save { prefs ->
            if (dropAsides) prefs.dropAsides(ASIDE) else damaged?.let { prefs.keepAside(ASIDE, it, System.currentTimeMillis()) }
            prefs[serversKey] = encode(list)
            mayKeep = mayKeep(prefs)
            if (activeId != null) prefs[activeKey] = activeId else prefs.remove(activeKey)
        }
        return mayKeep
    }

    private companion object {
        /** A list of servers that couldn't be read is kept under this name and the time. */
        const val ASIDE = "servers_unreadable_"
        val PAUSES = listOf(300L, 1_000L, 4_000L, 15_000L, 60_000L, 300_000L)
    }
}

/** Keeps a list that can't be read under a name of its own. Once: it is found again at every start until another list is saved. */
internal fun androidx.datastore.preferences.core.MutablePreferences.keepAside(name: String, saved: String, now: Long) {
    if (asMap().none { (key, text) -> key.name.startsWith(name) && text == saved }) this[stringPreferencesKey(name + now)] = saved
}

internal fun androidx.datastore.preferences.core.MutablePreferences.dropAsides(name: String) {
    asMap().keys.filter { it.name.startsWith(name) }.forEach { remove(it) }
}
