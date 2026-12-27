package com.vknxworks.paperctrl.ui.components

import android.content.Context
import com.vknxworks.paperctrl.R
import com.vknxworks.paperctrl.data.api.ErrorKind
import com.vknxworks.paperctrl.data.api.PaperlessException
import com.vknxworks.paperctrl.data.api.isTlsProblem
import java.io.IOException

/**
 * A sentence the user can act on. Paperless' own explanation is added for errors where it helps
 * (validation messages, an unexpected answer); connection details stay out of the way.
 */
fun Throwable.friendlyMessage(context: Context): String = when (this) {
    is PaperlessException -> {
        val base = when (kind) {
            ErrorKind.TOO_OLD -> context.getString(R.string.error_too_old_version, detail ?: "?")
            ErrorKind.PROXY_LOGIN -> context.getString(R.string.error_proxy_login, detail ?: "?")
            ErrorKind.HTTP_PUBLIC -> context.getString(R.string.error_http_public, detail ?: "?")
            ErrorKind.CHANGE_REDIRECTED -> context.getString(R.string.error_change_redirected, detail ?: "?")
            else -> context.getString(kind.message)
        }
        val showDetail = detail != null && kind in setOf(
            ErrorKind.BAD_CREDENTIALS, ErrorKind.FORBIDDEN, ErrorKind.SERVER, ErrorKind.UNEXPECTED, ErrorKind.TLS, ErrorKind.NOT_PAPERLESS,
        )
        if (showDetail) "$base\n\n$detail" else base
    }
    // Saving something encrypted failed: nothing to do with the server or the network.
    is java.security.GeneralSecurityException, is java.security.ProviderException, is com.vknxworks.paperctrl.data.auth.StorageBusyException -> context.getString(R.string.storage_no_save)
    is com.vknxworks.paperctrl.data.NotSavedException -> context.getString(R.string.error_not_saved)
    is com.vknxworks.paperctrl.data.NotErasedException -> context.getString(R.string.lock_erase_failed)
    is com.vknxworks.paperctrl.data.lock.LockStillOnException -> context.getString(R.string.lock_off_failed)
    is IOException -> context.getString(if (isTlsProblem(this)) R.string.error_tls else R.string.error_unreachable)
    else -> context.getString(R.string.error_unexpected)
}

/** [notDone] (what stayed as it was) with the reason; after no answer nobody knows whether it was done, and only that is said. */
fun Throwable.saysNotDone(context: Context, @androidx.annotation.StringRes notDone: Int): String {
    val why = friendlyMessage(context)
    return if (this is PaperlessException && kind == ErrorKind.NO_ANSWER) why else context.getString(notDone, why)
}
