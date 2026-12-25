package com.vknxworks.paperctrl.scan

import android.content.Context
import android.graphics.Bitmap
import com.vknxworks.paperctrl.data.api.ApiJson
import com.vknxworks.paperctrl.data.crypto.DataKeyStore
import com.vknxworks.paperctrl.data.crypto.SealedFile
import com.vknxworks.paperctrl.data.crypto.keyForNew
import com.vknxworks.paperctrl.data.crypto.openSealed
import com.vknxworks.paperctrl.data.crypto.sealNew
import com.vknxworks.paperctrl.data.queue.Rescued
import com.vknxworks.paperctrl.data.queue.UploadQueue
import com.vknxworks.paperctrl.data.queue.ImagePdf
import com.vknxworks.paperctrl.data.queue.JpegPage
import com.vknxworks.paperctrl.data.queue.PdfQuality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import java.io.File
import java.io.IOException
import java.util.UUID

/** One scanned page: the captured photo and how to turn it into a clean page. */
@Serializable
data class ScanPage(
    val id: String,
    /** Corners of the page in the photo; [ImageOps.FULL_PAGE] for the whole photo. */
    val corners: List<Corner> = ImageOps.FULL_PAGE,
    val rotation: Int = 0,
    val filter: ScanFilter = ScanFilter.ENHANCED,
    /** Bumped on every change, so previews know to redraw. */
    val version: Int = 0,
)

/**
 * The document being scanned: its pages, in order. Photos live in app-private storage and survive
 * the app being closed; they're deleted once the document is queued for upload or discarded.
 *
 * The photos and the processed previews are encrypted at rest ([SealedFile]) with the app's data key
 * ([keys]) and only ever decrypted in memory; ordinary files from before are still read and are sealed
 * when the app starts. `pages.json` (page order, corners, filter) holds nothing of the pages themselves
 * and stays an ordinary file; when it is damaged, photos that aren't in it any more come back as pages. Sealed photos that can't be opened (the key is gone) turn [unreadable] on:
 * nothing is added, changed or deleted then, until they can be opened again or are set aside ([setAside]).
 */
class ScanSession(private val context: Context, private val keys: DataKeyStore, scope: CoroutineScope) {
    private val dir = File(context.filesDir, "scan-session").apply { mkdirs() }
    private val index = File(dir, "pages.json")
    private val mutex = Mutex()

    /** `pages.json` is there and can't be (completely) read: kept aside before it is written over. */
    private var indexDamaged = false

    private val _pages = MutableStateFlow(read())
    val pages: StateFlow<List<ScanPage>> = _pages.asStateFlow()

    private val _unreadable = MutableStateFlow(false)
    /** The scanned pages are encrypted and can't be opened (their key is gone). */
    val unreadable: StateFlow<Boolean> = _unreadable.asStateFlow()

    /** Waits for the start-up check. */
    suspend fun awaitChecked() {
        checked.first { it }
    }

    /** Set once the start-up check (can the sealed photos be opened? seal the ordinary ones) is done. */
    private val checked = MutableStateFlow(false)

    private fun photo(id: String) = File(dir, "$id.jpg")
    private fun preview(page: ScanPage) = File(dir, "${page.id}.p${page.version}.jpg")

    /** A photo or preview from storage, decrypted when it's stored sealed. Throws when it can't be opened. */
    private fun readImage(file: File): ByteArray {
        val bytes = file.readBytes()
        return if (SealedFile.isSealed(bytes)) keys.openSealed(bytes) ?: throw IOException("no key opens it") else bytes
    }

    /** Stores a photo or preview, always sealed. Throws when there is no key now: nothing is written then. */
    private fun writeImage(file: File, jpeg: ByteArray) {
        val sealed = keys.sealNew(jpeg) ?: throw IOException("the phone's secure storage doesn't answer")
        SealedFile.writeAtomic(file, File(dir, "${file.name}.tmp"), sealed)
    }

    /** True when pages can be added, changed and deleted: always, except while sealed photos can't be opened. */
    private suspend fun writable(): Boolean {
        checked.first { it }
        return !_unreadable.value
    }

    /** The captured photo of page [id], decoded with its longest side at most [maxSide]. Off the main thread. */
    fun decodePhoto(id: String, maxSide: Int): Bitmap = ImageOps.decode(readImage(photo(id)), maxSide)

    /**
     * Adds a photo (already upright) as a page, or replaces [replaceId]'s photo. The photo is scaled
     * down to at most [MAX_PHOTO_SIDE] pixels: phone cameras capture far more than a page needs.
     */
    suspend fun addPhoto(source: File, filter: ScanFilter, replaceId: String? = null): ScanPage = withContext(Dispatchers.Default) {
        if (!writable()) throw IOException("the scanned pages can't be opened")
        val bitmap = ImageOps.decode(source, MAX_PHOTO_SIDE)
        val corners = ImageOps.detect(bitmap) ?: ImageOps.FULL_PAGE
        val id = replaceId ?: UUID.randomUUID().toString()
        val jpeg = ImageOps.jpegBytes(bitmap, 90)
        bitmap.recycle()
        withContext(Dispatchers.IO) { writeImage(photo(id), jpeg) }
        val existing = replaceId?.let { r -> _pages.value.firstOrNull { it.id == r } }
        val page = (existing ?: ScanPage(id = id, filter = filter)).let {
            it.copy(corners = corners, rotation = 0, version = it.version + 1)
        }
        mutate { list -> if (existing != null) list.map { if (it.id == id) page else it } else list + page }
        page
    }

    suspend fun update(page: ScanPage) = mutate { list -> list.map { if (it.id == page.id) page.copy(version = page.version + 1) else it } }

    suspend fun remove(id: String) {
        if (!writable()) return
        mutate { list -> list.filterNot { it.id == id } }
        withContext(Dispatchers.IO) { dir.listFiles()?.filter { it.name.startsWith(id) }?.forEach { it.delete() } }
    }

    suspend fun reorder(ids: List<String>) = mutate { list ->
        val byId = list.associateBy { it.id }
        ids.mapNotNull { byId[it] } + list.filterNot { it.id in ids }
    }

    suspend fun applyFilterToAll(filter: ScanFilter) = mutate { list -> list.map { it.copy(filter = filter, version = it.version + 1) } }

    /** Deletes every page and photo. */
    suspend fun clear() {
        if (!writable()) return
        mutate { emptyList() }
        withContext(Dispatchers.IO) { dir.listFiles()?.forEach { if (it != index) it.delete() } }
    }

    /**
     * A small processed image of [page] (a JPEG, in memory) for lists and the editor. It's kept in storage
     * per page version, sealed like the photos.
     */
    suspend fun previewImage(page: ScanPage, maxSide: Int = 900): ByteArray? = withContext(Dispatchers.Default) {
        val out = preview(page)
        if (out.exists()) {
            // A stored preview that can't be read is only a cache: it's drawn again below.
            val stored = runCatching { withContext(Dispatchers.IO) { readImage(out) } }.getOrNull()
            if (stored != null) return@withContext stored
        }
        val src = photo(page.id)
        if (!src.exists()) return@withContext null
        runCatching {
            val bitmap = ImageOps.decode(readImage(src), maxSide * 2)
            val rendered = ImageOps.render(bitmap, page.corners, page.filter, page.rotation, maxSide)
            bitmap.recycle()
            val jpeg = ImageOps.jpegBytes(rendered, 80)
            rendered.recycle()
            withContext(Dispatchers.IO) {
                dir.listFiles()?.filter { it.name.startsWith("${page.id}.p") }?.forEach { it.delete() }
                writeImage(out, jpeg)
            }
            jpeg
        }.getOrNull()
    }

    /** Builds the PDF of all pages into [target], one page at a time. */
    suspend fun writePdf(target: File, quality: PdfQuality) = withContext(Dispatchers.Default) {
        val list = _pages.value
        ImagePdf.write(target, list.size, quality) { i -> renderPage(list[i], quality) }
    }

    private fun renderPage(page: ScanPage, quality: PdfQuality): JpegPage {
        val bitmap = ImageOps.decode(readImage(photo(page.id)), MAX_PHOTO_SIDE)
        val rendered: Bitmap = ImageOps.render(bitmap, page.corners, page.filter, page.rotation, quality.maxSidePx)
        bitmap.recycle()
        return ImagePdf.pageFromBitmap(rendered, quality).also { rendered.recycle() }
    }

    private suspend fun mutate(transform: (List<ScanPage>) -> List<ScanPage>) {
        if (!writable()) return
        mutex.withLock {
            val updated = transform(_pages.value)
            _pages.value = updated
            withContext(Dispatchers.IO) { writeIndex(updated) }
        }
    }

    private fun read(): List<ScanPage> {
        val saved = pagesIn(dir)
        indexDamaged = !saved.complete
        val pages = saved.rows.filter { photo(it.id).exists() }
        return pages + rescued(dir, pages.map { it.id }.toSet())
    }

    private fun pagesIn(folder: File): Rescued.Rows<ScanPage> {
        val saved = File(folder, "pages.json")
        if (!saved.exists()) return Rescued.Rows(emptyList(), true)
        return runCatching { Rescued.rows(ScanPage.serializer(), saved.readText()) }.getOrDefault(Rescued.Rows(emptyList(), false))
    }

    /**
     * Can the sealed photos be opened? The first one is tried (a key that opens one opens them all). When they can,
     * pages that were set aside earlier come back if they open too, and the ordinary photos and previews left from before
     * encryption are sealed where they are, one checked file at a time.
     */
    private fun check() {
        val sealed = _pages.value.map { photo(it.id) }.firstOrNull { SealedFile.isSealed(it) }
        val bad = sealed != null && runCatching { readImage(sealed) }.isFailure
        _unreadable.value = bad
        if (bad) return
        if (_pages.value.isEmpty()) takeBack()
        val ordinary = dir.listFiles().orEmpty().filter { it.name.endsWith(".jpg") && !SealedFile.isSealed(it) }
        if (ordinary.isNotEmpty()) keys.keyForNew()?.let { key ->
            ordinary.forEach { SealedFile.sealInPlace(key, it, File(dir, "${it.name}.seal.tmp")) }
        }
    }

    private fun asides(): List<File> =
        context.filesDir.listFiles().orEmpty().filter { it.isDirectory && it.name.startsWith(ASIDE) }.sortedByDescending { it.name }

    /**
     * The newest pages that were set aside ([setAside]) and can be opened again, only while nothing else is being scanned:
     * two documents never become one. Their photos are moved first and the folder goes last: cut off, the next start does the rest.
     */
    private fun takeBack() {
        for (folder in asides()) {
            val pages = pagesIn(folder).rows.filter { File(folder, "${it.id}.jpg").exists() || photo(it.id).exists() }
            val first = pages.firstOrNull() ?: continue
            if (runCatching { readImage(File(folder, "${first.id}.jpg").takeIf { it.exists() } ?: photo(first.id)) }.isFailure) continue
            for (page in pages) {
                val from = File(folder, "${page.id}.jpg")
                if (from.exists() && !from.renameTo(photo(page.id))) return
            }
            writeIndex(pages)
            _pages.value = pages
            folder.deleteRecursively()
            return
        }
    }

    private fun writeIndex(pages: List<ScanPage>) {
        if (indexDamaged) {
            // Nothing is written when this fails.
            index.copyTo(UploadQueue.freeName(dir, "pages.json.unreadable-"))
            indexDamaged = false
        }
        SealedFile.writeAtomic(index, File(dir, "pages.json.tmp"), ApiJson.encodeToString(ListSerializer(ScanPage.serializer()), pages).toByteArray(Charsets.UTF_8))
    }

    /** "Forgot PIN?": every page, also the ones that can't be opened or were set aside. */
    suspend fun wipe() {
        checked.first { it }
        mutex.withLock {
            withContext(Dispatchers.IO) {
                asides().forEach { it.deleteRecursively() }
                dir.deleteRecursively()
                dir.mkdirs()
            }
            _pages.value = emptyList()
            _unreadable.value = false
        }
    }

    /** "Try again": checks once more whether the sealed photos can be opened, after the data key was asked for again. */
    suspend fun reload() {
        checked.first { it }
        if (_unreadable.value) mutex.withLock { withContext(Dispatchers.IO) { runCatching { check() } } }
    }

    /**
     * "Start empty": moves the pages that can't be opened aside (to `scan-session.unreadable-<time>` in the
     * app's private storage; they are kept, not deleted) and starts a new, empty scan. False when that didn't work.
     */
    suspend fun setAside(): Boolean {
        checked.first { it }
        return mutex.withLock {
            withContext(Dispatchers.IO) {
                if (!_unreadable.value) {
                    true
                } else {
                    val aside = UploadQueue.freeName(context.filesDir, ASIDE)
                    if (dir.renameTo(aside)) {
                        dir.mkdirs()
                        _pages.value = emptyList()
                        _unreadable.value = false
                        true
                    } else {
                        false
                    }
                }
            }
        }
    }

    // Last in the class, so everything above exists before the background check starts.
    init {
        scope.launch(Dispatchers.IO) {
            try {
                check()
            } catch (e: Throwable) {
                // Not sure the sealed photos can be opened: leave them alone.
                _unreadable.value = runCatching { _pages.value.any { SealedFile.isSealed(photo(it.id)) } }.getOrDefault(false)
            } finally {
                checked.value = true
            }
        }
    }

    companion object {
        const val MAX_PHOTO_SIDE = 3000
        private const val ASIDE = "scan-session.unreadable-"

        /** Photos in [dir] that aren't in the list, as whole pages in the order they were taken. (`<id>.p<version>.jpg` is a preview.) */
        fun rescued(dir: File, known: Set<String>): List<ScanPage> =
            dir.listFiles().orEmpty()
                .filter { it.name.endsWith(".jpg") && '.' !in it.name.removeSuffix(".jpg") && it.name.removeSuffix(".jpg") !in known }
                .sortedBy { it.lastModified() }
                .map { ScanPage(id = it.name.removeSuffix(".jpg"), version = 1) }
    }
}
