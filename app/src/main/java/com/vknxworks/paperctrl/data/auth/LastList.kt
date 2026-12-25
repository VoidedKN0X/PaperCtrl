package com.vknxworks.paperctrl.data.auth

import com.vknxworks.paperctrl.data.NotSavedException
import com.vknxworks.paperctrl.data.crypto.SealedFile
import java.io.File
import java.io.IOException

/**
 * The list of servers as it was last saved, kept beside the settings file. A settings file that was cut off can look like a good
 * one without the list, and "no list" must not look like "signed out". The secrets in it are encrypted just as they are in
 * the settings.
 */
class LastList(private val file: File) {
    fun read(): String? = runCatching { file.readText() }.getOrNull()

    /** After the settings were saved with [text]. An older one never stays: it may hold a sign-in you removed. */
    fun keep(text: String) {
        if (read() == text) return
        File(file.path + ".tmp").delete()
        runCatching { SealedFile.writeAtomic(file, File(file.path + ".tmp"), text.toByteArray()) }.onFailure { file.delete() }
    }

    /** False when it is still there. */
    fun forget(): Boolean {
        file.delete()
        return !file.exists()
    }

    /**
     * Every change of the list: [save] writes it to the settings, as [text]. The copy goes first and comes back after that,
     * so it is always the very list that is saved, or not there. Stopped anywhere in between, what was signed out, or not
     * sealed yet, can't come back from it: the next start makes a new copy from the settings. When it can't go, nothing is
     * changed. [save] says whether there may be a copy; without a [text] there is none (everything is forgotten).
     */
    suspend fun change(text: String?, save: suspend () -> Boolean) {
        val before = read()
        if (!forget()) throw NotSavedException(IOException("can't replace ${file.name}"))
        val mayKeep = try {
            save()
        } catch (e: NotSavedException) {
            // Nothing was changed.
            before?.let(::keep)
            throw e
        }
        if (mayKeep && text != null) keep(text)
    }

    /** [damaged]: what the settings have and can't be read. [fromCopy]: the settings had none, or that. */
    class Found<T>(val list: List<T>, val damaged: String?, val fromCopy: Boolean)

    /**
     * What is saved: [saved] from the settings, or else the copy. [mayKeep] is false while a lock from before the PIN is on:
     * it is one of the settings, so without them nothing would stand before what is in the copy.
     */
    fun <T> find(saved: String?, mayKeep: Boolean, decode: (String) -> List<T>): Found<T> {
        val good = saved?.let { runCatching { decode(it) }.getOrNull() }
        if (saved != null && good != null) {
            if (mayKeep) keep(saved) else forget()
            return Found(good, null, fromCopy = false)
        }
        val last = read()?.let { runCatching { decode(it) }.getOrNull() }.orEmpty()
        return Found(last, saved, fromCopy = last.isNotEmpty())
    }
}
