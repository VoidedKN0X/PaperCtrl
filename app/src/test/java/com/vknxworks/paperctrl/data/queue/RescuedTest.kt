package com.vknxworks.paperctrl.data.queue

import com.vknxworks.paperctrl.data.api.ApiJson
import com.vknxworks.paperctrl.data.crypto.SealedFile
import com.vknxworks.paperctrl.scan.ImageOps
import com.vknxworks.paperctrl.scan.ScanSession
import kotlinx.serialization.builtins.ListSerializer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
        waiting("shut", 4_000, *SealedFile.seal(ByteArray(32), byteArrayOf(1)).map { it.toInt() }.toIntArray())
        File(dir, "sent").mkdirs()
        File(dir, "queue.json").writeText("x")
        val back = Rescued.uploads(dir, setOf("known"), "lost") { error("no key") }
        assertEquals(listOf("pdf", "photo", "shut"), back.map { it.id })
        assertEquals(listOf("application/pdf", "image/jpeg", "application/octet-stream"), back.map { it.mimeType })
        assertTrue(back[0].fileName.endsWith(".pdf"))
        for (it in back) {
            assertFalse(it.isActive); assertTrue(it.isEditable)
            assertEquals("", it.serverId); assertEquals("lost", it.message)
        }
    }

    private val key = ByteArray(32) { 1 }
    private fun opens(key: ByteArray?): (ByteArray) -> ByteArray? = { b -> key?.let { runCatching { SealedFile.open(it, b) }.getOrNull() } }
    private val index get() = File(dir, "queue.json")

    /** A sealed list with [ids], and each one's sealed file. */
    private fun sealed(vararg ids: String) {
        index.writeBytes(SealedFile.seal(key, text(*ids.map(::item).toTypedArray()).toByteArray()))
        for (id in ids) File(dir, "$id/payload").apply { parentFile!!.mkdirs(); writeBytes(SealedFile.seal(key, "%PDF-1".toByteArray())) }
    }

    private val damages = listOf<Pair<String, (ByteArray) -> ByteArray>>(
        "cut off" to { it.copyOf(it.size / 2) },
        "cut off in its beginning" to { it.copyOf(20) },
        "one byte changed" to { b -> b.copyOf().also { it[b.size / 2] = (it[b.size / 2] + 1).toByte() } },
    )

    @Test fun aSealedListIsReadWithItsKey() {
        sealed("a", "b")
        Rescued.queue(dir, opens(key))!!.let { assertTrue(it.complete); assertEquals(listOf("a", "b"), it.rows.map { r -> r.id }) }
    }

    @Test fun aDamagedSealedListIsToldFromAMissingKey() {
        for ((what, damage) in damages) {
            sealed("a", "b")
            index.writeBytes(damage(index.readBytes()))
            val saved = Rescued.queue(dir, opens(key))
            assertNotNull(what, saved)
            assertFalse(what, saved!!.complete)
            val back = Rescued.uploads(dir, emptySet(), "lost", opens(key))
            assertEquals(what, setOf("a", "b"), back.map { it.id }.toSet())
            assertTrue(what, back.none { it.isActive } && back.all { it.mimeType == "application/pdf" })
            // Whether it is the key or the list can't be told: it stays as it is.
            assertNull(what, Rescued.queue(dir, opens(ByteArray(32) { 2 })))
            assertNull(what, Rescued.queue(dir, opens(null)))
        }
    }

    @Test fun aGoodListWithoutItsKeyIsNeverDamaged() {
        sealed("a")
        assertNull(Rescued.queue(dir, opens(ByteArray(32) { 2 })))
        assertNull(Rescued.queue(dir, opens(null)))
        // One file can't be opened and another one can: still enough to know.
        sealed("a", "b")
        File(dir, "a/payload").writeBytes(SealedFile.seal(ByteArray(32) { 2 }, byteArrayOf(1)))
        index.writeBytes(index.readBytes().copyOf(60))
        assertNotNull(Rescued.queue(dir, opens(key)))
        // Nothing waits with it: nothing tells what is wrong.
        File(dir, "a").deleteRecursively(); File(dir, "b").deleteRecursively()
        assertNull(Rescued.queue(dir, opens(key)))
    }

    @Test fun aKeyThatComesWhileLookingDoesNotCostTheList() {
        sealed("a")
        var asked = 0
        val saved = Rescued.queue(dir) { if (asked++ == 0) null else opens(key)(it) }
        assertTrue(saved!!.complete)
        assertEquals(listOf("a"), saved.rows.map { it.id })
    }

    @Test fun whatWasSetAsideComesBackAlsoWithADamagedList() {
        sealed("a", "b")
        File(dir, "c/payload").apply { parentFile!!.mkdirs(); writeText("%PDF-") }
        Rescued.aside(dir, "lost", opens(key))!!.let { all ->
            assertTrue(all.complete)
            assertEquals(listOf(true, true, false), all.rows.sortedBy { it.id }.map { it.isActive })
        }
        for ((what, damage) in damages) {
            sealed("a", "b")
            index.writeBytes(damage(index.readBytes()))
            val back = Rescued.aside(dir, "lost", opens(key))!!
            assertFalse(what, back.complete)
            assertEquals(what, setOf("a", "b", "c"), back.rows.map { it.id }.toSet())
            assertTrue(what, back.rows.none { it.isActive })
            assertNull(what, Rescued.aside(dir, "lost", opens(ByteArray(32) { 2 })))
            assertNull(what, Rescued.aside(dir, "lost", opens(null)))
        }
        // An ordinary list that is damaged, and files that nothing opens: not now.
        index.writeText("zz")
        assertNull(Rescued.aside(dir, "lost", opens(null)))
    }

    @Test fun deletingSaysWhenSomethingIsLeft() {
        val stuck = File(dir, "stuck").apply { mkdirs() }
        val other = File(dir, "other").apply { mkdirs() }
        File(stuck, "payload").writeText("x"); File(other, "payload").writeText("x")
        stuck.setWritable(false)
        try {
            assertFalse("this test needs a folder that can't be written to", File(stuck, "payload").delete())
            assertFalse(Rescued.delete(listOf(stuck, other)))
            assertFalse(other.exists())
        } finally {
            stuck.setWritable(true)
        }
        assertTrue(Rescued.delete(listOf(stuck, other)))
        assertFalse(stuck.exists())
        assertTrue(Rescued.delete(listOf(stuck)))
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
