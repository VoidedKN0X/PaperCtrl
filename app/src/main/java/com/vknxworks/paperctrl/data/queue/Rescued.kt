package com.vknxworks.paperctrl.data.queue

import com.vknxworks.paperctrl.data.api.ApiJson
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

    /**
     * The files waiting in [dir] that aren't in the list: it was damaged, or PaperCtrl was stopped before it was saved.
     * They come back as failed, so nothing is sent before you say so: where they were meant to go isn't known, and
     * Paperless may have them already. [head] gives the first bytes of a file, decrypted.
     */
    fun uploads(dir: File, known: Set<String>, message: String, head: (File) -> ByteArray): List<QueueItem> =
        dir.listFiles().orEmpty().filter { it.isDirectory && it.name !in known }.mapNotNull { folder ->
            val file = File(folder, "payload").takeIf { it.isFile } ?: return@mapNotNull null
            val (ending, type) = kindOf(runCatching { head(file) }.getOrDefault(ByteArray(0)))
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
