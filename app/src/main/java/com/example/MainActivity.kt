package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.DailyVerseScheduler
import com.example.ui.AppTab
import com.example.ui.BibleScreen
import com.example.ui.BibleViewModel
import com.example.ui.BookmarksAndHighlightsSheet
import com.example.ui.DailyNotificationSheet
import com.example.ui.FullBibleSearchDialog
import com.example.ui.HomeScreen
import com.example.ui.LegalDocsScreen
import com.example.ui.NotesScreen
import com.example.ui.SettingsScreen
import com.example.ui.kids.KidsModeRoot
import com.example.ui.kids.KidsViewModel
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.NenoBibleTheme
import com.example.ui.theme.PureWhite

class MainActivity : ComponentActivity() {
    private val viewModel: BibleViewModel by viewModels()
    private val kidsViewModel: KidsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            NenoBibleTheme {
                NenoBibleApp(
                    viewModel = viewModel,
                    kidsViewModel = kidsViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val bookId = intent?.getIntExtra(DailyVerseScheduler.EXTRA_BOOK_ID, -1) ?: -1
        val chapter = intent?.getIntExtra(DailyVerseScheduler.EXTRA_CHAPTER, -1) ?: -1
        val verse = intent?.getIntExtra(DailyVerseScheduler.EXTRA_VERSE, -1) ?: -1
        if (bookId > 0 && chapter > 0) {
            viewModel.openChapter(bookId, chapter, if (verse > 0) verse else null, switchToBibleTab = true)
        }
    }
}

@Composable
fun NenoBibleApp(
    viewModel: BibleViewModel,
    kidsViewModel: KidsViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val filteredNotes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val highlights by viewModel.highlights.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBanner) {
        uiState.statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = PureWhite,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = CrispBorder, thickness = 1.dp)
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = PureWhite,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    val contentBottomPadding = if (useRail) PaddingValues(0.dp) else innerPadding

                    when (uiState.activeTab) {
                        AppTab.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                bookmarks = bookmarks,
                                highlights = highlights,
                                recentSearches = recentSearches,
                                onSelectBackground = viewModel::setHomeBackgroundIndex,
                                onOpenSearch = viewModel::openSearchSheet,
                                onOpenBookmarks = { viewModel.setBookmarksSheetOpen(true) },
                                onOpenNotifications = { viewModel.setNotificationSheetOpen(true) },
                                onOpenSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                                onOpenBibleChapter = { bId, ch, vs ->
                                    viewModel.openChapter(bId, ch, vs, switchToBibleTab = true)
                                },
                                onOpenSplitCompare = { bId, ch, vs ->
                                    viewModel.openInTopSplitPane(bId, ch, vs)
                                },
                                onToggleBookmarkDaily = {
                                    uiState.dailyVerse?.let { (v, b) ->
                                        viewModel.toggleBookmark(v, b, uiState.prefs.primaryTranslation)
                                    }
                                },
                                onAddNoteForDaily = {
                                    uiState.dailyVerse?.let { (v, b) ->
                                        viewModel.startNewNote(
                                            com.example.data.NoteCategory.INSIGHT,
                                            v,
                                            b,
                                            uiState.prefs.primaryTranslation
                                        )
                                    }
                                },
                                bottomBarPadding = contentBottomPadding,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        AppTab.BIBLE -> {
                            BibleScreen(
                                uiState = uiState,
                                bookmarks = bookmarks,
                                highlights = highlights,
                                notes = notes,
                                onSelectPrimaryChapter = { bId, ch, vs ->
                                    viewModel.openChapter(bId, ch, vs, switchToBibleTab = false)
                                },
                                onSelectTopChapter = { bId, ch, vs ->
                                    viewModel.openInTopSplitPane(bId, ch, vs)
                                },
                                onNavigatePrimaryDelta = viewModel::navigatePrimaryChapter,
                                onTogglePrimaryTranslation = viewModel::togglePrimaryTranslation,
                                onToggleTopTranslation = viewModel::toggleTopTranslation,
                                onToggleSplitScreen = viewModel::toggleSplitScreen,
                                onSwapSplitPanes = viewModel::swapSplitPanes,
                                onUpdatePrimaryThreeBox = viewModel::updatePrimaryThreeBox,
                                onSubmitPrimaryThreeBox = viewModel::submitPrimaryThreeBoxLookup,
                                onUpdateInlinePlainTextQuery = viewModel::updateInlinePlainTextQuery,
                                onSubmitInlinePlainTextSearch = viewModel::submitInlinePlainTextSearch,
                                onUpdateTopThreeBox = viewModel::updateTopThreeBox,
                                onSubmitTopThreeBox = viewModel::submitTopThreeBoxLookup,
                                onOpenBookmarksSheet = { viewModel.setBookmarksSheetOpen(true) },
                                onSetReaderFontSize = viewModel::setReaderFontSize,
                                onSelectVerse = viewModel::selectVerseForAction,
                                onDismissVerseAction = viewModel::dismissVerseAction,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onSetHighlight = viewModel::setHighlight,
                                onCreateNoteFromVerse = viewModel::startNewNote,
                                bottomBarPadding = contentBottomPadding,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        AppTab.KIDS -> {
                            KidsModeRoot(
                                viewModel = kidsViewModel,
                                bottomBarPadding = contentBottomPadding,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        AppTab.NOTES -> {
                            NotesScreen(
                                uiState = uiState,
                                allNotes = notes,
                                filteredNotes = filteredNotes,
                                onStartBlankNote = viewModel::startBlankNote,
                                onStartNewNote = { cat -> viewModel.startNewNote(cat) },
                                onOpenNoteDetail = viewModel::openNoteDetail,
                                onStartEditingNote = viewModel::startEditingSelectedNote,
                                onCancelEditing = viewModel::cancelNoteEditing,
                                onCloseDetail = viewModel::closeNoteDetail,
                                onUpdateDraftCategory = viewModel::updateDraftCategory,
                                onUpdateDraftTitle = viewModel::updateDraftTitle,
                                onUpdateDraftContent = viewModel::updateDraftContent,
                                onUpdateDraftTags = viewModel::updateDraftTags,
                                onUpdateDraftVerseLink = viewModel::updateDraftVerseLink,
                                onImportVerseIntoDraft = viewModel::importVerseIntoDraft,
                                onSaveDraft = viewModel::saveNoteDraft,
                                onDeleteNote = viewModel::deleteNote,
                                onSetCategoryFilter = viewModel::setNoteCategoryFilter,
                                onSetBookFilter = viewModel::setNoteBookFilter,
                                onSetTagFilter = viewModel::setNoteTagFilter,
                                onSetQueryFilter = viewModel::setNoteQueryFilter,
                                onClearFilters = viewModel::clearNoteFilters,
                                onOpenVerseInBible = { bId, ch, vs ->
                                    viewModel.openChapter(bId, ch, vs, switchToBibleTab = true)
                                },
                                bottomBarPadding = contentBottomPadding,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        AppTab.SETTINGS -> {
                            val activeDoc = uiState.activeLegalDoc
                            if (activeDoc != null) {
                                LegalDocsScreen(
                                    docType = activeDoc,
                                    onSelectDoc = viewModel::openLegalDoc,
                                    onBack = { viewModel.openLegalDoc(null) },
                                    bottomBarPadding = contentBottomPadding,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                SettingsScreen(
                                    uiState = uiState,
                                    bookmarksCount = bookmarks.size,
                                    highlightsCount = highlights.size,
                                    notesCount = notes.size,
                                    recentSearchesCount = recentSearches.size,
                                    onSetPrimaryTranslation = { viewModel.togglePrimaryTranslation(it) },
                                    onSetCompareTranslation = { viewModel.toggleTopTranslation(it) },
                                    onSetReaderFontSize = viewModel::setReaderFontSize,
                                    onSetReaderLineSpacing = viewModel::setReaderLineSpacing,
                                    onSetShowBilingualBookNames = viewModel::setShowBilingualBookNames,
                                    onSetKeepScreenAwakeReading = viewModel::setKeepScreenAwakeReading,
                                    onSetHomeBackgroundBrightness = viewModel::setHomeBackgroundBrightness,
                                    onSetHomeAutoRotateBackground = viewModel::setHomeAutoRotateBackground,
                                    onSelectHomeBackground = viewModel::setHomeBackgroundIndex,
                                    onOpenNotificationsSheet = { viewModel.setNotificationSheetOpen(true) },
                                    onSetKidsLanguage = viewModel::setKidsLanguage,
                                    onSetKidsAudioEnabled = viewModel::setKidsAudioNarrationEnabled,
                                    onSetKidsAgeGroup = viewModel::setKidsAgeGroup,
                                    onSetKidsDailyTimeLimit = viewModel::setKidsDailyTimeLimit,
                                    onResetKidsUsageToday = viewModel::resetKidsUsageToday,
                                    onClearRecentSearches = viewModel::clearRecentSearches,
                                    onOpenLegalDoc = viewModel::openLegalDoc,
                                    bottomBarPadding = contentBottomPadding,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-Bible Search Overlay
    if (uiState.isSearchSheetOpen) {
        FullBibleSearchDialog(
            uiState = uiState,
            bookmarks = bookmarks,
            highlights = highlights,
            recentSearches = recentSearches,
            onQueryChange = viewModel::updateFullSearchQuery,
            onSubmitSearch = viewModel::submitFullSearch,
            onSelectTranslationFilter = viewModel::setSearchTranslationFilter,
            onDeleteRecent = viewModel::deleteRecentSearch,
            onClearRecent = viewModel::clearRecentSearches,
            onOpenVerseInPrimary = { bId, ch, vs ->
                viewModel.openChapter(bId, ch, vs, switchToBibleTab = true)
            },
            onOpenVerseInTopSplit = { bId, ch, vs ->
                viewModel.openInTopSplitPane(bId, ch, vs)
            },
            onToggleBookmark = viewModel::toggleBookmark,
            onSetHighlight = viewModel::setHighlight,
            onDismiss = viewModel::closeSearchSheet
        )
    }

    // Bookmarks & Highlights Sheet
    if (uiState.isBookmarksSheetOpen) {
        BookmarksAndHighlightsSheet(
            bookmarks = bookmarks,
            highlights = highlights,
            onOpenVerse = { bId, ch, vs ->
                viewModel.openChapter(bId, ch, vs, switchToBibleTab = true)
            },
            onCompareTop = { bId, ch, vs ->
                viewModel.openInTopSplitPane(bId, ch, vs)
            },
            onRemoveBookmark = viewModel::removeBookmark,
            onDismiss = { viewModel.setBookmarksSheetOpen(false) }
        )
    }

    // Daily Verse Notification Settings Sheet
    if (uiState.isNotificationSheetOpen) {
        DailyNotificationSheet(
            enabled = uiState.prefs.dailyNotificationEnabled,
            hour = uiState.prefs.dailyNotificationHour,
            minute = uiState.prefs.dailyNotificationMinute,
            onUpdateSchedule = viewModel::updateDailyNotification,
            onSendTestNow = viewModel::sendTestNotificationNow,
            onDismiss = { viewModel.setNotificationSheetOpen(false) }
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.BIBLE -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    AppTab.KIDS -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
    AppTab.NOTES -> if (selected) Icons.Filled.EditNote else Icons.Outlined.EditNote
    AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
