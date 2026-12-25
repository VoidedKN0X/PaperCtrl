package com.vknxworks.paperctrl.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import java.io.IOException

/** The phone couldn't save it, usually because its storage is full. What was saved before is still there. */
class NotSavedException(cause: Throwable) : Exception(cause)

/** Changes what PaperCtrl has saved, all of [change] or nothing. Not an IOException when that fails: those are about the server. */
suspend fun Context.savePrefs(change: suspend (MutablePreferences) -> Unit) {
    try {
        appDataStore.edit { change(it) }
    } catch (e: IOException) {
        throw NotSavedException(e)
    }
}
