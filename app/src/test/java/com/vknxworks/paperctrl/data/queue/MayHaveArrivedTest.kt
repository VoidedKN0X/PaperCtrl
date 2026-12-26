package com.vknxworks.paperctrl.data.queue

import com.vknxworks.paperctrl.data.api.ErrorKind
import com.vknxworks.paperctrl.data.api.PaperlessException
import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MayHaveArrivedTest {
    private fun may(e: Exception, whole: Boolean = true) = UploadWorker.mayHaveArrived(e, whole)

    @Test fun `no answer to a whole file may have arrived`() {
        assertTrue(may(PaperlessException(ErrorKind.NO_ANSWER)))
        assertTrue(may(IOException()))
        assertTrue(may(PaperlessException(ErrorKind.NO_UPLOAD_TASK)))
        // A gateway that got no answer itself.
        assertTrue(may(PaperlessException(ErrorKind.SERVER, httpCode = 504)))
    }

    @Test fun `a refusal by Paperless, or half a file, didn't`() {
        assertFalse(may(PaperlessException(ErrorKind.SERVER, httpCode = 500)))
        assertFalse(may(PaperlessException(ErrorKind.TOO_LARGE, httpCode = 413)))
        assertFalse(may(PaperlessException(ErrorKind.CHANGE_REDIRECTED)))
        assertFalse(may(PaperlessException(ErrorKind.NO_ANSWER), whole = false))
        assertFalse(may(IOException(), whole = false))
    }

    @Test fun `the checksum is of what was sent`() {
        val file = File.createTempFile("sum", null).apply { writeText("sealed") }
        try {
            assertEquals("900150983cd24fb0d6963f7d28e17f72", UploadWorker.checksum("MD5", file, "abc".toByteArray()))
            file.writeText("abc")
            assertEquals("900150983cd24fb0d6963f7d28e17f72", UploadWorker.checksum("MD5", file, null))
            assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", UploadWorker.checksum("SHA-256", file, null))
        } finally {
            file.delete()
        }
    }
}
