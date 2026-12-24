package com.vknxworks.paperctrl.data.queue

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** Uploads that were set aside join the queue again. */
class QueueJoinTest {
    private fun item(id: String, at: Long, status: QueueStatus = QueueStatus.WAITING) = QueueItem(id, "s", "$id.pdf", "application/pdf", 1, status = status, createdAt = at, updatedAt = at)

    @Test fun oldUploadsComeBackInTheirPlace() {
        val now = listOf(item("b", 2, QueueStatus.DONE), item("d", 4))
        val all = UploadQueue.together(now, listOf(item("a", 1), item("b", 2), item("c", 3)))
        assertEquals(listOf("a", "b", "c", "d"), all.map { it.id })
        // What happened since counts.
        assertEquals(QueueStatus.DONE, all[1].status)
    }

    @Test fun nothingNewChangesNothing() {
        val now = listOf(item("d", 4), item("b", 2))
        assertSame(now, UploadQueue.together(now, listOf(item("b", 2))))
    }
}
