package com.vknxworks.paperctrl.data.api

import java.net.InetAddress
import java.net.ServerSocket
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** An upload without an answer must not be sent again when the server has it, and not be taken for arrived when it isn't there. */
class FindUploadTest {
    private val sent = 1_800_000_000_000L
    private fun at(millis: Long) = Instant.ofEpochMilli(millis).atOffset(ZoneOffset.ofHours(2)).toString()
    private fun row(id: String, name: String? = "scan 1.pdf", after: Long? = 1_000) = TaskRow(id, name, after?.let { sent + it })
    private fun which(vararg rows: TaskRow, since: Long? = sent, others: Set<String> = emptySet()) = whichTask(rows.toList(), "scan 1.pdf", since, others)

    @Test fun `the one task with this name since then is it`() {
        assertEquals(Arrived.Task("a"), which(row("b", "other.pdf"), row("a"), row("c", after = -60_000)))
        // Paperless takes characters out of the name.
        assertEquals(Arrived.Task("a"), whichTask(listOf(row("a", "a b.pdf")), "a: b?.pdf", sent, emptySet()))
    }

    @Test fun `an older task, another name or somebody else's task isn't`() {
        assertEquals(Arrived.No, which(row("a", after = -60_000), row("b", "scan 2.pdf"), row("c", null)))
        assertEquals(Arrived.No, which(row("a"), others = setOf("a")))
        assertEquals(Arrived.No, which())
    }

    @Test fun `two of them, or no time to compare, is not clear`() {
        assertEquals(Arrived.Unclear, which(row("a"), row("b")))
        assertEquals(Arrived.Unclear, which(row("a", after = null)))
        assertEquals(Arrived.Unclear, which(row("a"), since = null))
    }

    @Test fun `both forms of the tasks list are read`() {
        val time = at(sent)
        val old = ApiJson.parseToJsonElement("""[{"task_id":"a","task_file_name":"x.pdf","date_created":"$time"}]""")
        val new = ApiJson.parseToJsonElement("""{"count":1,"results":[{"task_id":"a","input_data":{"filename":"x.pdf"},"date_created":"$time"}]}""")
        assertEquals(listOf(TaskRow("a", "x.pdf", sent)), taskRows(old))
        assertEquals(taskRows(old), taskRows(new))
        assertNull(taskRows(ApiJson.parseToJsonElement("""{"detail":"no"}""")))
        assertNull(taskRows(ApiJson.parseToJsonElement("""[{"id":1}]""")))
    }

    /** A made-up server: [ahead] is how far its clock is before the phone's. */
    private fun ask(documents: String, tasks: String, sum: String, ahead: Long = 0, date: Boolean = true): Arrived {
        val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
        thread(isDaemon = true) {
            while (true) {
                val c = runCatching { server.accept() }.getOrNull() ?: break
                thread(isDaemon = true) {
                    runCatching {
                        val r = c.getInputStream().bufferedReader()
                        while (true) {
                            val head = generateSequence { r.readLine()?.ifEmpty { null } }.toList().ifEmpty { break }
                            val body = when {
                                "/metadata/" in head[0] -> """{"original_checksum":"$sum"}"""
                                "/documents/" in head[0] -> documents
                                else -> tasks
                            }.toByteArray()
                            val time = if (date) "Date: " + DateTimeFormatter.RFC_1123_DATE_TIME.format(Instant.ofEpochMilli(System.currentTimeMillis() + ahead).atOffset(ZoneOffset.UTC)) + "\r\n" else ""
                            c.getOutputStream().write("HTTP/1.1 200 OK\r\n${time}Content-Length: ${body.size}\r\n\r\n".toByteArray() + body)
                        }
                    }
                    runCatching { c.close() }
                }
            }
        }
        return server.use {
            runBlocking { PaperlessClient("http://127.0.0.1:${server.localPort}/", "token", 9, OkHttpClient()).findUpload(System.currentTimeMillis() - 10_000, "x.pdf", listOf("aa", "bb"), emptySet()) }
        }
    }

    private fun docs(added: Long) = """{"count":1,"results":[{"id":7,"title":"T","added":"${at(added)}"}]}"""
    private val none = """{"count":0,"results":[]}"""

    @Test fun `a document with these contents since then is it, by the server's clock`() {
        val now = System.currentTimeMillis()
        assertEquals(Arrived.Document(7, "T"), ask(docs(now), "[]", "BB"))
        assertEquals(Arrived.Document(7, "T"), ask(docs(now - 3_600_000), "[]", "BB", ahead = -3_600_000))
        assertEquals(Arrived.No, ask(docs(now), "[]", "BB", ahead = 3_600_000))
    }

    @Test fun `an older one, or other contents from a server that lists everything, isn't`() {
        val now = System.currentTimeMillis()
        assertEquals(Arrived.No, ask(docs(now - 3_600_000), "[]", "BB"))
        assertEquals(Arrived.No, ask(docs(now), "[]", "cc"))
        assertEquals(Arrived.No, ask(none, "[]", "BB"))
    }

    @Test fun `an answer that isn't a list, or without a time, settles nothing`() {
        assertEquals(Arrived.Unclear, ask("{}", "[]", "BB"))
        assertEquals(Arrived.Unclear, ask(none, "{}", "BB"))
        assertEquals(Arrived.Unclear, ask(docs(System.currentTimeMillis()), "[]", "BB", date = false))
    }
}
