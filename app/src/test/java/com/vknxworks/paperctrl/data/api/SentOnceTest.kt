package com.vknxworks.paperctrl.data.api

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** A server that takes a change and ends the connection without an answer must have got it once. */
class SentOnceTest {
    /** How many times the server took a change ([kept]: over a connection that was used before). */
    private fun taken(kept: Boolean, change: suspend (Int, OkHttpClient) -> Unit): Int {
        val taken = AtomicInteger()
        val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
        thread(isDaemon = true) {
            while (true) {
                val c = runCatching { server.accept() }.getOrNull() ?: break
                thread(isDaemon = true) {
                    runCatching {
                        val r = c.getInputStream().bufferedReader()
                        while (true) {
                            val head = generateSequence { r.readLine()?.ifEmpty { null } }.toList().ifEmpty { break }
                            if (!head[0].startsWith("GET")) {
                                repeat(head.firstOrNull { it.startsWith("Content-Length: ") }?.substringAfter(": ")?.toInt() ?: 0) { r.read() }
                                taken.incrementAndGet()
                                break
                            }
                            c.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\n{}".toByteArray())
                        }
                    }
                    runCatching { c.close() }
                }
            }
        }
        val http = OkHttpClient()
        try {
            runBlocking {
                if (kept) runCatching { client(server.localPort, http).get("tags/") }
                val error = runCatching { change(server.localPort, http) }.exceptionOrNull()
                assertTrue("$error", error is PaperlessException && error.kind == ErrorKind.NO_ANSWER)
            }
        } finally {
            server.close()
        }
        return taken.get()
    }

    private fun client(port: Int, http: OkHttpClient) = PaperlessClient("http://127.0.0.1:$port/", "token", 9, http)

    @Test fun aChangeGoesOutOnce() {
        for (kept in listOf(false, true)) {
            assertEquals(1, taken(kept) { port, http -> client(port, http).emailDocuments(listOf(1), "a@example.org", "s", "m", archive = true) })
            assertEquals(1, taken(kept) { port, http -> client(port, http).deletePages(1, listOf(2)) })
            assertEquals(1, taken(kept) { port, http -> client(port, http).patch("documents/1/", JsonObject(emptyMap()).body()) })
            assertEquals(1, taken(kept) { port, http -> client(port, http).delete("share_links/1/") })
        }
    }

    @Test fun pagesAreOnlyTheSameInTheSameFile() {
        val doc = Document(1, modified = "a", pageCount = 5, versions = listOf(DocumentVersion(id = 1)))
        assertTrue(doc.samePagesAs(doc.copy(title = "b")))
        assertFalse(doc.samePagesAs(doc.copy(modified = "b")))
        assertFalse(doc.samePagesAs(doc.copy(pageCount = 4)))
        assertFalse(doc.samePagesAs(doc.copy(versions = listOf(DocumentVersion(id = 2)) + doc.versions)))
    }
}
