package com.vknxworks.paperctrl.data.queue

import com.vknxworks.paperctrl.data.api.ApiJson
import com.vknxworks.paperctrl.scan.ImageOps
import com.vknxworks.paperctrl.scan.ScanSession
import kotlinx.serialization.builtins.ListSerializer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** A damaged list doesn't lose the files that waited in it. */
class RescuedTest {
    private val dir = File.createTempFile("rescued", "").also { it.delete(); it.mkdirs() }

    @After fun clean() { dir.deleteRecursively() }

    private fun item(id: String) = QueueItem(id, "s", "$id.pdf", "application/pdf", 1, createdAt = 1, updatedAt = 1)
    private fun text(vararg items: QueueItem) = ApiJson.encodeToString(ListSerializer(QueueItem.serializer()), items.toList())

    @Test fun oneBadRowCostsOnlyItself() {
        val whole = Rescued.rows(QueueItem.serializer(), text(item("a"), item("b")))
        assertTrue(whole.complete)
        assertEquals(listOf("a", "b"), whole.rows.map { it.id })
        val bad = Rescued.rows(QueueItem.serializer(), text(item("a"), item("b")).replaceFirst("\"id\"", "\"ix\""))
        assertFalse(bad.complete)
        assertEquals(listOf("b"), bad.rows.map { it.id })
        assertTrue(Rescued.rows(QueueItem.serializer(), "[]").complete)
    }

    @Test fun aListCutOffAnywhereIsNeverAnEmptyOne() {
        val saved = text(item("a"), item("b"))
        for (length in 0 until saved.length) assertFalse("$length", Rescued.rows(QueueItem.serializer(), saved.take(length)).complete)
        assertFalse(Rescued.rows(QueueItem.serializer(), "\u0000".repeat(200)).complete)
        assertFalse(Rescued.rows(QueueItem.serializer(), "{}").complete)
    }

    @Test fun waitingFilesComeBackAsFailed() {
        fun waiting(id: String, at: Long, vararg start: Int) =
            File(dir, "$id/payload").apply { parentFile!!.mkdirs(); writeBytes(start.map { it.toByte() }.toByteArray()); setLastModified(at) }
        waiting("known", 1_000, 1)
        waiting("photo", 3_000, 0xFF, 0xD8, 0xFF, 0xE0)
        waiting("pdf", 2_000, 0x25, 0x50, 0x44, 0x46, 0x2D)
        waiting("shut", 4_000, 7)
        File(dir, "sent").mkdirs()
        File(dir, "queue.json").writeText("x")
        val back = Rescued.uploads(dir, setOf("known"), "lost") { if (it.parentFile!!.name == "shut") error("no key") else it.readBytes() }
        assertEquals(listOf("pdf", "photo", "shut"), back.map { it.id })
        assertEquals(listOf("application/pdf", "image/jpeg", "application/octet-stream"), back.map { it.mimeType })
        assertTrue(back[0].fileName.endsWith(".pdf"))
        for (it in back) {
            assertFalse(it.isActive); assertTrue(it.isEditable)
            assertEquals("", it.serverId); assertEquals("lost", it.message)
        }
    }

    @Test fun scannedPhotosComeBackAsWholePagesInOrder() {
        for ((name, at) in listOf("b.jpg" to 1_000L, "a.jpg" to 2_000L, "known.jpg" to 500L, "a.p3.jpg" to 100L, "c.jpg.tmp" to 100L)) {
            File(dir, name).apply { writeText("x"); setLastModified(at) }
        }
        val back = ScanSession.rescued(dir, setOf("known"))
        assertEquals(listOf("b", "a"), back.map { it.id })
        assertTrue(back.all { it.corners == ImageOps.FULL_PAGE })
    }
}
