package com.vknxworks.paperctrl.ui.components

import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import com.vknxworks.paperctrl.ui.theme.CtrlColors
import com.vknxworks.paperctrl.ui.theme.CtrlShapes
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vknxworks.paperctrl.R

/** Yes/no question before something with consequences. [destructive] colours the confirm button red. */
@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
    dismiss: String? = null,
    onConfirm: () -> Unit,
) {
    // A confirmation of something that can't be undone: no other app's floating window over it.
    if (destructive) ShieldScreen(sensitiveData = false)
    CtrlAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        // Scrolls when large text or a phone on its side leaves too little room.
        text = { Text(body, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismiss ?: stringResource(R.string.cancel)) } },
    )
}

/**
 * A question or a small form. In a low window (a phone on its side) or with large text, title and text scroll together:
 * the title alone left no room for the text, or the text's end was out of reach.
 */
@Composable
fun CtrlAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    val low = text != null && with(LocalDensity.current) { fontScale >= 1.3f || LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            // Under each other when they don't fit beside each other. Material's own row lets a button of two lines touch the next.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), itemVerticalAlignment = Alignment.CenterVertically) {
                dismissButton?.invoke()
                confirmButton()
            }
        },
        title = title.takeUnless { low },
        text = if (low) ({ AllScrolls(title, text) }) else text,
        modifier = (if (low) Modifier.padding(horizontal = 16.dp) else Modifier).ctrlDialog(),
        // Wider on a low screen: more of the text is in sight, and a button's words stay together.
        properties = DialogProperties(usePlatformDefaultWidth = !low),
        shape = CtrlShapes.Sheet,
        containerColor = CtrlColors.Surface,
        titleContentColor = CtrlColors.Text,
        textContentColor = CtrlColors.Muted,
    )
}

@Composable
private fun AllScrolls(title: (@Composable () -> Unit)?, text: (@Composable () -> Unit)?) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        title?.let { CompositionLocalProvider(LocalContentColor provides CtrlColors.Text) { ProvideTextStyle(MaterialTheme.typography.headlineSmall, it) } }
        // A part of the text that scrolls by itself needs a limit here.
        Box(Modifier.heightIn(max = 4000.dp)) { text?.invoke() }
    }
}

/** Ctrl dialog edge: the 1dp card border around a 26dp-radius dialog. */
@Composable
fun Modifier.ctrlDialog(): Modifier = border(1.dp, CtrlColors.Outline, CtrlShapes.Sheet)

/** The one main action on a screen: an accent [CtrlButton]. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    container: Color = CtrlColors.Accent,
    content: Color = CtrlColors.OnAccent,
) {
    CtrlButton(text, onClick, modifier, icon = icon, enabled = enabled, container = container, content = content)
}
