package com.vknxworks.paperctrl.ui.docs

import com.vknxworks.paperctrl.ui.components.textLines
import com.vknxworks.paperctrl.ui.nav.ScrollToTopOnReselect
import com.vknxworks.paperctrl.ui.nav.DocumentsRoute
import androidx.compose.ui.text.style.TextOverflow
import com.vknxworks.paperctrl.ui.components.ctrlMenuItemColors
import com.vknxworks.paperctrl.ui.components.CtrlDropdownMenu
import com.vknxworks.paperctrl.ui.components.LoadingView
import com.vknxworks.paperctrl.ui.components.SectionLabel
import com.vknxworks.paperctrl.ui.components.TabTitle
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import com.vknxworks.paperctrl.ui.components.StatusDot
import com.vknxworks.paperctrl.ui.theme.CtrlColors
import com.vknxworks.paperctrl.ui.theme.CtrlShapes
import com.vknxworks.paperctrl.ui.components.CtrlTextField
import com.vknxworks.paperctrl.ui.components.ctrlFieldColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vknxworks.paperctrl.R
import com.vknxworks.paperctrl.container
import com.vknxworks.paperctrl.data.api.SavedView
import com.vknxworks.paperctrl.data.api.autocomplete
import com.vknxworks.paperctrl.data.api.savedViews
import com.vknxworks.paperctrl.data.search.DocumentQuery
import com.vknxworks.paperctrl.data.search.SortField
import com.vknxworks.paperctrl.data.search.TextMode
import com.vknxworks.paperctrl.ui.components.LocalBottomClearance
import com.vknxworks.paperctrl.ui.components.MessageView
import com.vknxworks.paperctrl.ui.components.SwitchAddressBar
import com.vknxworks.paperctrl.ui.nav.DocumentRoute
import com.vknxworks.paperctrl.ui.nav.LocalNavigator
import com.vknxworks.paperctrl.ui.theme.Gutter
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sell
import com.vknxworks.paperctrl.data.api.Found
import com.vknxworks.paperctrl.ui.components.LiveUpdates
import androidx.compose.material3.TextButton
import com.vknxworks.paperctrl.ui.nav.OfflineRoute
import com.vknxworks.paperctrl.data.api.FoundKind
import com.vknxworks.paperctrl.data.api.globalSearch
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/** The whole library: search, saved views, filters, list or grid, selection for bulk edits. */
@Composable
fun DocumentsTab() {
    val context = LocalContext.current
    val c = context.container
    val nav = LocalNavigator.current
    val focus = LocalFocusManager.current
    val session by c.sessions.active.collectAsStateWithLifecycle()
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val serverId = session?.server?.id ?: return
    val model: DocumentListModel = viewModel(key = "documents-$serverId") { DocumentListModel(c, context.applicationContext, "documents") }
    val md = rememberMetadata()
    var text by rememberSaveable { mutableStateOf(model.query.text) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    // Paperless' global search: labels, saved views and document titles that match what's typed.
    var found by remember { mutableStateOf<List<Found>>(emptyList()) }
    var filters by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var views by remember { mutableStateOf<List<SavedView>>(emptyList()) }
    val pending by c.pendingQuery.collectAsStateWithLifecycle()

    // Opened with a filter from elsewhere (Organise, "More like this").
    LaunchedEffect(pending) {
        pending?.let { q ->
            text = q.text
            model.load(q)
            c.pendingQuery.value = null
        }
    }
    LaunchedEffect(serverId) {
        if (!model.loaded && pending == null) model.load(model.query)
        val s = session ?: return@LaunchedEffect
        views = runCatching { orderViews(s.client.savedViews(), runCatching { s.client.uiSettings().settings }.getOrNull()) }.getOrDefault(emptyList())
    }
    // Search as you type, after a short pause.
    LaunchedEffect(text) {
        if (text == model.query.text) return@LaunchedEffect
        delay(400)
        model.load(model.query.copy(text = text, savedViewId = null))
        val s = session
        suggestions = if (s != null && text.trim().length >= 2 && model.query.textMode != TextMode.ASN) {
            s.client.autocomplete(text.trim().substringAfterLast(' ')).filterNot { it.equals(text.trim(), true) }.take(5)
        } else {
            emptyList()
        }
        found = if (s != null && text.trim().length >= 3) runCatching { s.client.globalSearch(text) }.getOrDefault(emptyList()) else emptyList()
    }

    // Live updates: the list looks at the server again every 30 seconds while it's on show.
    LiveUpdates(settings.liveUpdates && selected.isEmpty()) { model.quietRefresh() }

    val q = model.query
    // On its side a phone is too low for a head that stays: with large text, no document was left between it and the bar
    // for the selection. There the head scrolls away with the list.
    val low = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    val head: @Composable () -> Unit = {
        TabTitle(stringResource(R.string.tab_documents))
        Row(Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            CtrlTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(stringResource(R.string.documents_search_hint, stringResource(q.textMode.label))) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (text.isNotEmpty()) IconButton(onClick = { text = ""; suggestions = emptyList(); found = emptyList() }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear)) }
                },
                singleLine = true,
                shape = CtrlShapes.Field,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); suggestions = emptyList() }),
                colors = ctrlFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        if (suggestions.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                suggestions.forEach { s ->
                    Surface(
                        shape = CtrlShapes.Chip,
                        color = CtrlColors.Raised,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CtrlColors.ControlOutline),
                        modifier = Modifier.clickable {
                            val words = text.trim().split(' ').dropLast(1)
                            text = (words + s).joinToString(" ")
                            suggestions = emptyList()
                        },
                    ) { Text(s, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) }
                }
            }
        }
        if (found.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                found.forEach { f ->
                    Surface(
                        shape = CtrlShapes.Chip,
                        color = CtrlColors.Surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CtrlColors.ControlOutline),
                        modifier = Modifier.clickable {
                            val target = when (f.kind) {
                                FoundKind.DOCUMENT -> null
                                FoundKind.TAG -> DocumentQuery(tags = setOf(f.id))
                                FoundKind.CORRESPONDENT -> DocumentQuery(correspondents = setOf(f.id))
                                FoundKind.TYPE -> DocumentQuery(documentTypes = setOf(f.id))
                                FoundKind.PATH -> DocumentQuery(storagePaths = setOf(f.id))
                                FoundKind.FIELD -> DocumentQuery(customFields = setOf(f.id))
                                FoundKind.VIEW -> views.firstOrNull { it.id == f.id }?.let { DocumentQuery.fromSavedView(it) } ?: DocumentQuery()
                            }
                            if (target == null) {
                                nav.navigate(DocumentRoute(f.id))
                            } else {
                                focus.clearFocus()
                                suggestions = emptyList()
                                found = emptyList()
                                text = ""
                                model.load(target)
                            }
                        },
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                when (f.kind) {
                                    FoundKind.DOCUMENT -> Icons.Outlined.Description
                                    FoundKind.TAG -> Icons.Outlined.Sell
                                    FoundKind.CORRESPONDENT -> Icons.Outlined.Person
                                    FoundKind.TYPE -> Icons.Outlined.Category
                                    FoundKind.PATH -> Icons.Outlined.Folder
                                    FoundKind.FIELD -> Icons.Outlined.EditNote
                                    FoundKind.VIEW -> Icons.Outlined.Bookmarks
                                },
                                stringResource(
                                    when (f.kind) {
                                        FoundKind.DOCUMENT -> R.string.found_document
                                        FoundKind.TAG -> R.string.found_tag
                                        FoundKind.CORRESPONDENT -> R.string.meta_correspondent
                                        FoundKind.TYPE -> R.string.meta_type
                                        FoundKind.PATH -> R.string.meta_storage_path
                                        FoundKind.FIELD -> R.string.found_field
                                        FoundKind.VIEW -> R.string.found_view
                                    },
                                ),
                                Modifier.size(16.dp),
                                tint = CtrlColors.Muted,
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(f.name, style = MaterialTheme.typography.labelLarge, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        // Saved views and the toolbar.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter - 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BadgedBox(badge = { if (q.filterCount > 0) Badge { Text("${q.filterCount}") } }) {
                FilterChip(selected = q.filterCount > 0, onClick = { filters = true }, label = { Text(stringResource(R.string.filters)) }, leadingIcon = { Icon(Icons.Outlined.FilterList, null, Modifier.size(18.dp)) })
            }
            Box {
                FilterChip(
                    selected = false,
                    onClick = { sortMenu = true },
                    label = { Text(stringResource(q.sort.label) + if (q.reverse) " ↓" else " ↑") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Sort, null, Modifier.size(18.dp)) },
                )
                CtrlDropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                    SortField.entries.filter { it != SortField.SCORE || q.isFullText }.forEach { f ->
                        DropdownMenuItem(
                            colors = ctrlMenuItemColors(),
                            text = { Text(stringResource(f.label) + if (f == q.sort) (if (q.reverse) "  ↓" else "  ↑") else "") },
                            onClick = {
                                sortMenu = false
                                model.load(q.copy(sort = f, reverse = if (f == q.sort) !q.reverse else f != SortField.TITLE && f != SortField.CORRESPONDENT, savedViewId = null))
                            },
                        )
                    }
                }
            }
            IconButton(onClick = { c.change { c.settings.update { it.copy(documentsGrid = !settings.documentsGrid) } } }) {
                Icon(if (settings.documentsGrid) Icons.Outlined.ViewList else Icons.Outlined.GridView, stringResource(R.string.documents_toggle_view))
            }
            views.forEach { v ->
                FilterChip(
                    selected = q.savedViewId == v.id,
                    onClick = {
                        text = ""
                        model.load(if (q.savedViewId == v.id) DocumentQuery() else DocumentQuery.fromSavedView(v))
                    },
                    label = { Text(v.name) },
                )
            }
        }
        if (q.moreLike != null) {
            Row(Modifier.fillMaxWidth().padding(horizontal = Gutter), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.documents_more_like, q.moreLikeTitle ?: "#${q.moreLike}"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { model.load(DocumentQuery()) }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear)) }
            }
        }
        if (model.offline) OfflineBanner()
        if (model.offline || (model.loaded && model.items.isEmpty() && model.error != null)) {
            val kept by c.offline.kept.collectAsStateWithLifecycle()
            if (kept.any { it.startsWith("$serverId/") }) {
                TextButton(onClick = { nav.navigate(OfflineRoute) }, modifier = Modifier.padding(horizontal = Gutter - 8.dp)) {
                    Text(stringResource(R.string.offline_open_kept))
                }
            }
        }
        if (model.offline || (model.loaded && model.items.isEmpty() && model.error != null)) SwitchAddressBar { model.refresh() }
    }
    val message: @Composable () -> Unit = {
        when {
            model.items.isEmpty() && model.error != null -> MessageView(
                Icons.Outlined.CloudOff, stringResource(R.string.load_failed), model.error,
                actionLabel = stringResource(R.string.retry), onAction = { model.refresh() },
            )
            model.items.isEmpty() && model.loaded -> MessageView(
                Icons.Outlined.Description,
                stringResource(R.string.documents_none),
                stringResource(if (q.filterCount > 0 || text.isNotBlank()) R.string.documents_none_filtered else R.string.documents_none_body),
            )
        }
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        if (!low) head()
        Box(Modifier.weight(1f)) {
            PullToRefreshBox(isRefreshing = model.refreshing, onRefresh = { model.refresh() }, modifier = Modifier.fillMaxSize()) {
                when {
                    !low && !model.loaded && model.loading -> LoadingView()
                    !low && model.items.isEmpty() -> message()
                    else -> DocumentResults(model, md, settings.documentsGrid, selected, head.takeIf { low }, message, onSelect = { id ->
                        selected = if (id in selected) selected - id else selected + id
                    }) { id ->
                        if (selected.isNotEmpty()) {
                            selected = if (id in selected) selected - id else selected + id
                        } else {
                            nav.navigate(DocumentRoute(id))
                        }
                    }
                }
            }
        }
        if (selected.isNotEmpty()) {
            BulkBar(selected, md, onClear = { selected = emptySet() }, extended = true, onChanged = { removed ->
                if (removed) model.remove(selected)
                selected = emptySet()
                model.refresh()
            })
        }
    }

    if (filters) {
        FilterSheet(q, md, onDismiss = { filters = false }) { updated ->
            filters = false
            model.load(updated.copy(text = text, savedViewId = null))
        }
    }
}

@Composable
private fun DocumentResults(
    model: DocumentListModel,
    md: com.vknxworks.paperctrl.data.metadata.ServerMetadata,
    grid: Boolean,
    selected: Set<Int>,
    // Low window: what stands above the list otherwise, and the message instead of documents.
    head: (@Composable () -> Unit)?,
    message: @Composable () -> Unit,
    onSelect: (Int) -> Unit,
    onOpen: (Int) -> Unit,
) {
    val bottom = LocalBottomClearance.current + 16.dp
    val header: @Composable () -> Unit = {
        if (model.items.isEmpty()) message() else SectionLabel(
            pluralStringResource(R.plurals.documents_count, model.total, model.total),
            Modifier.padding(horizontal = if (grid) 4.dp else Gutter, vertical = 8.dp),
        )
    }
    // With the search field in the list, the list ends above the keyboard, so that you see what you type.
    val fill = if (head != null) Modifier.fillMaxSize().imePadding() else Modifier.fillMaxSize()
    val footer: @Composable () -> Unit = {
        if (model.loading) Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp), color = CtrlColors.AccentText) }
    }
    if (grid) {
        val state = rememberLazyGridState()
        ScrollToTopOnReselect(DocumentsRoute, state)
        val nearEnd by remember { derivedStateOf { model.items.isNotEmpty() && (state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) >= state.layoutInfo.totalItemsCount - 6 } }
        LaunchedEffect(state) { snapshotFlow { nearEnd }.distinctUntilChanged().collect { if (it) model.loadMore() } }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            state = state,
            contentPadding = PaddingValues(start = Gutter, end = Gutter, bottom = bottom),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = fill,
        ) {
            if (head != null) item(span = { GridItemSpan(maxLineSpan) }) {
                // (over the grid's own margins, the head has them itself)
                Column(
                    Modifier.layout { m, c ->
                        val g = Gutter.roundToPx()
                        val x = m.measure(c.copy(minWidth = c.maxWidth + 2 * g, maxWidth = c.maxWidth + 2 * g))
                        layout(c.maxWidth, x.height) { x.place(-g, 0) }
                    },
                ) { head() }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { header() }
            items(model.items, key = { it.id }) { d ->
                DocumentCard(d, md, d.id in selected, selected.isNotEmpty(), onClick = { onOpen(d.id) }, onLongClick = { onSelect(d.id) })
            }
            item(span = { GridItemSpan(maxLineSpan) }) { footer() }
        }
    } else {
        val state = rememberLazyListState()
        ScrollToTopOnReselect(DocumentsRoute, state)
        val nearEnd by remember { derivedStateOf { model.items.isNotEmpty() && (state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) >= state.layoutInfo.totalItemsCount - 6 } }
        LaunchedEffect(state) { snapshotFlow { nearEnd }.distinctUntilChanged().collect { if (it) model.loadMore() } }
        LazyColumn(state = state, contentPadding = PaddingValues(bottom = bottom), modifier = fill) {
            if (head != null) item { Column { head() } }
            item { header() }
            items(model.items, key = { it.id }) { d ->
                DocumentRow(d, md, d.id in selected, selected.isNotEmpty(), onClick = { onOpen(d.id) }, onLongClick = { onSelect(d.id) })
            }
            item { footer() }
        }
    }
}

@Composable
fun OfflineBanner() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 4.dp).clip(CtrlShapes.Control).background(CtrlColors.Surface)
            .border(1.dp, CtrlColors.Outline, CtrlShapes.Control).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusDot(CtrlColors.Disabled)
        Spacer(Modifier.size(10.dp))
        Icon(Icons.Outlined.CloudOff, null, Modifier.size(18.dp), tint = CtrlColors.Muted)
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.offline_banner), style = MaterialTheme.typography.bodySmall, color = CtrlColors.Muted)
    }
}

/** Saved views marked for the dashboard or sidebar first, then the rest by name. */
private fun orderViews(all: List<SavedView>, uiSettings: JsonObject?): List<SavedView> {
    val sv = uiSettings?.get("saved_views") as? JsonObject
    fun ids(key: String) = (sv?.get(key) as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.intOrNull }.orEmpty()
    val featured = (ids("dashboard_views_visible_ids") + ids("sidebar_views_visible_ids")).distinct()
    val flagged = all.filter { it.showOnDashboard || it.showInSidebar }.map { it.id }
    val first = (featured + flagged).distinct()
    return all.sortedWith(compareBy<SavedView> { v -> first.indexOf(v.id).let { if (it < 0) Int.MAX_VALUE else it } }.thenBy { it.name.lowercase() })
}
