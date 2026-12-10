package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.EditNote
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BibleBook
import com.example.data.BibleTranslation
import com.example.data.BibleVerse
import com.example.data.BookmarkEntity
import com.example.data.HighlightColor
import com.example.data.HighlightEntity
import com.example.data.NoteCategory
import com.example.data.NoteEntity
import com.example.ui.theme.ScriptureSerifFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    uiState: BibleUiState,
    bookmarks: List<BookmarkEntity>,
    highlights: List<HighlightEntity>,
    notes: List<NoteEntity>,
    onSelectPrimaryChapter: (Int, Int, Int?) -> Unit,
    onSelectTopChapter: (Int, Int, Int?) -> Unit,
    onNavigatePrimaryDelta: (Int) -> Unit,
    onTogglePrimaryTranslation: (BibleTranslation) -> Unit,
    onToggleTopTranslation: (BibleTranslation) -> Unit,
    onToggleSplitScreen: (Boolean?) -> Unit,
    onSwapSplitPanes: () -> Unit,
    onUpdatePrimaryThreeBox: (String?, String?, String?) -> Unit,
    onSubmitPrimaryThreeBox: () -> Unit,
    onUpdateInlinePlainTextQuery: (String) -> Unit,
    onSubmitInlinePlainTextSearch: () -> Unit,
    onUpdateTopThreeBox: (String?, String?, String?) -> Unit,
    onSubmitTopThreeBox: () -> Unit,
    onOpenBookmarksSheet: () -> Unit,
    onSetReaderFontSize: (Float) -> Unit,
    onSelectVerse: (BibleVerse, BibleTranslation, Boolean) -> Unit,
    onDismissVerseAction: () -> Unit,
    onToggleBookmark: (BibleVerse, BibleBook, BibleTranslation) -> Unit,
    onSetHighlight: (BibleVerse, BibleBook, HighlightColor?, BibleTranslation) -> Unit,
    onCreateNoteFromVerse: (NoteCategory, BibleVerse, BibleBook, BibleTranslation) -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.verseId }.toSet() }
    val highlightsMap = remember(highlights) { highlights.associateBy { it.verseId } }
    val notesCountByVerse = remember(notes) {
        notes.filter { it.bookId != null && it.chapter != null && it.verse != null }
            .groupingBy { "${it.bookId}_${it.chapter}_${it.verse}" }
            .eachCount()
    }

    val view = LocalView.current
    DisposableEffect(uiState.prefs.keepScreenAwakeReading) {
        view.keepScreenOn = uiState.prefs.keepScreenAwakeReading
        onDispose { view.keepScreenOn = false }
    }

    var pickerTargetTopPane by remember { mutableStateOf<Boolean?>(null) }
    var showFontSlider by remember { mutableStateOf(false) }
    var showBibleFinderPanel by remember { mutableStateOf(true) }

    val primaryBook = uiState.booksById[uiState.primaryBookId]
    val topBook = uiState.booksById[uiState.topBookId]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                top = statusBarTop,
                bottom = bottomBarPadding.calculateBottomPadding()
            )
    ) {
        // Unified Top Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Primary Book/Chapter selector pill
                    Surface(
                        onClick = { pickerTargetTopPane = false },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("primary_book_picker_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (primaryBook != null) {
                                    "${primaryBook.displayName(uiState.prefs.primaryTranslation)} ${uiState.primaryChapter}"
                                } else {
                                    "John 3"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = "Choose Book and Chapter",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TranslationTogglePill(
                            selected = uiState.prefs.primaryTranslation,
                            onSelect = onTogglePrimaryTranslation,
                            testTagPrefix = "primary_trans"
                        )

                        if (!uiState.isSplitScreen) {
                            IconButton(
                                onClick = { showBibleFinderPanel = !showBibleFinderPanel },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_finder_panel_btn")
                            ) {
                                Icon(
                                    imageVector = if (showBibleFinderPanel) Icons.Filled.ExpandLess else Icons.Filled.Search,
                                    contentDescription = "Toggle Verse Finder & Search",
                                    tint = if (showBibleFinderPanel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleSplitScreen(null) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_split_screen_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Splitscreen,
                                contentDescription = if (uiState.isSplitScreen) "Close Split Screen" else "Split Screen Comparison",
                                tint = if (uiState.isSplitScreen) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        IconButton(
                            onClick = { showFontSlider = !showFontSlider },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("font_size_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatSize,
                                contentDescription = "Adjust Font Size",
                                tint = if (showFontSlider) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onOpenBookmarksSheet,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bible_bookmarks_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bookmarks,
                                contentDescription = "Bookmarks and Highlights",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Bible Splash Finder: 3 separate boxes (Book, Chapter, Verse) + English & Kiswahili Plain Text Search
                AnimatedVisibility(visible = !uiState.isSplitScreen && showBibleFinderPanel) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThreeBoxReferenceBar(
                            bookValue = uiState.primaryBookInput,
                            chapterValue = uiState.primaryChapterInput,
                            verseValue = uiState.primaryVerseInput,
                            onBookChange = { onUpdatePrimaryThreeBox(it, null, null) },
                            onChapterChange = { onUpdatePrimaryThreeBox(null, it, null) },
                            onVerseChange = { onUpdatePrimaryThreeBox(null, null, it) },
                            onSubmit = onSubmitPrimaryThreeBox,
                            errorMessage = uiState.primaryLookupError,
                            tagPrefix = "primary"
                        )

                        CompactSearchBar(
                            query = uiState.inlinePlainTextQuery,
                            onQueryChange = onUpdateInlinePlainTextQuery,
                            onSubmit = onSubmitInlinePlainTextSearch,
                            onSearchIconClick = onSubmitInlinePlainTextSearch,
                            placeholder = "Search plain text in English or Kiswahili...",
                            testTag = "primary_plain_text_search_input"
                        )
                    }
                }

                AnimatedVisibility(visible = showFontSlider) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Text ${uiState.prefs.readerFontSize.toInt()}pt",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = uiState.prefs.readerFontSize,
                            onValueChange = onSetReaderFontSize,
                            valueRange = 14f..26f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Reader Body: Either Split-Screen (Up & Down) OR Single-Pane / Inline Search
        if (uiState.isSplitScreen) {
            // TOP COMPARISON PANE
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { pickerTargetTopPane = true },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.testTag("top_pane_book_picker_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (topBook != null) {
                                            "TOP: ${topBook.displayName(uiState.prefs.compareTranslation)} ${uiState.topChapter}" +
                                                (uiState.topTargetVerse?.let { ":$it" } ?: "")
                                        } else {
                                            "TOP: Genesis 1"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = "Choose top comparison verse",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            TranslationTogglePill(
                                selected = uiState.prefs.compareTranslation,
                                onSelect = onToggleTopTranslation,
                                testTagPrefix = "top_trans"
                            )
                        }

                        // 3 unique input boxes for Top Comparison Pane: Book Name, Chapter, Verse
                        ThreeBoxReferenceBar(
                            bookValue = uiState.topBookInput,
                            chapterValue = uiState.topChapterInput,
                            verseValue = uiState.topVerseInput,
                            onBookChange = { onUpdateTopThreeBox(it, null, null) },
                            onChapterChange = { onUpdateTopThreeBox(null, it, null) },
                            onVerseChange = { onUpdateTopThreeBox(null, null, it) },
                            onSubmit = onSubmitTopThreeBox,
                            errorMessage = uiState.topSearchStatus,
                            tagPrefix = "top_pane"
                        )
                    }

                    VerseListPane(
                        verses = uiState.topVerses,
                        translation = uiState.prefs.compareTranslation,
                        targetVerse = uiState.topTargetVerse,
                        fontSizeSp = uiState.prefs.readerFontSize - 1f,
                        lineSpacingMultiplier = uiState.prefs.readerLineSpacing,
                        bookmarkedIds = bookmarkedIds,
                        highlightsMap = highlightsMap,
                        notesCountByVerse = notesCountByVerse,
                        onVerseTap = { verse ->
                            onSelectVerse(verse, uiState.prefs.compareTranslation, true)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Middle Split Divider Bar
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Split Compare • Top & Bottom",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = onSwapSplitPanes,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("swap_split_panes_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapVert,
                                contentDescription = "Swap top and bottom verses",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Swap", style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(
                            onClick = { onToggleSplitScreen(false) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("close_split_screen_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Exit split screen",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Exit Split", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // BOTTOM PRIMARY PANE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                VerseListPane(
                    verses = uiState.primaryVerses,
                    translation = uiState.prefs.primaryTranslation,
                    targetVerse = uiState.primaryTargetVerse,
                    fontSizeSp = uiState.prefs.readerFontSize - 1f,
                    lineSpacingMultiplier = uiState.prefs.readerLineSpacing,
                    bookmarkedIds = bookmarkedIds,
                    highlightsMap = highlightsMap,
                    notesCountByVerse = notesCountByVerse,
                    onVerseTap = { verse ->
                        onSelectVerse(verse, uiState.prefs.primaryTranslation, false)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else if (uiState.inlinePlainTextQuery.trim().length >= 2) {
            // Live English & Kiswahili Plain Text Search Results right inside Bible screen
            Column(modifier = Modifier.weight(1f)) {
                if (uiState.isInlineSearching) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${uiState.inlineSearchResults.size} matching verses (English & Kiswahili)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = { onUpdateInlinePlainTextQuery("") }) {
                        Text("Back to Chapter")
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.inlineSearchResults, key = { it.verse.id }) { res ->
                        val v = res.verse
                        val b = res.book
                        val isBookmarked = bookmarkedIds.contains(v.id)
                        val hl = highlightsMap[v.id]?.highlightColor()
                        Surface(
                            onClick = {
                                onSelectPrimaryChapter(b.id, v.chapter, v.verse)
                                onUpdateInlinePlainTextQuery("")
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = hl?.verseBackgroundColor() ?: MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${b.nameEn} ${v.chapter}:${v.verse}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row {
                                        IconButton(
                                            onClick = { onToggleBookmark(v, b, uiState.prefs.primaryTranslation) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Bookmark",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onSelectTopChapter(b.id, v.chapter, v.verse) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Splitscreen,
                                                contentDescription = "Compare in Top Split Pane",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "KJV: ${v.textKjv}",
                                    fontFamily = ScriptureSerifFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                                Text(
                                    text = "Kiswahili (ULB): ${v.textSw}",
                                    fontFamily = ScriptureSerifFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // SINGLE-PANE READER
            Box(modifier = Modifier.weight(1f)) {
                VerseListPane(
                    verses = uiState.primaryVerses,
                    translation = uiState.prefs.primaryTranslation,
                    targetVerse = uiState.primaryTargetVerse,
                    fontSizeSp = uiState.prefs.readerFontSize,
                    lineSpacingMultiplier = uiState.prefs.readerLineSpacing,
                    bookmarkedIds = bookmarkedIds,
                    highlightsMap = highlightsMap,
                    notesCountByVerse = notesCountByVerse,
                    onVerseTap = { verse ->
                        onSelectVerse(verse, uiState.prefs.primaryTranslation, false)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom Chapter Navigation Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onNavigatePrimaryDelta(-1) },
                        enabled = !(uiState.primaryBookId == 1 && uiState.primaryChapter == 1),
                        modifier = Modifier.testTag("prev_chapter_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        Text("Previous")
                    }
                    Text(
                        text = primaryBook?.let {
                            if (uiState.prefs.showBilingualBookNames) {
                                "${it.nameEn} • ${it.nameSw} ${uiState.primaryChapter}"
                            } else {
                                "${it.displayName(uiState.prefs.primaryTranslation)} ${uiState.primaryChapter}"
                            }
                        } ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )
                    TextButton(
                        onClick = { onNavigatePrimaryDelta(1) },
                        enabled = !(uiState.primaryBookId == 66 && uiState.primaryChapter == 22),
                        modifier = Modifier.testTag("next_chapter_btn")
                    ) {
                        Text("Next")
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    }

    // Book & Chapter Picker Modal Bottom Sheet
    pickerTargetTopPane?.let { isTop ->
        BookChapterPickerSheet(
            books = uiState.books,
            translation = if (isTop) uiState.prefs.compareTranslation else uiState.prefs.primaryTranslation,
            currentBookId = if (isTop) uiState.topBookId else uiState.primaryBookId,
            onSelectBookChapter = { bId, chap, verse ->
                if (isTop) {
                    onSelectTopChapter(bId, chap, verse)
                } else {
                    onSelectPrimaryChapter(bId, chap, verse)
                }
                pickerTargetTopPane = null
            },
            onDismiss = { pickerTargetTopPane = null }
        )
    }

    // Verse Action Modal Bottom Sheet (Highlight, Bookmark, Split Compare, Take Note, Copy)
    uiState.actionVerse?.let { (verse, translation) ->
        val book = uiState.booksById[verse.bookId]
        if (book != null) {
            VerseActionSheet(
                verse = verse,
                book = book,
                translation = translation,
                isBookmarked = bookmarkedIds.contains(verse.id),
                currentHighlight = highlightsMap[verse.id]?.highlightColor(),
                onToggleBookmark = { onToggleBookmark(verse, book, translation) },
                onSetHighlight = { color -> onSetHighlight(verse, book, color, translation) },
                onCompareInTopPane = {
                    onSelectTopChapter(book.id, verse.chapter, verse.verse)
                },
                onCreateNote = { category ->
                    onCreateNoteFromVerse(category, verse, book, translation)
                },
                onDismiss = onDismissVerseAction
            )
        }
    }
}

@Composable
private fun ThreeBoxReferenceBar(
    bookValue: String,
    chapterValue: String,
    verseValue: String,
    onBookChange: (String) -> Unit,
    onChapterChange: (String) -> Unit,
    onVerseChange: (String) -> Unit,
    onSubmit: () -> Unit,
    errorMessage: String?,
    tagPrefix: String
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DistinctMiniInput(
                value = bookValue,
                onValueChange = onBookChange,
                placeholder = "Book (e.g. John)",
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
                onDone = {},
                modifier = Modifier
                    .weight(1.9f)
                    .testTag("${tagPrefix}_book_input")
            )
            DistinctMiniInput(
                value = chapterValue,
                onValueChange = { txt -> onChapterChange(txt.filter { it.isDigit() }) },
                placeholder = "Ch",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
                onDone = {},
                modifier = Modifier
                    .weight(0.75f)
                    .testTag("${tagPrefix}_chapter_input")
            )
            DistinctMiniInput(
                value = verseValue,
                onValueChange = { txt -> onVerseChange(txt.filter { it.isDigit() }) },
                placeholder = "Vs",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Go,
                onDone = {
                    keyboard?.hide()
                    onSubmit()
                },
                modifier = Modifier
                    .weight(0.75f)
                    .testTag("${tagPrefix}_verse_input")
            )
            Surface(
                onClick = {
                    keyboard?.hide()
                    onSubmit()
                },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .height(40.dp)
                    .testTag("${tagPrefix}_three_box_go_btn")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "Go",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun DistinctMiniInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier.height(40.dp)
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(
                    onGo = { onDone() },
                    onDone = { onDone() },
                    onSearch = { onDone() }
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CompactSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSearchIconClick: () -> Unit,
    placeholder: String,
    testTag: String
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onSearchIconClick() }
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboard?.hide()
                            onSubmit()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun VerseListPane(
    verses: List<BibleVerse>,
    translation: BibleTranslation,
    targetVerse: Int?,
    fontSizeSp: Float,
    lineSpacingMultiplier: Float,
    bookmarkedIds: Set<Long>,
    highlightsMap: Map<Long, HighlightEntity>,
    notesCountByVerse: Map<String, Int>,
    onVerseTap: (BibleVerse) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(verses.firstOrNull()?.id, targetVerse) {
        if (targetVerse != null && verses.isNotEmpty()) {
            val idx = verses.indexOfFirst { it.verse == targetVerse }
            if (idx >= 0) {
                listState.animateScrollToItem(idx)
            }
        } else if (verses.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        items(verses, key = { it.id }) { verse ->
            val highlight = highlightsMap[verse.id]?.highlightColor()
            val isBookmarked = bookmarkedIds.contains(verse.id)
            val isTarget = targetVerse == verse.verse
            val noteCount = notesCountByVerse["${verse.bookId}_${verse.chapter}_${verse.verse}"] ?: 0

            val bgColor = when {
                highlight != null -> highlight.verseBackgroundColor()
                isTarget -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else -> Color.Transparent
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .then(
                        if (isTarget) {
                            Modifier.border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                RoundedCornerShape(10.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onVerseTap(verse) }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("verse_row_${verse.bookId}_${verse.chapter}_${verse.verse}"),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = (fontSizeSp * 0.78f).sp
                            )
                        ) {
                            append("${verse.verse}  ")
                        }
                        append(verse.textFor(translation))
                    },
                    fontFamily = ScriptureSerifFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * lineSpacingMultiplier).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )

                if (isBookmarked || noteCount > 0) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(start = 6.dp, top = 2.dp)
                    ) {
                        if (isBookmarked) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "Bookmarked verse",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (noteCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "$noteCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookChapterPickerSheet(
    books: List<BibleBook>,
    translation: BibleTranslation,
    currentBookId: Int,
    onSelectBookChapter: (Int, Int, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedBook by remember { mutableStateOf<BibleBook?>(null) }
    var testamentFilter by remember { mutableStateOf("ALL") }
    var filterQuery by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 360.dp, max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedBook == null) {
                Text(
                    text = "Select Book (Genesis – Revelation)",
                    style = MaterialTheme.typography.titleLarge
                )
                CompactSearchBar(
                    query = filterQuery,
                    onQueryChange = { filterQuery = it },
                    onSubmit = {},
                    onSearchIconClick = {},
                    placeholder = "Filter book name or abbreviation...",
                    testTag = "book_picker_filter"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All (66)", "OT" to "Old (39)", "NT" to "New (27)").forEach { (code, label) ->
                        FilterChip(
                            selected = testamentFilter == code,
                            onClick = { testamentFilter = code },
                            label = { Text(label) }
                        )
                    }
                }
                val filteredBooks = remember(books, testamentFilter, filterQuery) {
                    books.filter { b ->
                        val tMatch = testamentFilter == "ALL" || b.testament == testamentFilter
                        val q = filterQuery.trim().lowercase()
                        val qMatch = q.isEmpty() || b.nameEn.lowercase().contains(q) || b.nameSw.lowercase().contains(q)
                        tMatch && qMatch
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredBooks, key = { it.id }) { book ->
                        val isCurrent = book.id == currentBookId
                        Surface(
                            onClick = { selectedBook = book },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = book.nameEn,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${book.testament} • ${book.abbr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${book.chapterCount} ch",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else {
                val book = selectedBook!!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { selectedBook = null }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        Text("Books")
                    }
                    Text(
                        text = "${book.displayName(translation)} • Chapters",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.width(48.dp))
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 58.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items((1..book.chapterCount).toList()) { chapter ->
                        Surface(
                            onClick = { onSelectBookChapter(book.id, chapter, null) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$chapter",
                                    style = MaterialTheme.typography.titleMedium
                                )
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
private fun VerseActionSheet(
    verse: BibleVerse,
    book: BibleBook,
    translation: BibleTranslation,
    isBookmarked: Boolean,
    currentHighlight: HighlightColor?,
    onToggleBookmark: () -> Unit,
    onSetHighlight: (HighlightColor?) -> Unit,
    onCompareInTopPane: () -> Unit,
    onCreateNote: (NoteCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${book.nameEn} ${verse.chapter}:${verse.verse} • ${book.nameSw}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = translation.fullName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sheet_bookmark_toggle")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Verse",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            val text = "${book.nameEn} ${verse.chapter}:${verse.verse} (${translation.shortLabel})\n${verse.textFor(translation)}"
                            clipboard.setText(AnnotatedString(text))
                            onDismiss()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Verse"
                        )
                    }
                }
            }

            Text(
                text = verse.textFor(translation),
                fontFamily = ScriptureSerifFamily,
                fontSize = 16.sp,
                lineHeight = 24.sp
            )

            // Highlight Colors Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Highlight Verse",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightColor.entries.forEach { color ->
                        val selected = currentHighlight == color
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color.swatchColor())
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onSetHighlight(color) }
                                .testTag("highlight_color_${color.name.lowercase()}")
                        )
                    }
                    if (currentHighlight != null) {
                        OutlinedButton(onClick = { onSetHighlight(null) }) {
                            Text("Clear")
                        }
                    }
                }
            }

            HorizontalDivider()

            // Split Screen Compare Button
            Button(
                onClick = onCompareInTopPane,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compare_in_top_pane_btn")
            ) {
                Icon(Icons.Filled.Splitscreen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Compare in Top Split Screen")
            }

            // Quick Create Categorized Note from this Verse
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Write a Note on this Verse",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoteCategory.entries.forEach { cat ->
                        Surface(
                            onClick = { onCreateNote(cat) },
                            shape = RoundedCornerShape(12.dp),
                            color = cat.containerColor(),
                            border = BorderStroke(1.dp, cat.accentColor().copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("verse_note_quick_${cat.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(cat.emoji, fontSize = 18.sp)
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cat.accentColor(),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
