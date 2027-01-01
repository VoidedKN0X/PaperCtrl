package com.vknxworks.paperctrl.data.api

import com.vknxworks.paperctrl.ui.document.DocEdit
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Paperless replaces whole lists with what it is sent: only what was changed here may differ from what it has now. */
class ChangesTest {
    private val before = DocEdit("Bill", "2026-12-01", 1, 2, null, listOf(1, 2), 7, listOf(CustomFieldValue(1, JsonPrimitive("EUR5.00")), CustomFieldValue(2, JsonPrimitive("a"))))
    private fun now(text: String) = ApiJson.parseToJsonElement(text) as JsonObject
    private val same = now("""{"tags":[1,2],"custom_fields":[{"field":1,"value":"EUR5.00"},{"field":2,"value":"a"}]}""")

    @Test fun `nothing changed sends nothing`() = assertTrue(changes(before, before, same).isEmpty())

    @Test fun `one changed field is the only one sent`() {
        assertEquals("""{"title":"New"}""", changes(before, before.copy(title = "New"), same).toString())
        assertEquals("""{"correspondent":null}""", changes(before, before.copy(correspondent = null), same).toString())
    }

    @Test fun `a tag a workflow added meanwhile stays`() {
        val meanwhile = now("""{"tags":[1,2,9]}""")
        assertEquals("""{"tags":[1,2,9,3]}""", changes(before, before.copy(tags = listOf(1, 2, 3)), meanwhile).toString())
        assertEquals("""{"tags":[2,9]}""", changes(before, before.copy(tags = listOf(2)), meanwhile).toString())
    }

    @Test fun `a tag taken off meanwhile doesn't come back`() =
        assertEquals("""{"tags":[2,3]}""", changes(before, before.copy(tags = listOf(1, 2, 3)), now("""{"tags":[2]}""")).toString())

    @Test fun `done takes the inbox tags off, also one added meanwhile`() {
        assertEquals("""{"tags":[2]}""", changes(before, before, now("""{"tags":[1,8,2]}"""), without = listOf(1, 8)).toString())
        assertTrue(changes(before, before, now("""{"tags":[2]}"""), without = listOf(1)).isEmpty())
        // Ticked here and then "Save and done": done wins.
        assertEquals("""{"tags":[2,3]}""", changes(before, before.copy(tags = listOf(1, 2, 3, 8)), now("""{"tags":[1,2]}"""), without = listOf(1, 8)).toString())
    }

    @Test fun `custom fields keep what was changed elsewhere`() {
        val meanwhile = now("""{"custom_fields":[{"field":1,"value":"EUR9.00"},{"field":2,"value":"a"},{"field":4,"value":[3]}]}""")
        val edited = before.copy(customFields = listOf(before.customFields[0], CustomFieldValue(2, JsonPrimitive("b")), CustomFieldValue(5, null)))
        assertEquals(
            """{"custom_fields":[{"field":1,"value":"EUR9.00"},{"field":2,"value":"b"},{"field":4,"value":[3]},{"field":5,"value":null}]}""",
            changes(before, edited, meanwhile).toString(),
        )
        assertEquals("""{"custom_fields":[{"field":2,"value":"a"},{"field":4,"value":[3]}]}""", changes(before, before.copy(customFields = before.customFields.drop(1)), meanwhile).toString())
    }

    @Test fun `no value and null are the same`() =
        assertTrue(changes(before.copy(customFields = listOf(CustomFieldValue(1, null))), before.copy(customFields = listOf(CustomFieldValue(1, JsonNull))), same).isEmpty())

    @Test fun `a list Paperless didn't name isn't an empty one`() {
        assertThrows(PaperlessException::class.java) { changes(before, before.copy(tags = listOf(1)), now("""{"title":"Bill"}""")) }
        assertThrows(PaperlessException::class.java) { changes(before, before.copy(tags = listOf(1)), now("""{"tags":null}""")) }
        assertThrows(PaperlessException::class.java) { changes(before, before.copy(customFields = emptyList()), now("""{"tags":[1]}""")) }
        // What isn't needed for the change doesn't matter.
        assertEquals("""{"title":"New"}""", changes(before, before.copy(title = "New"), now("{}")).toString())
    }

    @Test fun `permissions keep who was added elsewhere`() {
        val was = Permissions(viewUsers = setOf(1, 2), changeGroups = setOf(5))
        val there = now("""{"permissions":{"view":{"users":[1,2,3],"groups":[]},"change":{"users":[4],"groups":[5]}}}""")
        val sent = permissionChanges(1, 1, was, was.copy(viewUsers = setOf(2, 6)), there)
        assertNull(sent["owner"])
        assertEquals(Permissions(setOf(2, 3, 6), emptySet(), setOf(4), setOf(5)), Permissions.from(sent["set_permissions"] as JsonObject))
        assertEquals("""{"owner":null}""", permissionChanges(1, null, was, was, there).toString())
        assertThrows(PaperlessException::class.java) { permissionChanges(1, 1, was, Permissions(), now("""{"id":1}""")) }
        assertNull(Permissions.known(now("""{"view":{"users":[],"groups":[]}}""")))
    }

    private val choices = listOf(Choice("a", "Paid, in cash"), Choice("b", "Open"), Choice("c", "Late"))
    private val field = now("""{"extra_data":{"select_options":[{"id":"a","label":"Paid, in cash"},{"id":"b","label":"Open"},{"id":"c","label":"Late"},{"id":"d","label":"Added elsewhere"}],"default_currency":null}}""")

    @Test fun `choices keep their id, renamed too, and commas are just text`() {
        assertNull(fieldChanges(choices, choices, null, null, field))
        assertEquals(
            """{"select_options":[{"id":"a","label":"Paid, by card"},{"id":"c","label":"Late"},{"id":"d","label":"Added elsewhere"},{"label":"New, too"}],"default_currency":null}""",
            fieldChanges(choices, listOf(Choice("a", "Paid, by card"), Choice("c", "Late"), Choice(null, "New, too")), null, null, field).toString(),
        )
    }

    @Test fun `only the name changed, the choices go along as they are now`() {
        val there = now("""{"data_type":"select",${field.toString().drop(1)}""")
        assertEquals(field["extra_data"], fieldChanges(choices, choices, null, null, there))
        assertNull(fieldChanges(emptyList(), emptyList(), "EUR", "EUR", now("""{"data_type":"monetary","extra_data":{"default_currency":"EUR"}}""")))
    }

    @Test fun `a currency leaves the rest alone`() =
        assertEquals("""{"x":1,"default_currency":"USD"}""", fieldChanges(emptyList(), emptyList(), "EUR", "USD", now("""{"extra_data":{"x":1,"default_currency":"EUR"}}""")).toString())

    @Test fun `plain texts of older versions stay plain`() =
        assertEquals("""{"select_options":["One","Three"]}""", fieldChanges(listOf(Choice("0", "One"), Choice("1", "Two")), listOf(Choice("0", "One"), Choice(null, "Three")), null, null, now("""{"extra_data":{"select_options":["One","Two"]}}""")).toString())

    @Test fun `choices Paperless didn't name are never replaced`() {
        for (odd in listOf("{}", """{"extra_data":null}""", """{"extra_data":{}}""", """{"extra_data":{"select_options":null}}""", """{"extra_data":{"select_options":[{"label":"no id"}]}}""")) {
            assertThrows(PaperlessException::class.java) { fieldChanges(choices, choices.drop(1), null, null, now(odd)) }
        }
    }

    @Test fun `a money field without anything stored can get a currency, one that isn't named can't`() {
        assertEquals("""{"default_currency":"EUR"}""", fieldChanges(emptyList(), emptyList(), null, "EUR", now("""{"extra_data":null}""")).toString())
        assertThrows(PaperlessException::class.java) { fieldChanges(emptyList(), emptyList(), null, "EUR", now("{}")) }
    }

    @Test fun `a half-typed currency can't be saved`() {
        assertEquals(listOf(true, true, false, false, false), listOf("", "EUR", "E", "EU", "E1R").map(::currencyFine))
    }

    @Test
    fun `only a real difference asks before leaving`() {
        val e = DocEdit("Bill", null, 1, null, null, listOf(1, 2), null, listOf(CustomFieldValue(1, JsonPrimitive(100000000.0)), CustomFieldValue(2, JsonPrimitive("")), CustomFieldValue(3, JsonPrimitive("5.00"))))
        fun with(vararg f: CustomFieldValue) = e.copy(customFields = f.toList())
        val (a, b, c) = e.customFields
        assertFalse(differs(e, e.copy()))
        assertFalse(differs(e, e.copy(tags = listOf(2, 1))))
        assertFalse(differs(e, with(c, a, b)))
        assertFalse(differs(e, with(CustomFieldValue(1, JsonPrimitive(100000000)), CustomFieldValue(2, JsonNull), c)))
        assertTrue(differs(e, e.copy(title = "Bill 2")))
        assertTrue(differs(e, e.copy(correspondent = null)))
        assertTrue(differs(e, e.copy(tags = listOf(1))))
        assertTrue(differs(e, with(a, b)))
        assertTrue(differs(e, with(a, b, c, CustomFieldValue(4, JsonNull))))
        assertTrue(differs(e, with(a, b, CustomFieldValue(3, JsonPrimitive("5.0")))))
        assertTrue(differs(e, with(a, b, CustomFieldValue(3, JsonNull))))
    }
}
