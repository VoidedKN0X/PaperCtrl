package com.vknxworks.paperctrl.scan

import com.vknxworks.paperctrl.ui.components.panelTop
import com.vknxworks.paperctrl.ui.theme.pulseBackground
import com.vknxworks.paperctrl.ui.components.CtrlSecondaryButton
import com.vknxworks.paperctrl.ui.theme.CtrlType
import com.vknxworks.paperctrl.ui.theme.CtrlShapes
import com.vknxworks.paperctrl.ui.components.ctrlSheet
import com.vknxworks.paperctrl.ui.theme.CtrlColors
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.vknxworks.paperctrl.R
import com.vknxworks.paperctrl.container
import com.vknxworks.paperctrl.data.api.UploadMeta
import com.vknxworks.paperctrl.data.queue.Staging
import com.vknxworks.paperctrl.ui.components.ConfirmDialog
import com.vknxworks.paperctrl.ui.components.Group
import com.vknxworks.paperctrl.ui.components.GroupRow
import com.vknxworks.paperctrl.ui.components.MessageView
import com.vknxworks.paperctrl.ui.components.PillButton
import androidx.compose.material.icons.outlined.SaveAlt
import com.vknxworks.paperctrl.data.files.LocalFile
import com.vknxworks.paperctrl.ui.components.ScreenTopBar
import com.vknxworks.paperctrl.ui.components.rememberDragToSort
import com.vknxworks.paperctrl.ui.nav.LocalNavigator
import com.vknxworks.paperctrl.ui.nav.PageEditRoute
import com.vknxworks.paperctrl.ui.nav.ScanRoute
import com.vknxworks.paperctrl.ui.nav.ScannerRoute
import com.vknxworks.paperctrl.ui.upload.MetadataEditor
import kotlinx.coroutines.launch
import java.io.File

/** The pages scanned so far: reorder by long-pressing and dragging, tap to edit, then upload. */
@Composable
fun ScanReviewScreen() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val pages by c.scan.pages.collectAsStateWithLifecycle()
    var order by remember { mutableStateOf<List<String>?>(null) }
    val shown = order?.let { ids -> ids.mapNotNull { id -> pages.firstOrNull { it.id == id } } } ?: pages
    var discard by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }
    var savingPdf by remember { mutableStateOf(false) }
    val saveScope = rememberCoroutineScope()
    val pdfQuality = c.settings.settings.collectAsStateWithLifecycle().value.pdfQuality.quality
    val gridState = rememberLazyGridState()
    val sort = rememberDragToSort(gridState) { held, target ->
        val list = order.orEmpty().toMutableList()
        val from = list.indexOf(held)
        val to = list.indexOf(target)
        (from >= 0 && to >= 0).also { ok ->
            if (ok) {
                list.add(to, list.removeAt(from))
                order = list
            }
        }
    }

    Scaffold(
        modifier = Modifier.pulseBackground(),
        contentWindowInsets = WindowInsets(0),
        containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
        topBar = {
            ScreenTopBar(pluralTitle(pages.size)) {
                if (pages.isNotEmpty()) {
                    if (savingPdf) {
                        CircularProgressIndicator(Modifier.padding(horizontal = 12.dp).size(20.dp), color = CtrlColors.AccentText, strokeWidth = 2.dp)
                    } else {
                        // A PDF of the pages in Downloads/PaperCtrl, without uploading. The pages stay here.
                        IconButton(onClick = {
                            savingPdf = true
                            saveScope.launch {
                                val saved = runCatching {
                                    val dir = c.queue.newStagingDir()
                                    try {
                                        val pdf = File(dir, "scan.pdf")
                                        c.scan.writePdf(pdf, pdfQuality)
                                        c.files.saveToDownloads(LocalFile(pdf, "Scan ${Staging.timestamp()}.pdf", "application/pdf"))
                                    } finally {
                                        c.queue.discardStaging(dir)
                                    }
                                }
                                savingPdf = false
                                Toast.makeText(
                                    context,
                                    saved.fold({ context.getString(R.string.scan_pdf_saved, it) }, { context.getString(R.string.scan_pdf_failed) }),
                                    Toast.LENGTH_LONG,
                                ).show()
                            }
                        }) { Icon(Icons.Outlined.SaveAlt, stringResource(R.string.scan_save_pdf)) }
                    }
                }
                if (pages.isNotEmpty()) IconButton(onClick = { discard = true }) { Icon(Icons.Outlined.DeleteSweep, stringResource(R.string.scan_discard)) }
            }
        },
        bottomBar = {
            if (pages.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CtrlSecondaryButton(stringResource(R.string.scan_add_pages), onClick = { nav.navigate(ScannerRoute()) }, icon = Icons.Outlined.AddAPhoto)
                    PillButton(stringResource(R.string.scan_upload), onClick = { uploading = true }, modifier = Modifier.weight(1f))
                }
            }
        },
    ) { padding ->
        if (pages.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize()) {
                MessageView(
                    Icons.Outlined.DocumentScanner,
                    stringResource(R.string.scan_no_pages),
                    stringResource(R.string.scan_no_pages_body),
                    actionLabel = stringResource(R.string.scan_start),
                    onAction = { nav.navigate(ScannerRoute()) },
                )
            }
            return@Scaffold
        }
        Column(Modifier.padding(padding).fillMaxSize()) {
            Text(
                stringResource(R.string.scan_reorder_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(150.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().then(
                    sort.gestures(
                        Unit,
                        onStart = { order = c.scan.pages.value.map { it.id } },
                        onDone = { lifted ->
                            val final = order
                            if (lifted && final != null) c.appScope.launch { c.scan.reorder(final) }
                            order = null
                        },
                    ),
                ),
            ) {
                itemsIndexed(shown, key = { _, p -> p.id }) { i, page ->
                    PageCard(
                        page = page,
                        number = i + 1,
                        modifier = sort.item(page.id),
                        lifted = page.id == sort.held,
                        onClick = { nav.navigate(PageEditRoute(page.id)) },
                    )
                }
            }
        }
    }

    if (discard) {
        ConfirmDialog(
            stringResource(R.string.scan_discard_title),
            stringResource(R.string.scan_discard_body),
            stringResource(R.string.scan_discard),
            onDismiss = { discard = false },
        ) {
            discard = false
            c.appScope.launch { c.scan.clear() }
            nav.back()
        }
    }

    if (uploading) UploadSheet(pageCount = pages.size, onDismiss = { uploading = false })
}

@Composable
private fun pluralTitle(n: Int): String =
    androidx.compose.ui.res.pluralStringResource(R.plurals.scan_pages_title, n, n)

@Composable
private fun PageCard(page: ScanPage, number: Int, modifier: Modifier, lifted: Boolean, onClick: () -> Unit) {
    val c = LocalContext.current.container
    var file by remember(page.id) { mutableStateOf<ByteArray?>(null) }
    var blank by remember(page.id) { mutableStateOf(false) }
    LaunchedEffect(page.id, page.version) {
        file = c.scan.previewImage(page, 600)
        blank = file?.let { looksBlank(it) } ?: false
    }
    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f)
                .shadow(if (lifted) 12.dp else 2.dp, MaterialTheme.shapes.medium)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(if (lifted) 2.dp else 0.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                .clickable(enabled = !lifted, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (file == null) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                AsyncImage(model = file, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
            // Easter egg: an empty page gets a raised eyebrow.
            if (blank) {
                Surface(shape = CtrlShapes.Chip, color = MaterialTheme.colorScheme.surfaceContainerHighest, modifier = Modifier.align(Alignment.TopCenter).padding(8.dp)) {
                    Text(
                        stringResource(R.string.egg_blank_page),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
            Surface(shape = CtrlShapes.Chip, color = CtrlColors.Accent, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)) {
                Text(
                    "%02d".format(number),
                    color = CtrlColors.OnAccent,
                    style = CtrlType.Status,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** Turns the pages into one PDF and queues it, with optional details. */
@Composable
private fun UploadSheet(pageCount: Int, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    var meta by remember { mutableStateOf(UploadMeta()) }
    var details by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val serverId = active?.server?.id

    ModalBottomSheet(modifier = panelTop().ctrlSheet(), 
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CtrlColors.Surface,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Text(
                stringResource(R.string.scan_upload_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            Group(footer = stringResource(R.string.scan_upload_footer, stringResource(settings.pdfQuality.label))) {
                GroupRow(
                    stringResource(R.string.share_details),
                    stringResource(if (details) R.string.share_details_on else R.string.share_details_off),
                    icon = Icons.Outlined.Tune,
                    onClick = { details = !details },
                    trailing = { Icon(if (details) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null) },
                )
            }
            AnimatedVisibility(details && serverId != null) {
                if (serverId != null) MetadataEditor(serverId, meta, onChange = { meta = it }, showTitle = true)
            }
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                if (busy) {
                    CircularProgressIndicator(Modifier.size(32.dp))
                } else {
                    PillButton(
                        stringResource(if (details && !meta.isEmpty) R.string.share_upload_details else R.string.share_upload_quick),
                        enabled = serverId != null,
                        onClick = {
                            val id = serverId ?: return@PillButton
                            busy = true
                            scope.launch {
                                val ok = runCatching {
                                    val dir = c.queue.newStagingDir()
                                    val pdf = File(dir, "scan.pdf")
                                    c.scan.writePdf(pdf, settings.pdfQuality.quality)
                                    c.queue.enqueue(id, pdf, "Scan ${Staging.timestamp()}.pdf", "application/pdf", if (details) meta else UploadMeta())
                                    c.queue.discardStaging(dir)
                                }.isSuccess
                                if (ok) {
                                    c.scan.clear()
                                    Toast.makeText(context, context.getString(R.string.scan_queued), Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                    nav.nav.popBackStack(ScanRoute, inclusive = false)
                                } else {
                                    busy = false
                                    Toast.makeText(context, context.getString(R.string.share_prepare_failed), Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}


/** True when a page preview is (almost) one flat tone: nothing written on it. Runs off the main thread. */
private suspend fun looksBlank(jpeg: ByteArray): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
    runCatching {
        val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
        val b = android.graphics.BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, opts) ?: return@runCatching false
        val w = b.width; val h = b.height
        // Skip the outer 8 % where shadows and paper edges sit.
        val x0 = w * 8 / 100; val y0 = h * 8 / 100
        var n = 0; var sum = 0.0; var sq = 0.0
        for (y in y0 until h - y0 step 2) for (x in x0 until w - x0 step 2) {
            val px = b.getPixel(x, y)
            val l = 0.299 * ((px shr 16) and 0xFF) + 0.587 * ((px shr 8) and 0xFF) + 0.114 * (px and 0xFF)
            sum += l; sq += l * l; n++
        }
        b.recycle()
        if (n == 0) return@runCatching false
        val mean = sum / n
        val sd = kotlin.math.sqrt((sq / n - mean * mean).coerceAtLeast(0.0))
        mean > 150 && sd < 6
    }.getOrDefault(false)
}
