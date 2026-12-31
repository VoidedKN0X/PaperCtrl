package com.vknxworks.paperctrl.ui.document

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive

private val WHOLE = Regex("-?\\d*")
private val DECIMAL = Regex("-?\\d*([.,]\\d*)?")

/** A pasted number often has a space or a line end around it. */
internal fun typedText(type: String, text: String): String = if (type == "integer" || type == "float") text.trim() else text

/** What a custom field of this type holds once [text] stands in it; null when that key isn't taken. */
internal fun fieldValue(type: String, text: String): JsonElement? = when (type) {
    "integer" -> when {
        !WHOLE.matches(text) -> null
        text.none(Char::isDigit) -> JsonNull
        else -> text.toIntOrNull()?.let { JsonPrimitive(it) }
    }
    "float" -> when {
        !DECIMAL.matches(text) -> null
        text.none(Char::isDigit) -> JsonNull
        else -> text.replace(',', '.').toDoubleOrNull()?.takeIf(Double::isFinite)?.let { JsonPrimitive(it) }
    }
    else -> if (text.isEmpty()) JsonNull else JsonPrimitive(text)
}

/** A saved value as it stands in the field: 1.0E7 is written out, so that it can be changed key by key. */
internal fun fieldText(type: String, saved: String): String =
    if (type == "float" && saved.contains('e', ignoreCase = true)) saved.toBigDecimalOrNull()?.toPlainString() ?: saved else saved
