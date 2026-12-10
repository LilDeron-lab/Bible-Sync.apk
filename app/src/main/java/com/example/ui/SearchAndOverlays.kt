package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BibleBook
import com.example.data.BibleTranslation
import com.example.data.BibleVerse
import com.example.data.BookmarkEntity
import com.example.data.HighlightColor
import com.example.data.HighlightEntity
import com.example.data.RecentSearchEntity
import com.example.notifications.DailyVerseScheduler
import com.example.ui.theme.ScriptureSerifFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullBibleSearchDialog(
    uiState: BibleUiState,
    bookmarks: List<BookmarkEntity>,
    highlights: List<HighlightEntity>,
    recentSearches: List<RecentSearchEntity>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onSelectTranslationFilter: (BibleTranslation?) -> Unit,
    onDeleteRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onOpenVerseInPrimary: (Int, Int, Int) -> Unit,
    onOpenVerseInTopSplit: (Int, Int, Int) -> Unit,
    onToggleBookmark: (BibleVerse, BibleBook, BibleTranslation) -> Unit,
    onSetHighlight: (BibleVerse, BibleBook, HighlightColor?, BibleTranslation) -> Unit,
    onDismiss: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.verseId }.toSet() }
    val highlightsMap = remember(highlights) { highlights.associateBy { it.verseId } }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = statusBarTop + 8.dp)
            ) {
                // Header + Input
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close Search"
                        )
                    }
                    OutlinedTextField(
                        value = uiState.fullSearchQuery,
                        onValueChange = onQueryChange,
                        placeholder = {
                            Text("Keyword, phrase, or verse (e.g. love, upendo, John 3:16)")
                        },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.fullSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                keyboard?.hide()
                                onSubmitSearch(uiState.fullSearchQuery)
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("full_bible_search_input")
                    )
                }

                // Translation Filter Chips
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = uiState.searchTranslationFilter == null,
                        onClick = { onSelectTranslationFilter(null) },
                        label = { Text("All 3") }
                    )
                    FilterChip(
                        selected = uiState.searchTranslationFilter == BibleTranslation.KJV,
                        onClick = { onSelectTranslationFilter(BibleTranslation.KJV) },
                        label = { Text("KJV") }
                    )
                    FilterChip(
                        selected = uiState.searchTranslationFilter == BibleTranslation.SWULB,
                        onClick = { onSelectTranslationFilter(BibleTranslation.SWULB) },
                        label = { Text("Kiswahili (ULB)") }
                    )
                    FilterChip(
                        selected = uiState.searchTranslationFilter == BibleTranslation.BSB,
                        onClick = { onSelectTranslationFilter(BibleTranslation.BSB) },
                        label = { Text("BSB") }
                    )
                }

                if (uiState.isSearching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.fullSearchQuery.trim().length < 2) {
                        if (recentSearches.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Recent Searches",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    TextButton(onClick = onClearRecent) {
                                        Text("Clear All")
                                    }
                                }
                            }
                            item {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    recentSearches.forEach { entry ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.clickable {
                                                onQueryChange(entry.query)
                                                onSubmitSearch(entry.query)
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(entry.query, style = MaterialTheme.typography.labelMedium)
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Remove ${entry.query}",
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { onDeleteRecent(entry.query) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Search All 66 Books Offline",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Try searching English or Kiswahili keywords like \"shepherd\", \"upendo\", \"mchungaji\", or jump straight to \"John 3:16\" or \"Zaburi 23:1\".",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "${uiState.searchResults.size} matching verses found",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        items(uiState.searchResults, key = { it.verse.id }) { result ->
                            val verse = result.verse
                            val book = result.book
                            val isBookmarked = bookmarkedIds.contains(verse.id)
                            val highlight = highlightsMap[verse.id]?.highlightColor()
                            val activeTrans = uiState.searchTranslationFilter ?: uiState.prefs.primaryTranslation

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = highlight?.verseBackgroundColor() ?: MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${book.nameEn} ${verse.chapter}:${verse.verse}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            // Quick Gold Highlight toggle
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (highlight != null) highlight.swatchColor() else Color.Transparent
                                                    )
                                                    .clickable {
                                                        val next = if (highlight != null) null else HighlightColor.GOLD
                                                        onSetHighlight(verse, book, next, activeTrans)
                                                    }
                                                    .padding(2.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(HighlightColor.GOLD.swatchColor())
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleBookmark(verse, book, activeTrans) },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                    contentDescription = "Bookmark",
                                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (uiState.searchTranslationFilter == null || uiState.searchTranslationFilter == BibleTranslation.KJV) {
                                        HighlightedSnippetText(
                                            label = "KJV",
                                            text = verse.textKjv,
                                            query = uiState.fullSearchQuery
                                        )
                                    }
                                    if (uiState.searchTranslationFilter == null || uiState.searchTranslationFilter == BibleTranslation.SWULB) {
                                        HighlightedSnippetText(
                                            label = "Kiswahili",
                                            text = verse.textSw,
                                            query = uiState.fullSearchQuery
                                        )
                                    }
                                    if (uiState.searchTranslationFilter == BibleTranslation.BSB) {
                                        HighlightedSnippetText(
                                            label = "BSB",
                                            text = verse.textBsb,
                                            query = uiState.fullSearchQuery
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onOpenVerseInPrimary(book.id, verse.chapter, verse.verse) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Open Chapter", maxLines = 1)
                                        }
                                        Button(
                                            onClick = { onOpenVerseInTopSplit(book.id, verse.chapter, verse.verse) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Splitscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Compare Top", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightedSnippetText(label: String, text: String, query: String) {
    val q = query.trim()
    val highlightBg = HighlightColor.GOLD.verseBackgroundColor()
    val annotated = remember(text, q, highlightBg) {
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("$label: ")
            }
            if (q.length >= 2) {
                val lowerText = text.lowercase()
                val lowerQ = q.lowercase()
                var start = 0
                while (true) {
                    val idx = lowerText.indexOf(lowerQ, start)
                    if (idx < 0) {
                        append(text.substring(start))
                        break
                    }
                    append(text.substring(start, idx))
                    withStyle(SpanStyle(background = highlightBg, fontWeight = FontWeight.SemiBold)) {
                        append(text.substring(idx, idx + q.length))
                    }
                    start = idx + q.length
                }
            } else {
                append(text)
            }
        }
    }
    Text(
        text = annotated,
        fontFamily = ScriptureSerifFamily,
        fontSize = 15.sp,
        lineHeight = 22.sp
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksAndHighlightsSheet(
    bookmarks: List<BookmarkEntity>,
    highlights: List<HighlightEntity>,
    onOpenVerse: (Int, Int, Int) -> Unit,
    onCompareTop: (Int, Int, Int) -> Unit,
    onRemoveBookmark: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 540.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TabRow(selectedTabIndex = tabIndex) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Bookmarks (${bookmarks.size})") }
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("Highlights (${highlights.size})") }
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (tabIndex == 0) {
                    if (bookmarks.isEmpty()) {
                        item {
                            Text(
                                text = "No bookmarks yet. Tap any verse while reading or searching to bookmark it.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        items(bookmarks, key = { it.verseId }) { bm ->
                            Surface(
                                onClick = { onOpenVerse(bm.bookId, bm.chapter, bm.verse) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${bm.bookNameEn} ${bm.chapter}:${bm.verse} • ${bm.bookNameSw}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = bm.previewText,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { onCompareTop(bm.bookId, bm.chapter, bm.verse) }) {
                                        Icon(Icons.Filled.Splitscreen, contentDescription = "Compare in top split pane")
                                    }
                                    IconButton(onClick = { onRemoveBookmark(bm.verseId) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove bookmark")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (highlights.isEmpty()) {
                        item {
                            Text(
                                text = "No highlighted verses yet. Tap any verse and select a highlight color.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        items(highlights, key = { it.verseId }) { hl ->
                            val color = hl.highlightColor()
                            Surface(
                                onClick = { onOpenVerse(hl.bookId, hl.chapter, hl.verse) },
                                shape = RoundedCornerShape(14.dp),
                                color = color.verseBackgroundColor(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(color.swatchColor())
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${hl.bookNameEn} ${hl.chapter}:${hl.verse}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = hl.previewText,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyNotificationSheet(
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onUpdateSchedule: (Boolean, Int, Int) -> Unit,
    onSendTestNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var localHour by remember(hour) { mutableIntStateOf(hour) }
    var localMinute by remember(minute) { mutableIntStateOf(minute) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAction?.invoke()
        }
        pendingAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (DailyVerseScheduler.hasNotificationPermission(context) ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            action()
        } else {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily Verse Notification",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Receive an offline KJV & Kiswahili (ULB) verse every day",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { wantEnabled ->
                        if (wantEnabled) {
                            runWithNotificationPermission {
                                onUpdateSchedule(true, localHour, localMinute)
                            }
                        } else {
                            onUpdateSchedule(false, localHour, localMinute)
                        }
                    },
                    modifier = Modifier.testTag("daily_notif_switch")
                )
            }

            HorizontalDivider()

            Text(
                text = "Reminder Time: %02d:%02d".format(localHour, localMinute),
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("06:30" to (6 to 30), "07:30" to (7 to 30), "12:00" to (12 to 0), "20:00" to (20 to 0)).forEach { (label, hm) ->
                    FilterChip(
                        selected = localHour == hm.first && localMinute == hm.second,
                        onClick = {
                            localHour = hm.first
                            localMinute = hm.second
                            if (enabled) {
                                runWithNotificationPermission {
                                    onUpdateSchedule(true, localHour, localMinute)
                                }
                            }
                        },
                        label = { Text(label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        localHour = (localHour + 1) % 24
                        if (enabled) onUpdateSchedule(true, localHour, localMinute)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+1 Hour")
                }
                OutlinedButton(
                    onClick = {
                        localMinute = (localMinute + 15) % 60
                        if (enabled) onUpdateSchedule(true, localHour, localMinute)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+15 Min")
                }
            }

            Button(
                onClick = {
                    runWithNotificationPermission { onSendTestNow() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_test_notif_btn")
            ) {
                Text("Send Daily Verse Notification Now")
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
