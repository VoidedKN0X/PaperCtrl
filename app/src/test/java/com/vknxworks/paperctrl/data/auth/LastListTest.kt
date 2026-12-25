package com.vknxworks.paperctrl.data.auth

import com.vknxworks.paperctrl.data.NotSavedException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking

class LastListTest {
    @get:Rule val folder = TemporaryFolder()
    private lateinit var file: File
    private lateinit var last: LastList
    private val decode = { s: String -> require(s.startsWith("[") && s.endsWith("]")); s.trim('[', ']').split(',').filter { it.isNotEmpty() } }

    @Before fun setUp() { file = File(folder.root, "accounts.copy"); last = LastList(file) }

    @Test fun aFirstStartHasNone() {
        val f = last.find(null, true, decode)
        assertTrue(f.list.isEmpty()); assertNull(f.damaged); assertFalse(f.fromCopy)
        assertFalse(file.exists())
    }

    @Test fun aGoodListIsUsedAndCopied() {
        last.keep("[old]")
        val f = last.find("[a,b]", true, decode)
        assertEquals(listOf("a", "b"), f.list); assertFalse(f.fromCopy)
        assertEquals("[a,b]", last.read())
    }

    @Test fun aListThatIsGoneComesFromTheCopy() {
        last.keep("[a,b]")
        val f = last.find(null, true, decode)
        assertEquals(listOf("a", "b"), f.list); assertTrue(f.fromCopy); assertNull(f.damaged)
    }

    @Test fun aDamagedListComesFromTheCopyAndIsReported() {
        last.keep("[a]")
        val f = last.find("[a", true, decode)
        assertEquals(listOf("a"), f.list); assertTrue(f.fromCopy); assertEquals("[a", f.damaged)
        assertEquals("[a]", last.read())
    }

    @Test fun aDamagedListIsOnlyUsableWithAGoodCopy() {
        assertTrue(last.usable(null, decode))
        assertTrue(last.usable("[a]", decode))
        assertFalse(last.usable("[a", decode))
        last.keep("[a]")
        assertTrue(last.usable("[a", decode))
        file.writeText("[a")
        assertFalse(last.usable("[a", decode))
    }

    @Test fun theGoodCopyCountsWhileItIsSaved() = runBlocking {
        last.keep("[a]")
        last.change("[a]") { assertFalse(file.exists()); assertTrue(last.usable("[a", decode)); true }
        runCatching { last.change("[]") { assertTrue(last.usable("[a", decode)); throw NotSavedException(IOException()) } }
        assertTrue(last.usable("[a", decode))
        last.change("[a]") { false }
        assertFalse(last.usable("[a", decode))
    }

    @Test fun signedOutStaysSignedOut() {
        last.keep("[a]")
        last.keep("[]")
        assertTrue(last.find("[]", true, decode).list.isEmpty())
        assertFalse(last.find(null, true, decode).fromCopy)
    }

    @Test fun aCopyThatCannotBeWrittenLeavesNoOlderOne() {
        last.keep("[a]")
        File(file.path + ".tmp", "x").mkdirs()
        last.keep("[]")
        assertFalse(file.exists())
    }

    @Test fun withALockFromBeforeThePinThereIsNoCopy() {
        last.keep("[a]")
        assertEquals(listOf("a"), last.find("[a]", false, decode).list)
        assertFalse(file.exists())
    }

    @Test fun aDamagedCopyIsNoList() {
        file.writeText("[a")
        assertTrue(last.find(null, true, decode).list.isEmpty())
    }

    private class Killed : Error()

    /** What a next start finds: [saved] is what the settings have, null when their file is damaged. */
    private fun next(saved: String?) = LastList(file).find(saved, true, decode).list

    private fun stopped(text: String?, save: suspend () -> Boolean) =
        assertTrue(runCatching { runBlocking { last.change(text, save) } }.exceptionOrNull() is Killed)

    @Test fun signingOutTakesItOutOfTheCopyBeforeItIsSaved() {
        last.keep("[a,b]")
        var asked = false
        runBlocking { last.change("[b]") { asked = true; assertNull(last.read()); true } }
        assertTrue(asked)
        assertEquals("[b]", last.read())
        assertEquals(listOf("b"), next(null))
    }

    @Test fun stoppedAnywhereASignedOutOneNeverComesBack() {
        // Before it was saved: the settings still have both, and with those damaged there is nothing.
        last.keep("[a,b]")
        stopped("[b]") { throw Killed() }
        assertTrue(next(null).isEmpty())
        // The settings are good: signed out didn't happen, and there is a copy again.
        assertEquals(listOf("a", "b"), next("[a,b]"))
        assertEquals("[a,b]", last.read())
        // After it was saved.
        var saved = "[a,b]"
        stopped("[b]") { saved = "[b]"; throw Killed() }
        assertTrue(next(null).isEmpty())
        assertEquals(listOf("b"), next(saved))
        assertEquals("[b]", last.read())
    }

    @Test fun aSaveThatFailsChangesNothing() {
        last.keep("[a,b]")
        val e = runCatching { runBlocking { last.change("[b]") { throw NotSavedException(IOException("full")) } } }.exceptionOrNull()
        assertTrue(e is NotSavedException)
        assertEquals("[a,b]", last.read())
    }

    @Test fun aCopyThatCannotGoStopsTheSignOut() {
        file.mkdir()
        File(file, "x").writeText("x")
        var asked = false
        assertTrue(runCatching { runBlocking { last.change("[b]") { asked = true; true } } }.exceptionOrNull() is NotSavedException)
        assertFalse(asked)
    }

    @Test fun forgetPinDeletesTheCopyFirst() {
        last.keep("[a]")
        runBlocking { last.change(null) { assertFalse(file.exists()); true } }
        assertFalse(file.exists())
        last.keep("[a]")
        stopped(null) { throw Killed() }
        assertFalse(file.exists())
        // It couldn't be done: the lock stays on and nothing is gone.
        last.keep("[a]")
        runCatching { runBlocking { last.change(null) { throw NotSavedException(IOException("full")) } } }
        assertEquals("[a]", last.read())
    }

    @Test fun theCopyIsSealedAsTheListIsAndTheUnsealedOneIsGoneBeforeThat() {
        last.keep("[k2:open]")
        runBlocking { last.change("[k2:SEALED]") { assertNull(last.read()); true } }
        assertEquals("[k2:SEALED]", file.readText())
    }

    @Test fun anOlderCopyIsReplacedAtTheStart() {
        last.keep("[a,b]")
        next("[b]")
        assertEquals("[b]", last.read())
    }

    /** Only in Android's folder for what is never backed up, and only changed through [LastList.change]. */
    @Test fun theCopyIsNeverInABackup() {
        val sources = File("src/main/java").walk().filter { it.extension == "kt" && it.name != "LastList.kt" }.map { it.readText() }.toList()
        val made = sources.flatMap { Regex("""[^\w]LastList\(.*""").findAll(it).map { m -> m.value.trim() }.toList() }
        assertEquals(listOf("LastList(java.io.File(context.noBackupFilesDir, \"servers.copy\"))"), made)
        assertTrue("android:allowBackup=\"false\"" in File("src/main/AndroidManifest.xml").readText())
        assertTrue(sources.none { "last.keep(" in it || "last.forget(" in it })
    }
}
