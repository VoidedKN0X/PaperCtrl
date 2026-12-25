package com.vknxworks.paperctrl.ui.settings

import com.vknxworks.paperctrl.data.settings.ThemeChoice
import com.vknxworks.paperctrl.ui.theme.pulseBackground
import com.vknxworks.paperctrl.ui.theme.PulseAccent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.paperctrl.R
import com.vknxworks.paperctrl.container
import com.vknxworks.paperctrl.data.settings.AppSettings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import com.vknxworks.paperctrl.ui.theme.CtrlColors
import com.vknxworks.paperctrl.ui.theme.CtrlShapes
import com.vknxworks.paperctrl.data.settings.PdfQualityChoice
import com.vknxworks.paperctrl.notify.InboxDigestWorker
import com.vknxworks.paperctrl.notify.rememberNotificationsAllowed
import com.vknxworks.paperctrl.notify.rememberNotifyPermission
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.vknxworks.paperctrl.ui.components.GroupRow
import com.vknxworks.paperctrl.ui.nav.LocalNavigator
import com.vknxworks.paperctrl.ui.nav.NtfyRoute
import com.vknxworks.paperctrl.ui.lock.AppLock
import com.vknxworks.paperctrl.ui.lock.PinRequest
import com.vknxworks.paperctrl.ui.lock.findActivity
import com.vknxworks.paperctrl.data.lock.LockVault
import com.vknxworks.paperctrl.data.settings.LockTimeout
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.runtime.remember
import com.vknxworks.paperctrl.ui.components.Group
import com.vknxworks.paperctrl.ui.components.GroupChoice
import com.vknxworks.paperctrl.ui.components.GroupSwitch
import com.vknxworks.paperctrl.ui.components.ScreenTopBar
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vknxworks.paperctrl.data.settings.SettingsBackup
import com.vknxworks.paperctrl.data.settings.settingChanges
import com.vknxworks.paperctrl.ui.components.ConfirmDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val s by c.settings.settings.collectAsStateWithLifecycle()
    fun update(t: (AppSettings) -> AppSettings) { c.change { c.settings.update(t) } }
    val bioAvailable = remember { AppLock.biometricAvailable(context) }
    // Switches that notify only show "on" while PaperCtrl may actually show notifications.
    val (canNotify, setCanNotify) = rememberNotificationsAllowed()
    val askNotify = rememberNotifyPermission { setCanNotify(it) }
    /** Turns a notification switch on or off; turning one on asks for notifications when they're blocked. */
    fun notifySwitch(on: Boolean, change: (AppSettings) -> AppSettings) {
        update(change)
        if (on && !canNotify) askNotify()
    }

    fun toast(msg: String) = android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
    /** Settings read from a file, waiting for the "this will be replaced" confirmation. */
    var pendingImport by remember { mutableStateOf<AppSettings?>(null) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val text = SettingsBackup.encode(c.settings.stored.first())
                    (context.contentResolver.openOutputStream(uri, "wt") ?: error("no stream")).use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }.isSuccess
            }
            toast(context.getString(if (ok) R.string.backup_exported else R.string.backup_export_failed))
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val backup = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        // A settings file is tiny; anything bigger isn't one and isn't read further.
                        val bytes = input.readNBytes(SettingsBackup.MAX_BYTES + 1)
                        if (bytes.size > SettingsBackup.MAX_BYTES) null else SettingsBackup.decode(String(bytes, Charsets.UTF_8))
                    }
                }.getOrNull()
            }
            if (backup == null) {
                toast(context.getString(R.string.backup_not_ours))
                return@launch
            }
            val current = c.settings.stored.first()
            val after = backup.applyTo(current)
            if (settingChanges(current, after).isEmpty()) toast(context.getString(R.string.backup_nothing_to_change)) else pendingImport = after
        }
    }

    pendingImport?.let { after ->
        val changes = remember(after, s) { settingChanges(s, after) }
        val on = stringResource(R.string.settings_on)
        val off = stringResource(R.string.backup_off)
        val lines = changes.map { ch ->
            val from = ch.fromLabel?.let { stringResource(it) } ?: if (ch.from == true) on else off
            val to = ch.toLabel?.let { stringResource(it) } ?: if (ch.to == true) on else off
            stringResource(R.string.backup_change_line, stringResource(ch.title), from, to)
        }
        ConfirmDialog(
            stringResource(R.string.backup_import_title),
            stringResource(R.string.backup_import_confirm_body) + "\n\n" + lines.joinToString("\n"),
            stringResource(R.string.backup_import_confirm),
            onDismiss = { pendingImport = null },
            destructive = false,
        ) {
            pendingImport = null
            scope.launch { c.orSay {
                // Applied on top of what is stored now; the app lock and everything else outside the file stay as they are.
                c.settings.update { now ->
                    now.copy(
                        theme = after.theme,
                        scanFilter = after.scanFilter,
                        autoCapture = after.autoCapture,
                        pdfQuality = after.pdfQuality,
                        documentsGrid = after.documentsGrid,
                        notifyAdded = after.notifyAdded,
                        notifyFailed = after.notifyFailed,
                        inboxDigest = after.inboxDigest,
                        liveUpdates = after.liveUpdates,
                        hideScreenshots = now.hideScreenshots || after.hideScreenshots,
                        hideRecents = now.hideRecents || after.hideRecents,
                    )
                }
                InboxDigestWorker.schedule(context, after.inboxDigest)
                ThemeChoice.apply(context, after.theme)
                toast(context.getString(R.string.backup_imported))
            } }
        }
    }

    Scaffold(
        modifier = Modifier.pulseBackground(),
        contentWindowInsets = WindowInsets(0),
        containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
        topBar = { ScreenTopBar(stringResource(R.string.settings)) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
            Group(stringResource(R.string.settings_notifications)) {
                if (!canNotify) NotificationsBlockedRow(askNotify)
                GroupSwitch(stringResource(R.string.settings_notify_added), stringResource(R.string.settings_notify_added_body), s.notifyAdded && canNotify) { v ->
                    notifySwitch(v) { it.copy(notifyAdded = v) }
                }
                GroupSwitch(stringResource(R.string.settings_notify_failed), stringResource(R.string.settings_notify_failed_body), s.notifyFailed && canNotify) { v ->
                    notifySwitch(v) { it.copy(notifyFailed = v) }
                }
                GroupSwitch(stringResource(R.string.settings_digest), stringResource(R.string.settings_digest_body), s.inboxDigest && canNotify) { v ->
                    notifySwitch(v) { it.copy(inboxDigest = v) }
                    InboxDigestWorker.schedule(context, v)
                }
                GroupRow(
                    stringResource(R.string.ntfy_title),
                    stringResource(if (s.pushEnabled && canNotify) R.string.settings_on else R.string.settings_ntfy_body),
                    showChevron = true,
                    onClick = { nav.navigate(NtfyRoute) },
                )
            }

            val lockOn = c.vault.enabled
            Group(androidx.compose.ui.res.stringResource(R.string.pulse_appearance)) {
                GroupChoice(
                    stringResource(R.string.settings_theme),
                    ThemeChoice.offered.map { it to stringResource(it.label) },
                    s.theme.takeUnless { it == ThemeChoice.BLACK } ?: ThemeChoice.DARK,
                ) { v ->
                    update { it.copy(theme = v) }
                    ThemeChoice.apply(context, v)
                }
                GroupSwitch(
                    androidx.compose.ui.res.stringResource(R.string.pulse_wallpaper),
                    androidx.compose.ui.res.stringResource(R.string.pulse_wallpaper_subtitle),
                    checked = PulseAccent.enabled,
                    onChange = { PulseAccent.set(it) },
                )
                GroupSwitch(
                    androidx.compose.ui.res.stringResource(R.string.island_reduce_transparency),
                    androidx.compose.ui.res.stringResource(R.string.island_reduce_transparency_subtitle),
                    checked = PulseAccent.reduceTransparency,
                    onChange = { PulseAccent.changeReduceTransparency(it) },
                )
            }
            Group(
                stringResource(R.string.settings_privacy),
                footer = stringResource(R.string.settings_privacy_footer) +
                    (if (lockOn) "\n\n" + stringResource(R.string.settings_lock_background_note) else ""),
            ) {
                GroupSwitch(stringResource(R.string.settings_app_lock), stringResource(R.string.settings_app_lock_body), lockOn, icon = Icons.Outlined.Lock) { v ->
                    AppLock.request = if (v) PinRequest.ENABLE else PinRequest.DISABLE
                }
                if (lockOn) {
                    GroupRow(
                        stringResource(R.string.settings_change_pin),
                        stringResource(R.string.settings_change_pin_body, LockVault.PIN_MIN),
                        icon = Icons.Outlined.Password,
                        showChevron = true,
                        onClick = { AppLock.request = PinRequest.CHANGE },
                    )
                    GroupSwitch(
                        stringResource(R.string.settings_fingerprint),
                        stringResource(if (bioAvailable || c.vault.biometricEnabled) R.string.settings_fingerprint_body else R.string.settings_fingerprint_unavailable),
                        c.vault.biometricEnabled,
                        icon = Icons.Outlined.Fingerprint,
                    ) { on ->
                        if (!on) {
                            c.vault.disableBiometric()
                            return@GroupSwitch
                        }
                        val failed = context.getString(R.string.settings_fingerprint_failed)
                        val activity = context.findActivity()
                        val cipher = if (bioAvailable) c.vault.biometricEnrolCipher() else null
                        if (activity == null || cipher == null) {
                            android.widget.Toast.makeText(
                                context,
                                if (bioAvailable) failed else context.getString(R.string.settings_fingerprint_unavailable),
                                android.widget.Toast.LENGTH_SHORT,
                            ).show()
                            return@GroupSwitch
                        }
                        AppLock.biometricPrompt(
                            activity,
                            context.getString(R.string.lock_fingerprint_enrol_title),
                            context.getString(R.string.lock_fingerprint_enrol_subtitle),
                            cipher,
                        ) { unlocked ->
                            if (!c.vault.finishBiometricEnrol(unlocked)) {
                                android.widget.Toast.makeText(context, failed, android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    GroupChoice(
                        stringResource(R.string.settings_lock_again),
                        LockTimeout.entries.map { it to stringResource(it.label) },
                        s.lockTimeout,
                        icon = Icons.Outlined.Timer,
                    ) { v -> update { it.copy(lockTimeout = v) } }
                }
                GroupSwitch(
                    stringResource(R.string.hide_screenshots),
                    stringResource(R.string.hide_screenshots_subtitle),
                    s.hideScreenshots,
                    icon = Icons.Outlined.VisibilityOff,
                ) { v -> update { it.copy(hideScreenshots = v) } }
                GroupSwitch(
                    stringResource(R.string.hide_recents),
                    stringResource(R.string.hide_recents_subtitle),
                    s.hideRecents,
                    icon = Icons.Outlined.Layers,
                ) { v -> update { it.copy(hideRecents = v) } }
            }

            Group(stringResource(R.string.settings_documents)) {
                GroupSwitch(stringResource(R.string.settings_live_updates), stringResource(R.string.settings_live_updates_body), s.liveUpdates, icon = Icons.Outlined.Sync) { v ->
                    update { it.copy(liveUpdates = v) }
                }
            }

            Group(stringResource(R.string.settings_scanning), footer = stringResource(R.string.settings_quality_footer)) {
                GroupChoice(
                    stringResource(R.string.settings_quality),
                    PdfQualityChoice.entries.map { it to stringResource(it.label) },
                    s.pdfQuality,
                ) { v -> update { it.copy(pdfQuality = v) } }
                GroupSwitch(stringResource(R.string.settings_auto_capture), stringResource(R.string.settings_auto_capture_body), s.autoCapture) { v ->
                    update { it.copy(autoCapture = v) }
                }
            }

            Group(stringResource(R.string.backup_title), footer = stringResource(R.string.backup_footer)) {
                GroupRow(stringResource(R.string.backup_export), stringResource(R.string.backup_export_body), icon = Icons.Outlined.Upload, onClick = {
                    AppLock.expectReturn()
                    runCatching { exporter.launch("paperctrl-settings-${java.time.LocalDate.now()}.json") }
                        .onFailure { toast(context.getString(R.string.backup_no_file_app)) }
                })
                GroupRow(stringResource(R.string.backup_import), stringResource(R.string.backup_import_body), icon = Icons.Outlined.Download, onClick = {
                    AppLock.expectReturn()
                    runCatching { importer.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
                        .onFailure { toast(context.getString(R.string.backup_no_file_app)) }
                })
            }
        }
    }
}

/**
 * Shown while Android blocks PaperCtrl's notifications: upload progress, results, the inbox reminder and
 * ntfy pushes can't appear. Allow shows Android's dialog, or PaperCtrl's notification settings once the
 * dialog doesn't show any more.
 */
@Composable
internal fun NotificationsBlockedRow(onAllow: () -> Unit) {
    GroupRow(
        stringResource(R.string.notifications_blocked),
        stringResource(R.string.notifications_blocked_body),
        icon = Icons.Outlined.NotificationsOff,
        iconTint = MaterialTheme.colorScheme.error,
        onClick = onAllow,
        trailing = {
            Box(
                Modifier.clip(CtrlShapes.Control).background(CtrlColors.Accent).clickable(role = Role.Button, onClick = onAllow)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) { Text(stringResource(R.string.notifications_allow), style = MaterialTheme.typography.labelLarge, color = CtrlColors.OnAccent) }
        },
    )
}
