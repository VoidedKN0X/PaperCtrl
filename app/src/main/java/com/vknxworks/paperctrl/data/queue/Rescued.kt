package com.vknxworks.paperctrl.data.queue

import com.vknxworks.paperctrl.data.api.ApiJson
import com.vknxworks.paperctrl.data.crypto.SealedFile
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.JsonArray
import java.io.File
import java.text.DateFormat
import java.util.Date

/** What can be saved of a list that is damaged, and of the files that waited in it. */
object Rescued {
    class Rows<T>(val rows: List<T>, /** All of the list was understood. */ val complete: Boolean)

    /** The rows of a saved list that can be read. One that can't costs only itself. */
    fun <T> rows(serializer: KSerializer<T>, text: String): Rows<T> {
        val all = runCatching { ApiJson.parseToJsonElement(text) as JsonArray }.getOrElse { return Rows(emptyList(), false) }
        val good = all.mapNotNull { runCatching { ApiJson.decodeFromJsonElement(serializer, it) }.getOrNull() }
        return Rows(good, good.size == all.size)
    }

    /** One of [files] is sealed and [open] opens it: the key is there, so what doesn't open beside it is damaged. */
    fun anyOpens(files: List<File>, open: (ByteArray) -> ByteArray?): Boolean =
        files.any { SealedFile.isSealed(it) && runCatching { open(it.readBytes()) != null }.getOrDefault(false) }

    private fun waiting(dir: File): List<File> = dir.listFiles().orEmpty().filter { it.isDirectory }.map { File(it, "payload") }

    /**
     * The upload queue saved in [dir]. Null when it is there and can't be read or opened now. When [open] does open one of
     * the files that wait in it, the key isn't what is missing: the list itself is damaged, and none of its rows are left.
     */
    fun queue(dir: File, open: (ByteArray) -> ByteArray?): Rows<QueueItem>? {
        val index = File(dir, "queue.json")
        if (!index.exists()) return Rows(emptyList(), true)
        val bytes = runCatching { index.readBytes() }.getOrNull() ?: return null
        val plain = if (!SealedFile.isSealed(bytes)) bytes else open(bytes)
            // Asked once more after that: the key may only have come in between.
            ?: if (anyOpens(waiting(dir), open)) open(bytes) ?: return Rows(emptyList(), false) else return null
        return rows(QueueItem.serializer(), String(plain, Charsets.UTF_8))
    }

    /**
     * What a queue that was set aside in [folder] can bring back: its list, and as failed the files that aren't in it. Null
     * while it can't be opened. Not complete: its list is damaged, and has to be kept.
     */
    fun aside(folder: File, message: String, open: (ByteArray) -> ByteArray?): Rows<QueueItem>? {
        val saved = queue(folder, open) ?: return null
        if (!saved.complete && !anyOpens(waiting(folder), open)) return null
        return Rows(saved.rows + uploads(folder, saved.rows.map { it.id }.toSet(), message, open), saved.complete)
    }

    /** Deletes [all] of it, also what comes after something that can't be deleted. False: something is left. */
    fun delete(all: List<File>): Boolean = all.map { it.deleteRecursively() }.all { it }

    /**
     * The files waiting in [dir] that aren't in the list: it was damaged, or PaperCtrl was stopped before it was saved.
     * They come back as failed, so nothing is sent before you say so: where they were meant to go isn't known, and
     * Paperless may have them already.
     */
    fun uploads(dir: File, known: Set<String>, message: String, open: (ByteArray) -> ByteArray?): List<QueueItem> =
        dir.listFiles().orEmpty().filter { it.isDirectory && it.name !in known }.mapNotNull { folder ->
            val file = File(folder, "payload").takeIf { it.isFile } ?: return@mapNotNull null
            val (ending, type) = kindOf(runCatching { start(file, open) }.getOrDefault(ByteArray(0)))
            val at = file.lastModified().takeIf { it > 0 } ?: System.currentTimeMillis()
            QueueItem(
                id = folder.name,
                serverId = "",
                fileName = "PaperCtrl ${DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(at))}$ending",
                mimeType = type,
                sizeBytes = file.length(),
                status = QueueStatus.FAILED,
                message = message,
                rescued = true,
                createdAt = at,
            )
        }.sortedBy { it.createdAt }

    private fun start(file: File, open: (ByteArray) -> ByteArray?): ByteArray =
        if (SealedFile.isSealed(file)) open(file.readBytes()) ?: ByteArray(0) else file.inputStream().use { it.readNBytes(16) }

    /** The name's ending and the type of a file that starts with [b]. */
    fun kindOf(b: ByteArray): Pair<String, String> {
        fun starts(vararg v: Int) = b.size >= v.size && v.indices.all { b[it] == v[it].toByte() }
        return when {
            starts(0x25, 0x50, 0x44, 0x46) -> ".pdf" to "application/pdf"
            starts(0xFF, 0xD8, 0xFF) -> ".jpg" to "image/jpeg"
            starts(0x89, 0x50, 0x4E, 0x47) -> ".png" to "image/png"
            starts(0x49, 0x49, 42, 0) || starts(0x4D, 0x4D, 0, 42) -> ".tif" to "image/tiff"
            starts(0x52, 0x49, 0x46, 0x46) && b.size >= 12 && String(b, 8, 4, Charsets.US_ASCII) == "WEBP" -> ".webp" to "image/webp"
            else -> "" to "application/octet-stream"
        }
    }
}
