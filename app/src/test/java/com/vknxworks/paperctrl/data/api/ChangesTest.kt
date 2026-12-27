package com.vknxworks.paperctrl.data.api

import com.vknxworks.paperctrl.ui.document.DocEdit
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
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
}
