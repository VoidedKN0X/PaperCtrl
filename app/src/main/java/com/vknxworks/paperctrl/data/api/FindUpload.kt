package com.vknxworks.paperctrl.data.api

import java.text.Normalizer
import java.time.OffsetDateTime
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/** What the server knows of an upload that it didn't answer. */
sealed interface Arrived {
    /** It is being processed, or was, by this task. */
    data class Task(val id: String) : Arrived

    /** It is in Paperless. */
    data class Document(val id: Int, val title: String?) : Arrived

    /** Nothing of it is there. */
    data object No : Arrived

    /** What the server says doesn't settle it. */
    data object Unclear : Arrived
}

/** A row of the tasks list. [created] is the server's time in milliseconds, null when it isn't there or can't be read. */
internal data class TaskRow(val id: String, val fileName: String?, val created: Long?)

/**
 * Whether the upload of [fileName], whose sending began at [sentAt] (this phone's time), arrived. [sums] are the checksums of
 * what was sent, [others] the tasks that belong to other uploads.
 *
 * The documents come first: Paperless keeps the checksum of each original (MD5 before version 3, SHA-256 since). Then the
 * tasks: there is one as soon as the server has the whole file. Its file name must be the same and it may not be older than
 * the upload. The server's clock counts, not the phone's.
 */
suspend fun PaperlessClient.findUpload(sentAt: Long, fileName: String, sums: List<String>, others: Set<String>): Arrived {
    for (sum in sums) {
        val found = (get("documents/", mapOf("checksum__iexact" to sum, "ordering" to "-added", "page_size" to "25", "fields" to "id,title,added")) as? JsonObject)
            ?.get("results") as? JsonArray ?: return Arrived.Unclear
        val since = since(sentAt)
        for (doc in found) {
            if (doc !is JsonObject) return Arrived.Unclear
            val id = (doc["id"] as? JsonPrimitive)?.intOrNull ?: return Arrived.Unclear
            // An older document with the same contents isn't this upload.
            val added = millis(doc.text("added"))
            if (added != null && since != null && added < since) continue
            // A server that doesn't know the filter lists every document, so the checksum is asked for again.
            val meta = get("documents/$id/metadata/") as? JsonObject ?: return Arrived.Unclear
            if (sums.none { it.equals(meta.text("original_checksum"), ignoreCase = true) }) continue
            return if (added == null || since == null) Arrived.Unclear else Arrived.Document(id, doc.text("title"))
        }
    }
    val rows = mutableListOf<TaskRow>()
    for (page in 1..MAX_PAGES) {
        val json = get("tasks/", mapOf("task_name" to "consume_file", "task_type" to "consume_file", "ordering" to "-date_created", "page_size" to "$PAGE", "page" to "$page"))
        val more = taskRows(json) ?: return Arrived.Unclear
        rows += more
        val since = since(sentAt)
        // Up to API 9 it is the whole list. Later it comes in pages, the newest first.
        if (json is JsonArray || more.size < PAGE || (since != null && more.any { it.created != null && it.created < since })) return whichTask(rows, fileName, since, others)
    }
    return Arrived.Unclear
}

/** [sentAt] on the server's clock, a little earlier because its header only knows whole seconds. */
private fun PaperlessClient.since(sentAt: Long): Long? = serverAhead?.let { sentAt + it - 5_000 }

internal fun taskRows(json: JsonElement): List<TaskRow>? {
    val list = json as? JsonArray ?: (json as? JsonObject)?.get("results") as? JsonArray ?: return null
    return list.map { row ->
        val task = row as? JsonObject ?: return null
        val name = task.text("task_file_name") ?: (task["input_data"] as? JsonObject)?.text("filename")
        TaskRow(task.text("task_id") ?: return null, name, millis(task.text("date_created")))
    }
}

internal fun whichTask(rows: List<TaskRow>, fileName: String, since: Long?, others: Set<String>): Arrived {
    val same = rows.filter { it.id !in others && it.fileName != null && plain(it.fileName) == plain(fileName) }
    val fresh = same.filter { it.created == null || since == null || it.created >= since }
    return when {
        fresh.isEmpty() -> Arrived.No
        fresh.size == 1 && since != null && fresh[0].created != null -> Arrived.Task(fresh[0].id)
        else -> Arrived.Unclear
    }
}

/** Paperless takes characters out of a file name that a file system may not like. */
private fun plain(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFC).filter { it.isLetterOrDigit() }.lowercase()

private fun millis(time: String?): Long? = time?.let { runCatching { OffsetDateTime.parse(it).toInstant().toEpochMilli() }.getOrNull() }

private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

private const val PAGE = 100
private const val MAX_PAGES = 5
