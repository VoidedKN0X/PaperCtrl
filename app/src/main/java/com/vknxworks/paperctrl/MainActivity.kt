package com.vknxworks.paperctrl

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import android.view.WindowManager
import androidx.compose.runtime.LaunchedEffect
import com.vknxworks.paperctrl.notify.InboxDigestWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.vknxworks.paperctrl.notify.Push
import com.vknxworks.paperctrl.notify.Shortcuts
import com.vknxworks.paperctrl.ui.lock.AppLockGate
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.paperctrl.notify.Notifications
import com.vknxworks.paperctrl.ui.nav.AppRoot
import com.vknxworks.paperctrl.ui.theme.PaperCtrlTheme
import com.vknxworks.paperctrl.ui.theme.CTRL_BAR_SCRIM
import com.vknxworks.paperctrl.ui.components.ScreenPrivacy
import com.vknxworks.paperctrl.ui.components.WindowPrivacy
import com.vknxworks.paperctrl.ui.lock.lockCovering

class MainActivity : ComponentActivity() {
    private val newFile = com.vknxworks.paperctrl.data.NewFileAsked()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        newFile.restore(savedInstanceState)
        enableEdgeToEdge()
        val c = container
        handledIntents = savedInstanceState?.getStringArrayList("handled_intents").orEmpty()
        if (savedInstanceState == null || isNewIntent(intent)) {
            markHandled(intent)
            handleOpen(intent)
        }
        if (savedInstanceState == null) {
            Shortcuts.publish(this)
            Push.load(this)
            // Read the stored setting: the in-memory one may not be loaded this early.
            c.appScope.launch { InboxDigestWorker.schedule(applicationContext, c.settings.stored.first().inboxDigest) }
            // The theme chosen in Settings: Android keeps it by itself; this only puts it back after the app's data
            // was restored on a new phone (telling Android the mode it already has changes nothing).
            c.appScope.launch { com.vknxworks.paperctrl.data.settings.ThemeChoice.apply(applicationContext, c.settings.stored.first().theme) }
            // The home screen widget is gone: stop the background refresh an earlier version scheduled for it.
            c.appScope.launch { InboxDigestWorker.cancelLegacyWidgetWork(applicationContext) }
        }
        setContent {
            val settings by c.settings.settings.collectAsStateWithLifecycle()
            // Follow the device theme: light bar icons in dark mode, dark icons in light mode, over the
            // app background, edge to edge.
            val dark = isSystemInDarkTheme()
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            // "Hide in screenshots and recent apps", and always for signing in and the lock and PIN screens.
            // "Hide in recent apps" (off by default); with the app lock on, Recents always shows a blank
            // card, since a preview there would show documents without the PIN.
            val secure = settings.hideScreenshots || lockCovering(settings.appLock, c.vault) || ScreenPrivacy.forced > 0
            WindowPrivacy(this, secure, hideRecents = settings.hideRecents || settings.appLock || c.vault.enabled)
            PaperCtrlTheme(settings.theme, settings.dynamicColor) {
                AppLockGate { AppRoot() }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        markHandled(intent)
        handleOpen(intent)
    }

    // Intents already taken, kept across process death: a task whose process Android ended in the background comes
    // back with the intent that reopened it (a notification, a shortcut, a link) as its own, and that one must be
    // taken; one taken before the process ended must not be taken twice. Only a hash of each is kept.
    private var handledIntents: List<String> = emptyList()

    private fun intentKey(i: android.content.Intent): String {
        val raw = listOf(i.action, i.dataString, i.type, i.extras?.keySet()?.sorted()?.joinToString(",") { k -> "$k=${i.extras?.get(k)}" })
            .joinToString("|")
        return java.security.MessageDigest.getInstance("SHA-256").digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun isNewIntent(i: android.content.Intent?): Boolean =
        i != null && ((i.action != null && i.action != android.content.Intent.ACTION_MAIN) || i.hasExtra(Notifications.EXTRA_OPEN)) &&
            intentKey(i) !in handledIntents

    private fun markHandled(i: android.content.Intent?) {
        if (i != null) handledIntents = (handledIntents - intentKey(i) + intentKey(i)).takeLast(10)
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        newFile.save(outState)
        outState.putStringArrayList("handled_intents", ArrayList(handledIntents))
    }

    @Deprecated("Deprecated in Java")
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        newFile.opened(intent)
        @Suppress("DEPRECATION")
        super.startActivityForResult(intent, requestCode, options)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        val uri = newFile.result(data) ?: return
        val app = applicationContext
        container.appScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            // The sign-in can't be opened: that page stands in place of the whole app, so nothing is there to write the file.
            if (container.settings.saved() == null || container.sessions.cantOpen()) {
                com.vknxworks.paperctrl.data.ChosenFile.deleteIfEmpty(app.contentResolver, uri)
            }
        }
    }

    /** A notification asked for a particular screen (the upload queue). */
    private fun handleOpen(intent: Intent?) {
        intent?.getStringExtra(Notifications.EXTRA_OPEN)?.let { container.pendingOpen.value = it }
    }

    companion object {
        /** The app shortcuts (Scan, Inbox, Search): matches the intent filter in the manifest. */
        const val ACTION_OPEN = "com.vknxworks.paperctrl.OPEN"
    }
}
