package com.vknxworks.paperctrl.data

import androidx.datastore.preferences.core.MutablePreferences
import com.vknxworks.paperctrl.data.settings.SafePrefs
import java.io.IOException

/** The phone couldn't save it, usually because its storage is full. What was saved before is still there. */
class NotSavedException(cause: Throwable) : Exception(cause)

/** "Forgot PIN?" couldn't delete everything: the app lock is still on, and it can be done again. */
class NotErasedException : Exception()

/** Changes what PaperCtrl has saved, all of [change] or nothing. Not an IOException when that fails: those are about the server. */
suspend fun SafePrefs.save(change: suspend (MutablePreferences) -> Unit) {
    try {
        edit { change(it) }
    } catch (e: IOException) {
        throw NotSavedException(e)
    }
}
