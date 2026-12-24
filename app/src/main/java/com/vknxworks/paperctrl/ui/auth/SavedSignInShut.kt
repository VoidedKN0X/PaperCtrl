package com.vknxworks.paperctrl.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vknxworks.paperctrl.R
import com.vknxworks.paperctrl.ui.components.CtrlButton
import com.vknxworks.paperctrl.ui.theme.CtrlColors
import kotlinx.coroutines.launch

/**
 * Instead of the first sign-in page: you were signed in to [server], and the saved sign-in can't be opened. [busy]: the
 * phone's secure storage only doesn't answer now. [others] are the other saved accounts (key and name).
 */
@Composable
fun SavedSignInShut(
    server: String,
    busy: Boolean,
    others: List<Pair<String, String>>,
    onRetry: suspend () -> Unit,
    onOpen: suspend (String) -> Unit,
    onSignIn: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var trying by remember { mutableStateOf(false) }
    // Still here after "Try again": when it opened, this page is gone.
    var still by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(32.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 400.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Outlined.Lock, null, Modifier.size(40.dp), tint = CtrlColors.AccentText)
            Text(stringResource(R.string.signin_shut_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(
                stringResource(if (busy) R.string.signin_shut_busy else R.string.signin_shut_lost, server),
                style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted, textAlign = TextAlign.Center,
            )
            if (still) Text(stringResource(R.string.signin_shut_still), style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Error, textAlign = TextAlign.Center)
            CtrlButton(
                stringResource(R.string.signin_shut_retry),
                {
                    trying = true
                    still = false
                    scope.launch {
                        onRetry()
                        trying = false
                        still = true
                    }
                },
                Modifier.fillMaxWidth(),
                enabled = !trying,
            )
            TextButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.signin_shut_again), color = CtrlColors.AccentText) }
            others.forEach { (key, name) ->
                TextButton(onClick = { scope.launch { onOpen(key) } }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.signin_shut_other, name), color = CtrlColors.Muted, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
