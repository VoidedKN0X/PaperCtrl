package com.vknxworks.paperctrl.data.settings

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vknxworks.paperctrl.data.auth.LastList
import com.vknxworks.paperctrl.data.auth.savedServers
import com.vknxworks.paperctrl.R
import com.vknxworks.paperctrl.data.appDataStore
import com.vknxworks.paperctrl.data.save
import com.vknxworks.paperctrl.data.NotSavedException
import com.vknxworks.paperctrl.data.queue.PdfQuality
import com.vknxworks.paperctrl.scan.ScanFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

enum class ThemeChoice(@StringRes val label: Int) {
    SYSTEM(R.string.theme_system),
    DARK(R.string.theme_dark),
    LIGHT(R.string.theme_light),
    /** From early versions; the dark palette is pure black already, so it is no longer offered and reads as [DARK]. */
    BLACK(R.string.theme_black),
    ;

    /** What Android is told: one of UiModeManager's MODE_NIGHT_AUTO (0), MODE_NIGHT_NO (1), MODE_NIGHT_YES (2). */
    val nightMode: Int get() = when (this) { SYSTEM -> 0; LIGHT -> 1; DARK, BLACK -> 2 }

    companion object {
        /** The choices on offer in Settings. */
        val offered = listOf(SYSTEM, LIGHT, DARK)

        /**
         * Tells Android which theme this app wants. Android remembers it per app and applies it before the first
         * frame (splash, share sheet and lock screen included), so nothing is read from storage at start for it.
         */
        fun apply(context: android.content.Context, choice: ThemeChoice) {
            val ui = context.getSystemService(android.app.UiModeManager::class.java) ?: return
            runCatching { ui.setApplicationNightMode(choice.nightMode) }
        }
    }
}

/** How large and sharp scanned pages are in the PDF. */
enum class PdfQualityChoice(@StringRes val label: Int, val quality: PdfQuality) {
    COMPACT(R.string.quality_compact, PdfQuality(maxSidePx = 1754, jpegQuality = 72, dpi = 150)),
    STANDARD(R.string.quality_standard, PdfQuality(maxSidePx = 2339, jpegQuality = 82, dpi = 200)),
    HIGH(R.string.quality_high, PdfQuality(maxSidePx = 3508, jpegQuality = 88, dpi = 300)),
}

/** When the app lock asks again after you leave the app. */
enum class LockTimeout(@StringRes val label: Int, val millis: Long) {
    IMMEDIATELY(R.string.lock_again_immediately, 0L),
    MINUTE_1(R.string.lock_again_1m, 60_000L),
    MINUTES_5(R.string.lock_again_5m, 5 * 60_000L),
    MINUTES_15(R.string.lock_again_15m, 15 * 60_000L),
    HOUR_1(R.string.lock_again_1h, 60 * 60_000L),
    RESTART(R.string.lock_again_restart, -1L),
}

data class AppSettings(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    val dynamicColor: Boolean = false,
    /** Last filter picked in the scanner, used for new pages. */
    val scanFilter: ScanFilter = ScanFilter.ENHANCED,
    val autoCapture: Boolean = true,
    val pdfQuality: PdfQualityChoice = PdfQualityChoice.STANDARD,
    val documentsGrid: Boolean = false,
    val notifyAdded: Boolean = true,
    val notifyFailed: Boolean = true,
    val inboxDigest: Boolean = false,
    /** Notifications from Paperless through UnifiedPush (ntfy). */
    val pushEnabled: Boolean = false,
    val appLock: Boolean = false,
    val lockTimeout: LockTimeout = LockTimeout.IMMEDIATELY,
    /** "Hide in screenshots": FLAG_SECURE on every window (also blanks the recent-apps preview). */
    val hideScreenshots: Boolean = false,
    /** "Hide in recent apps": the recent-apps view shows a blank card. Screenshots still work. */
    val hideRecents: Boolean = false,
    /** "Live updates": open lists and documents check the server again every 30 seconds. */
    val liveUpdates: Boolean = true,
)

class SettingsRepository(private val context: Context, scope: CoroutineScope) {
    private object K {
        // A new name: the choice an early version stored under "theme" (before 0.6.0) must not come back by surprise.
        val theme = stringPreferencesKey("theme_choice")
        val dynamic = booleanPreferencesKey("dynamic_color")
        /** Left over from the optional stats removed in 0.3.3; deleted at start and on every save. */
        val legacy = listOf(booleanPreferencesKey("usage_stats"), booleanPreferencesKey("usage_stats_asked"))
        val scanFilter = stringPreferencesKey("scan_filter")
        val autoCapture = booleanPreferencesKey("auto_capture")
        val pdfQuality = stringPreferencesKey("pdf_quality")
        val documentsGrid = booleanPreferencesKey("documents_grid")
        val notifyAdded = booleanPreferencesKey("notify_added")
        val notifyFailed = booleanPreferencesKey("notify_failed")
        val inboxDigest = booleanPreferencesKey("inbox_digest")
        val pushEnabled = booleanPreferencesKey("push_enabled")
        val appLock = booleanPreferencesKey("app_lock")
        val lockTimeout = stringPreferencesKey("lock_timeout")
        val hideScreenshots = booleanPreferencesKey("hide_screenshots")
        val hideRecents = booleanPreferencesKey("hide_recents")
        val liveUpdates = booleanPreferencesKey("live_updates")
        /** The old single "Block screenshots" switch: turned on, it turns both switches on. */
        val legacySecureScreens = booleanPreferencesKey("secure_screens")
    }

    /** The copy of the list of servers. */
    internal val lastServers = LastList(java.io.File(context.noBackupFilesDir, "servers.copy"))

    /**
     * The settings and the servers. While they can't be read, the settings are the defaults with everything that hides something
     * on, and the servers aren't known: that is never "signed out". Nobody else reads or writes the file.
     */
    val safe = SafePrefs(
        context.appDataStore,
        java.io.File(context.filesDir, "datastore/paperctrl.preferences_pb"),
        usable = { p -> lastServers.usable(p[stringPreferencesKey("servers")], ::savedServers) },
    ) {
        it[K.hideScreenshots] = true
        it[K.hideRecents] = true
    }

    private val now = RealSettings(safe, scope) { it.toSettings() }
    val settings: StateFlow<AppSettings> = now.settings

    /** False while [settings] are only the careful ones. The servers are read after this, and without them nothing is sent. */
    val real: StateFlow<Boolean> = now.real

    init {
        // Delete what the removed optional stats stored, so nothing of them stays on the phone.
        scope.launch { runCatching { safe.save { p -> K.legacy.forEach { p.remove(it) } } } }
    }

    /** The stored settings as they're read and changed, without [settings]' placeholder defaults at start-up. Waits while they can't be read. */
    val stored: Flow<AppSettings> = safe.data.map { it.toSettings() }

    private fun Preferences.toSettings() = AppSettings(
        theme = enumOr(this[K.theme], ThemeChoice.SYSTEM),
        dynamicColor = this[K.dynamic] ?: false,
        scanFilter = enumOr(this[K.scanFilter], ScanFilter.ENHANCED),
        autoCapture = this[K.autoCapture] ?: true,
        pdfQuality = enumOr(this[K.pdfQuality], PdfQualityChoice.STANDARD),
        documentsGrid = this[K.documentsGrid] ?: false,
        notifyAdded = this[K.notifyAdded] ?: true,
        notifyFailed = this[K.notifyFailed] ?: true,
        inboxDigest = this[K.inboxDigest] ?: false,
        pushEnabled = this[K.pushEnabled] ?: false,
        appLock = this[K.appLock] ?: false,
        lockTimeout = enumOr(this[K.lockTimeout], LockTimeout.IMMEDIATELY),
        hideScreenshots = this[K.hideScreenshots] ?: this[K.legacySecureScreens] ?: false,
        hideRecents = this[K.hideRecents] ?: this[K.legacySecureScreens] ?: false,
        liveUpdates = this[K.liveUpdates] ?: true,
    )

    /** The saved settings, or null while they can't be read: never what only counts meanwhile. Waits for the first read. */
    suspend fun saved(): AppSettings? = safe.dataOrCautious.first().takeIf { it !== safe.cautious }?.toSettings()

    /**
     * For decisions that can't wait: the stored settings, or the careful ones while those can't be read.
     */
    suspend fun current(): AppSettings = safe.dataOrCautious.first().toSettings()

    /**
     * "Forgot PIN?": everything in the file goes, also what was set aside; the settings themselves are put back, without the
     * app lock. Throws, with nothing changed, when that isn't possible.
     */
    suspend fun wipe() {
        val saved = safe.dataOrCautious.first()
        try {
            safe.wipe()
        } catch (e: java.io.IOException) {
            throw NotSavedException(e)
        }
        if (saved !== safe.cautious) runCatching { update { saved.toSettings().copy(appLock = false) } }
    }

    /** Signed out of the last one: settings that were set aside may still hold a sign-in, so they go. Throws when they don't. */
    fun dropAsides() {
        val left = java.io.File(context.filesDir, "datastore").listFiles().orEmpty().filter { ".unreadable-" in it.name }.filterNot { it.delete() }
        if (left.isNotEmpty()) throw NotSavedException(java.io.IOException("can't delete ${left.first().name}"))
    }

    /** Something that couldn't be read was set aside: what is missing now may be in it, so nothing is cleaned up for that. */
    fun hasAside(): Boolean = java.io.File(context.filesDir, "datastore").list().orEmpty().any { ".unreadable-" in it }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        safe.save { p ->
            val s = transform(p.toSettings())
            p[K.theme] = s.theme.name
            p[K.dynamic] = s.dynamicColor
            K.legacy.forEach { p.remove(it) }
            p[K.scanFilter] = s.scanFilter.name
            p[K.autoCapture] = s.autoCapture
            p[K.pdfQuality] = s.pdfQuality.name
            p[K.documentsGrid] = s.documentsGrid
            p[K.notifyAdded] = s.notifyAdded
            p[K.notifyFailed] = s.notifyFailed
            p[K.inboxDigest] = s.inboxDigest
            p[K.pushEnabled] = s.pushEnabled
            p[K.appLock] = s.appLock
            p[K.lockTimeout] = s.lockTimeout.name
            p[K.hideScreenshots] = s.hideScreenshots
            p[K.hideRecents] = s.hideRecents
            p[K.liveUpdates] = s.liveUpdates
            p.remove(K.legacySecureScreens)
        }
    }

    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: default
}
