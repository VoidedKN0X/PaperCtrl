package com.vknxworks.paperctrl.data.api

import com.vknxworks.paperctrl.ui.document.DocEdit
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/*
 * Saving changes to a document. Paperless replaces its whole list of tags, custom fields or permissions with what it is
 * sent, and a workflow or somebody else may have changed the document since it was opened here. So it is read again
 * right before saving, and only what was changed here is put on top of that.
 */

/** The document as Paperless has it now, unread by the app's own classes: these fill in what is missing. */
suspend fun PaperlessClient.documentNow(id: Int): JsonObject =
    get("documents/$id/", mapOf("full_perms" to "true")) as? JsonObject ?: throw PaperlessException(ErrorKind.UNEXPECTED)

/** Puts what changed from [before] to [after] on top of the document as it is now; [without]: tags to take off as well. */
suspend fun PaperlessClient.saveChanges(id: Int, before: DocEdit, after: DocEdit, without: Collection<Int> = emptyList()): Document {
    val now = documentNow(id)
    val patch = changes(before, after, now, without)
    return if (patch.isEmpty()) ApiJson.decodeFromJsonElement(Document.serializer(), now) else updateDocument(id, patch)
}

/** What to send for that: only the fields that were changed here. Throws when Paperless didn't name what a changed list has now. */
fun changes(before: DocEdit, after: DocEdit, now: JsonObject, without: Collection<Int> = emptyList()): JsonObject = buildJsonObject {
    if (after.title != before.title) put("title", after.title)
    if (after.created != before.created) put("created", after.created?.let { JsonPrimitive(it) } ?: JsonNull)
    if (after.correspondent != before.correspondent) put("correspondent", id(after.correspondent))
    if (after.documentType != before.documentType) put("document_type", id(after.documentType))
    if (after.storagePath != before.storagePath) put("storage_path", id(after.storagePath))
    if (after.asn != before.asn) put("archive_serial_number", id(after.asn))

    val added = after.tags - before.tags.toSet() - without.toSet()
    val removed = before.tags - after.tags.toSet() + without
    if (added.isNotEmpty() || removed.isNotEmpty()) {
        val there = now.list("tags").map { (it as? JsonPrimitive)?.intOrNull ?: throw PaperlessException(ErrorKind.UNEXPECTED) }
        val tags = (there - removed.toSet() + added).distinct()
        if (tags != there) put("tags", buildJsonArray { tags.forEach { add(JsonPrimitive(it)) } })
    }

    val old = before.customFields.associate { it.field to it.value }
    val new = after.customFields.associate { it.field to it.value }
    val gone = old.keys - new.keys
    val changed = new.filter { (field, value) -> field !in old || !same(old[field], value) }
    if (gone.isNotEmpty() || changed.isNotEmpty()) {
        val there = now.list("custom_fields").associate { e ->
            val o = e as? JsonObject
            val field = (o?.get("field") as? JsonPrimitive)?.intOrNull ?: throw PaperlessException(ErrorKind.UNEXPECTED)
            field to (o["value"] ?: JsonNull)
        }
        put("custom_fields", buildJsonArray {
            (there - gone + changed).forEach { (field, value) -> add(buildJsonObject { put("field", field); put("value", value ?: JsonNull) }) }
        })
    }
}

/** Whether something really differs: put back as it was, in any order, is no change. */
fun differs(before: DocEdit, after: DocEdit): Boolean {
    if (before.copy(tags = after.tags, customFields = after.customFields) != after) return true
    if (before.tags.toSet() != after.tags.toSet()) return true
    val old = before.customFields.associate { it.field to it.value }
    val new = after.customFields.associate { it.field to it.value }
    return old.keys != new.keys || new.any { (field, value) -> !same(old[field], value) }
}

/** The same value, also when a number is only written another way (5.0 and 5) or an emptied text was empty before. */
private fun same(a: JsonElement?, b: JsonElement?): Boolean {
    fun plain(e: JsonElement?) = e.takeUnless { it is JsonNull || it is JsonPrimitive && it.isString && it.content.isEmpty() }
    fun number(e: JsonElement?) = (e as? JsonPrimitive)?.takeUnless { it.isString }?.content?.toBigDecimalOrNull()
    val x = plain(a)
    val y = plain(b)
    return x == y || number(x)?.let { n -> number(y)?.compareTo(n) == 0 } == true
}

/** The same for the owner and the permissions. */
fun permissionChanges(ownerBefore: Int?, ownerAfter: Int?, before: Permissions, after: Permissions, now: JsonObject): JsonObject = buildJsonObject {
    if (ownerAfter != ownerBefore) put("owner", id(ownerAfter))
    if (after != before) {
        val there = Permissions.known(now["permissions"] as? JsonObject) ?: throw PaperlessException(ErrorKind.UNEXPECTED)
        fun merged(who: (Permissions) -> Set<Int>) = who(there) - (who(before) - who(after)) + (who(after) - who(before))
        put("set_permissions", Permissions(merged { it.viewUsers }, merged { it.viewGroups }, merged { it.changeUsers }, merged { it.changeGroups }).toJson())
    }
}

/** One choice of a "Choice" field. Its [id] is what the documents have: a new choice has none, a renamed one keeps it. */
data class Choice(val id: String?, val label: String)

/** A currency is three letters, or none at all: a half-typed one would clear the field's own. */
fun currencyFine(typed: String): Boolean = typed.isEmpty() || typed.length == 3 && typed.all { it in 'A'..'Z' }

/** What to send as a field's "extra_data" after changing its choices or currency; null when nothing changed. Everything else in it stays. */
fun fieldChanges(before: List<Choice>, after: List<Choice>, currencyBefore: String?, currency: String?, now: JsonObject): JsonObject? {
    val sameChoices = after == before
    // Paperless refuses any change of a field with choices, also of its name, when they aren't sent along.
    if (sameChoices && currency == currencyBefore) return (now["extra_data"] as? JsonObject)?.takeIf { now["data_type"] == JsonPrimitive("select") }
    val there = now["extra_data"]
    // Paperless keeps null for a money field without a currency. Choices are never read from nothing.
    val extra = there as? JsonObject ?: if (sameChoices && there is JsonNull) JsonObject(emptyMap()) else throw PaperlessException(ErrorKind.UNEXPECTED)
    val next = extra.toMutableMap()
    if (!sameChoices) {
        val options = extra.list("select_options")
        // Older versions of Paperless list plain texts; their place is their id.
        val plain = options.isNotEmpty() && options.all { it is JsonPrimitive }
        fun made(label: String, old: JsonObject? = null): JsonElement = if (plain) JsonPrimitive(label) else JsonObject(old.orEmpty() + ("label" to JsonPrimitive(label)))
        val was = before.associate { it.id to it.label }
        val wanted = after.filter { it.id != null }.associate { it.id to it.label }
        val kept = options.mapIndexedNotNull { i, e ->
            val id = if (plain) "$i" else ((e as? JsonObject)?.get("id") as? JsonPrimitive)?.contentOrNull ?: throw PaperlessException(ErrorKind.UNEXPECTED)
            when {
                id !in was -> e
                id !in wanted -> null
                wanted[id] == was[id] -> e
                else -> made(wanted.getValue(id), e as? JsonObject)
            }
        }
        next["select_options"] = JsonArray(kept + after.filter { it.id == null }.map { made(it.label) })
    }
    if (currency != currencyBefore) next["default_currency"] = currency?.let { JsonPrimitive(it) } ?: JsonNull
    return JsonObject(next)
}

private fun id(value: Int?): JsonElement = value?.let { JsonPrimitive(it) } ?: JsonNull

private fun JsonObject.list(key: String): JsonArray = this[key] as? JsonArray ?: throw PaperlessException(ErrorKind.UNEXPECTED)
