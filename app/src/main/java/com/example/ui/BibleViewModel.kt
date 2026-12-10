package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BibleAssetDatabase
import com.example.data.BibleBook
import com.example.data.BibleReferenceParser
import com.example.data.BibleRepository
import com.example.data.BibleTranslation
import com.example.data.BibleUserPrefs
import com.example.data.BibleVerse
import com.example.data.BookmarkEntity
import com.example.data.HighlightColor
import com.example.data.HighlightEntity
import com.example.data.NoteCategory
import com.example.data.NoteEntity
import com.example.data.RecentSearchEntity
import com.example.data.UserPreferencesRepository
import com.example.data.UserStudyDatabase
import com.example.data.VerseSearchResult
import com.example.notifications.DailyVerseScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.data.KidsLanguage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppTab(val label: String) {
    HOME("Home"),
    BIBLE("Bible"),
    KIDS("Kids"),
    NOTES("Notes"),
    SETTINGS("Settings")
}

enum class LegalDocType {
    TERMS,
    POLICY_RULES,
    COPYRIGHTS
}

data class NoteDraft(
    val editingNoteId: Long? = null,
    val category: NoteCategory = NoteCategory.PRAYER,
    val title: String = "${NoteCategory.PRAYER.defaultTitlePrefix}: ${NoteCategory.PRAYER.promptHint}",
    val content: String = "",
    val bookId: Int? = null,
    val chapter: Int? = null,
    val verse: Int? = null,
    val translation: BibleTranslation = BibleTranslation.KJV,
    val tagsCsv: String = "",
    val titleWasUserEdited: Boolean = false,
    val isBlankNote: Boolean = false
)

data class BibleUiState(
    val isLoading: Boolean = true,
    val activeTab: AppTab = AppTab.HOME,
    val books: List<BibleBook> = emptyList(),
    val booksById: Map<Int, BibleBook> = emptyMap(),
    val prefs: BibleUserPrefs = BibleUserPrefs(),
    val dailyVerse: Pair<BibleVerse, BibleBook>? = null,

    // Primary Bible reader (also Bottom Pane in split mode)
    val primaryBookId: Int = 43,
    val primaryChapter: Int = 3,
    val primaryTargetVerse: Int? = null,
    val primaryVerses: List<BibleVerse> = emptyList(),
    val primaryQuickQuery: String = "",
    val primaryBookInput: String = "",
    val primaryChapterInput: String = "",
    val primaryVerseInput: String = "",
    val primaryLookupError: String? = null,
    val inlinePlainTextQuery: String = "",
    val inlineSearchResults: List<VerseSearchResult> = emptyList(),
    val isInlineSearching: Boolean = false,

    // Split-Screen Top Pane
    val isSplitScreen: Boolean = false,
    val topBookId: Int = 1,
    val topChapter: Int = 1,
    val topTargetVerse: Int? = 1,
    val topVerses: List<BibleVerse> = emptyList(),
    val topBookInput: String = "",
    val topChapterInput: String = "",
    val topVerseInput: String = "",
    val topSearchStatus: String? = null,

    // Full-Bible Search
    val isSearchSheetOpen: Boolean = false,
    val fullSearchQuery: String = "",
    val searchTranslationFilter: BibleTranslation? = null,
    val searchResults: List<VerseSearchResult> = emptyList(),
    val isSearching: Boolean = false,

    // Verse Action Sheet
    val actionVerse: Pair<BibleVerse, BibleTranslation>? = null,
    val actionFromTopPane: Boolean = false,

    // Bookmarks & Highlights Sheet
    val isBookmarksSheetOpen: Boolean = false,
    val isNotificationSheetOpen: Boolean = false,

    // Notes State
    val noteCategoryFilter: NoteCategory? = null,
    val noteBookFilterId: Int? = null,
    val noteTagFilter: String? = null,
    val noteQueryFilter: String = "",
    val selectedNoteId: Long? = null,
    val isEditingNote: Boolean = false,
    val noteDraft: NoteDraft? = null,
    val selectedNoteVersePreview: BibleVerse? = null,

    // Legal & Policy Docs overlay
    val activeLegalDoc: LegalDocType? = null,

    // Transient UI Message
    val statusBanner: String? = null
)

class BibleViewModel(application: Application) : AndroidViewModel(application) {
    private val assetDb = BibleAssetDatabase(application)
    private val studyDb = UserStudyDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val repository = BibleRepository(assetDb, studyDb, prefsRepo)

    private val _uiState = MutableStateFlow(BibleUiState())
    val uiState: StateFlow<BibleUiState> = _uiState.asStateFlow()

    val notes: StateFlow<List<NoteEntity>> = repository.allNotes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val highlights: StateFlow<List<HighlightEntity>> = repository.allHighlights.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val recentSearches: StateFlow<List<RecentSearchEntity>> = repository.recentSearches.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val filteredNotes: StateFlow<List<NoteEntity>> = combine(
        notes,
        _uiState
    ) { allNotes, state ->
        val rawQ = state.noteQueryFilter.trim()
        val lowerQ = rawQ.lowercase()

        // Support natural language filter like "Prayers in John" or "Sermon in Romans"
        var inferredCategory: NoteCategory? = null
        var inferredBookId: Int? = null
        if (lowerQ.isNotEmpty()) {
            inferredCategory = when {
                lowerQ.contains("prayer") -> NoteCategory.PRAYER
                lowerQ.contains("insight") -> NoteCategory.INSIGHT
                lowerQ.contains("question") -> NoteCategory.QUESTION
                lowerQ.contains("sermon") -> NoteCategory.SERMON
                else -> null
            }
            val inIdx = lowerQ.indexOf(" in ")
            if (inIdx >= 0) {
                val bookText = lowerQ.substring(inIdx + 4).trim()
                inferredBookId = BibleReferenceParser.matchBook(bookText, state.books)?.id
            }
        }

        allNotes.filter { note ->
            val catMatch = state.noteCategoryFilter == null || note.noteCategory() == state.noteCategoryFilter
            val bookMatch = state.noteBookFilterId == null || note.bookId == state.noteBookFilterId
            val tagMatch = state.noteTagFilter == null ||
                note.tagsList().any { it.equals(state.noteTagFilter, ignoreCase = true) }

            val queryMatch = if (lowerQ.isEmpty()) {
                true
            } else if (inferredCategory != null && inferredBookId != null) {
                note.noteCategory() == inferredCategory && note.bookId == inferredBookId
            } else {
                note.title.lowercase().contains(lowerQ) ||
                    note.content.lowercase().contains(lowerQ) ||
                    note.tagsCsv.lowercase().contains(lowerQ) ||
                    (note.bookNameEn?.lowercase()?.contains(lowerQ) == true) ||
                    (note.bookNameSw?.lowercase()?.contains(lowerQ) == true) ||
                    note.noteCategory().label.lowercase().contains(lowerQ)
            }
            catMatch && bookMatch && tagMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var searchJob: Job? = null

    init {
        DailyVerseScheduler.ensureChannel(application)
        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
        viewModelScope.launch {
            val books = repository.getAllBooks()
            val booksMap = books.associateBy { it.id }
            val prefs = prefsRepo.prefsFlow.first()
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val daily = repository.getDailyVerse(dayOfYear)

            val primaryVerses = repository.getChapterVerses(prefs.lastBookId, prefs.lastChapter)
            val topVerses = repository.getChapterVerses(1, 1) // Genesis 1 default for top comparison pane

            _uiState.update {
                it.copy(
                    isLoading = false,
                    books = books,
                    booksById = booksMap,
                    dailyVerse = daily,
                    primaryBookId = prefs.lastBookId,
                    primaryChapter = prefs.lastChapter,
                    primaryVerses = primaryVerses,
                    topBookId = 1,
                    topChapter = 1,
                    topTargetVerse = 1,
                    topVerses = topVerses
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setHomeBackgroundIndex(index: Int) {
        viewModelScope.launch {
            prefsRepo.setHomeBackgroundIndex(index)
        }
    }

    fun setHomeBackgroundBrightness(brightness: Float) {
        viewModelScope.launch {
            prefsRepo.setHomeBackgroundBrightness(brightness)
        }
    }

    fun setHomeAutoRotateBackground(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setHomeAutoRotateBackground(enabled)
        }
    }

    fun togglePrimaryTranslation(translation: BibleTranslation? = null) {
        val next = translation ?: _uiState.value.prefs.primaryTranslation.toggled()
        viewModelScope.launch {
            prefsRepo.setPrimaryTranslation(next)
        }
    }

    fun toggleTopTranslation(translation: BibleTranslation? = null) {
        val next = translation ?: _uiState.value.prefs.compareTranslation.toggled()
        viewModelScope.launch {
            prefsRepo.setCompareTranslation(next)
        }
    }

    fun setReaderFontSize(size: Float) {
        viewModelScope.launch {
            prefsRepo.setReaderFontSize(size)
        }
    }

    fun setReaderLineSpacing(spacing: Float) {
        viewModelScope.launch {
            prefsRepo.setReaderLineSpacing(spacing)
        }
    }

    fun setShowBilingualBookNames(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowBilingualBookNames(enabled)
        }
    }

    fun setKeepScreenAwakeReading(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setKeepScreenAwakeReading(enabled)
        }
    }

    fun setKidsLanguage(language: KidsLanguage) {
        viewModelScope.launch {
            prefsRepo.setKidsLanguage(language)
        }
    }

    fun setKidsAudioNarrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setKidsAudioNarrationEnabled(enabled)
        }
    }

    fun setKidsDailyTimeLimit(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setKidsDailyTimeLimit(minutes)
        }
    }

    fun setKidsAgeGroup(ageGroup: String) {
        viewModelScope.launch {
            prefsRepo.setKidsAgeGroup(ageGroup)
        }
    }

    fun resetKidsUsageToday() {
        viewModelScope.launch {
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            prefsRepo.resetKidsUsageToday(dateKey)
            showBanner("Kids daily screen timer reset")
        }
    }

    fun openLegalDoc(docType: LegalDocType?) {
        _uiState.update { it.copy(activeLegalDoc = docType) }
    }

    fun openChapter(bookId: Int, chapter: Int, targetVerse: Int? = null, switchToBibleTab: Boolean = true) {
        viewModelScope.launch {
            val book = _uiState.value.booksById[bookId] ?: return@launch
            val safeChapter = chapter.coerceIn(1, book.chapterCount)
            val verses = repository.getChapterVerses(bookId, safeChapter)
            prefsRepo.setLastLocation(bookId, safeChapter)
            _uiState.update {
                it.copy(
                    activeTab = if (switchToBibleTab) AppTab.BIBLE else it.activeTab,
                    primaryBookId = bookId,
                    primaryChapter = safeChapter,
                    primaryTargetVerse = targetVerse,
                    primaryVerses = verses,
                    isSearchSheetOpen = false,
                    isBookmarksSheetOpen = false
                )
            }
        }
    }

    fun navigatePrimaryChapter(delta: Int) {
        val state = _uiState.value
        val books = state.books
        if (books.isEmpty()) return
        val currentBook = state.booksById[state.primaryBookId] ?: return
        val nextChap = state.primaryChapter + delta
        if (nextChap in 1..currentBook.chapterCount) {
            openChapter(currentBook.id, nextChap, null, switchToBibleTab = false)
        } else if (delta > 0 && currentBook.id < 66) {
            openChapter(currentBook.id + 1, 1, null, switchToBibleTab = false)
        } else if (delta < 0 && currentBook.id > 1) {
            val prevBook = state.booksById[currentBook.id - 1] ?: return
            openChapter(prevBook.id, prevBook.chapterCount, null, switchToBibleTab = false)
        }
    }

    fun updatePrimaryThreeBox(bookInput: String? = null, chapterInput: String? = null, verseInput: String? = null) {
        _uiState.update {
            it.copy(
                primaryBookInput = bookInput ?: it.primaryBookInput,
                primaryChapterInput = chapterInput ?: it.primaryChapterInput,
                primaryVerseInput = verseInput ?: it.primaryVerseInput,
                primaryLookupError = null
            )
        }
    }

    fun submitPrimaryThreeBoxLookup() {
        val state = _uiState.value
        val bookQuery = state.primaryBookInput.trim().lowercase()
        if (bookQuery.isEmpty()) {
            _uiState.update { it.copy(primaryLookupError = "Enter a Bible book name (e.g. John or Yohana)") }
            return
        }
        val book = BibleReferenceParser.matchBook(bookQuery, state.books)
        if (book == null) {
            _uiState.update { it.copy(primaryLookupError = "Book \"${state.primaryBookInput.trim()}\" not found") }
            return
        }
        val chapter = state.primaryChapterInput.trim().toIntOrNull()?.coerceIn(1, book.chapterCount) ?: 1
        val verse = state.primaryVerseInput.trim().toIntOrNull()
        val refQuery = "${book.nameEn} $chapter" + (verse?.let { ":$it" } ?: "")
        viewModelScope.launch { repository.addRecentSearch(refQuery) }
        openChapter(book.id, chapter, verse, switchToBibleTab = false)
        _uiState.update { it.copy(primaryLookupError = null, inlinePlainTextQuery = "", inlineSearchResults = emptyList()) }
    }

    fun updateInlinePlainTextQuery(query: String) {
        _uiState.update { it.copy(inlinePlainTextQuery = query) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(inlineSearchResults = emptyList(), isInlineSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(200)
            _uiState.update { it.copy(isInlineSearching = true) }
            val results = repository.searchVerses(trimmed, null, _uiState.value.booksById)
            _uiState.update { it.copy(inlineSearchResults = results, isInlineSearching = false) }
        }
    }

    fun submitInlinePlainTextSearch() {
        val trimmed = _uiState.value.inlinePlainTextQuery.trim()
        if (trimmed.length < 2) return
        searchJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isInlineSearching = true) }
            repository.addRecentSearch(trimmed)
            val results = repository.searchVerses(trimmed, null, _uiState.value.booksById)
            _uiState.update { it.copy(inlineSearchResults = results, isInlineSearching = false) }
        }
    }

    // --- Split Screen Comparison ---

    fun toggleSplitScreen(enabled: Boolean? = null) {
        _uiState.update {
            val next = enabled ?: !it.isSplitScreen
            it.copy(isSplitScreen = next)
        }
    }

    fun openInTopSplitPane(bookId: Int, chapter: Int, targetVerse: Int? = null) {
        viewModelScope.launch {
            val book = _uiState.value.booksById[bookId] ?: return@launch
            val safeChapter = chapter.coerceIn(1, book.chapterCount)
            val verses = repository.getChapterVerses(bookId, safeChapter)
            _uiState.update {
                it.copy(
                    activeTab = AppTab.BIBLE,
                    isSplitScreen = true,
                    topBookId = bookId,
                    topChapter = safeChapter,
                    topTargetVerse = targetVerse,
                    topVerses = verses,
                    topSearchStatus = null,
                    isSearchSheetOpen = false,
                    isBookmarksSheetOpen = false,
                    actionVerse = null
                )
            }
        }
    }

    fun updateTopThreeBox(bookInput: String? = null, chapterInput: String? = null, verseInput: String? = null) {
        _uiState.update {
            it.copy(
                topBookInput = bookInput ?: it.topBookInput,
                topChapterInput = chapterInput ?: it.topChapterInput,
                topVerseInput = verseInput ?: it.topVerseInput,
                topSearchStatus = null
            )
        }
    }

    fun submitTopThreeBoxLookup() {
        val state = _uiState.value
        val bookQuery = state.topBookInput.trim().lowercase()
        if (bookQuery.isEmpty()) {
            _uiState.update { it.copy(topSearchStatus = "Enter book name (e.g. Romans or Warumi)") }
            return
        }
        val book = BibleReferenceParser.matchBook(bookQuery, state.books)
        if (book == null) {
            _uiState.update { it.copy(topSearchStatus = "Book \"${state.topBookInput.trim()}\" not found") }
            return
        }
        val chapter = state.topChapterInput.trim().toIntOrNull()?.coerceIn(1, book.chapterCount) ?: 1
        val verse = state.topVerseInput.trim().toIntOrNull()
        val refQuery = "${book.nameEn} $chapter" + (verse?.let { ":$it" } ?: "")
        viewModelScope.launch { repository.addRecentSearch(refQuery) }
        openInTopSplitPane(book.id, chapter, verse)
    }

    fun swapSplitPanes() {
        val s = _uiState.value
        val oldPrimaryBook = s.primaryBookId
        val oldPrimaryChap = s.primaryChapter
        val oldPrimaryVerse = s.primaryTargetVerse
        val oldPrimaryVerses = s.primaryVerses

        _uiState.update {
            it.copy(
                primaryBookId = s.topBookId,
                primaryChapter = s.topChapter,
                primaryTargetVerse = s.topTargetVerse,
                primaryVerses = s.topVerses,
                topBookId = oldPrimaryBook,
                topChapter = oldPrimaryChap,
                topTargetVerse = oldPrimaryVerse,
                topVerses = oldPrimaryVerses
            )
        }
        viewModelScope.launch {
            prefsRepo.setLastLocation(s.topBookId, s.topChapter)
        }
    }

    // --- Full-Bible Search ---

    fun openSearchSheet(initialQuery: String = "") {
        _uiState.update {
            it.copy(
                isSearchSheetOpen = true,
                fullSearchQuery = initialQuery
            )
        }
        if (initialQuery.isNotBlank()) {
            performFullSearch(initialQuery, saveToHistory = true)
        }
    }

    fun closeSearchSheet() {
        _uiState.update { it.copy(isSearchSheetOpen = false) }
    }

    fun setSearchTranslationFilter(filter: BibleTranslation?) {
        _uiState.update { it.copy(searchTranslationFilter = filter) }
        val q = _uiState.value.fullSearchQuery
        if (q.trim().length >= 2) {
            performFullSearch(q, saveToHistory = false)
        }
    }

    fun updateFullSearchQuery(query: String) {
        _uiState.update { it.copy(fullSearchQuery = query) }
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(220)
            performFullSearch(trimmed, saveToHistory = false)
        }
    }

    fun submitFullSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        searchJob?.cancel()
        performFullSearch(trimmed, saveToHistory = true)
    }

    private fun performFullSearch(query: String, saveToHistory: Boolean) {
        val state = _uiState.value
        _uiState.update { it.copy(isSearching = true) }
        viewModelScope.launch {
            if (saveToHistory) {
                repository.addRecentSearch(query)
            }
            val results = repository.searchVerses(
                query = query,
                translationFilter = state.searchTranslationFilter,
                booksById = state.booksById
            )
            _uiState.update {
                it.copy(
                    searchResults = results,
                    isSearching = false
                )
            }
        }
    }

    fun deleteRecentSearch(query: String) {
        viewModelScope.launch { repository.deleteRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    // --- Bookmarks & Highlights & Verse Actions ---

    fun selectVerseForAction(verse: BibleVerse, translation: BibleTranslation, fromTopPane: Boolean) {
        _uiState.update { it.copy(actionVerse = verse to translation, actionFromTopPane = fromTopPane) }
    }

    fun dismissVerseAction() {
        _uiState.update { it.copy(actionVerse = null) }
    }

    fun toggleBookmark(verse: BibleVerse, book: BibleBook, translation: BibleTranslation) {
        val isBookmarked = bookmarks.value.any { it.verseId == verse.id }
        viewModelScope.launch {
            repository.toggleBookmark(verse, book, translation, isBookmarked)
            showBanner(if (isBookmarked) "Bookmark removed" else "Bookmarked ${book.nameEn} ${verse.chapter}:${verse.verse}")
        }
    }

    fun removeBookmark(verseId: Long) {
        viewModelScope.launch {
            repository.removeBookmark(verseId)
        }
    }

    fun setHighlight(verse: BibleVerse, book: BibleBook, color: HighlightColor?, translation: BibleTranslation) {
        viewModelScope.launch {
            repository.setHighlight(verse, book, color, translation)
            showBanner(if (color == null) "Highlight cleared" else "Highlighted ${book.nameEn} ${verse.chapter}:${verse.verse}")
        }
    }

    fun setBookmarksSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isBookmarksSheetOpen = open) }
    }

    fun setNotificationSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isNotificationSheetOpen = open) }
    }

    // --- Daily Verse Notification ---

    fun updateDailyNotification(enabled: Boolean, hour: Int, minute: Int) {
        val app = getApplication<Application>()
        viewModelScope.launch {
            prefsRepo.setDailyNotification(enabled, hour, minute)
            if (enabled) {
                DailyVerseScheduler.scheduleDaily(app, hour, minute)
                showBanner("Daily verse set for %02d:%02d".format(hour, minute))
            } else {
                DailyVerseScheduler.cancelDaily(app)
                showBanner("Daily verse notification turned off")
            }
        }
    }

    fun sendTestNotificationNow() {
        val app = getApplication<Application>()
        viewModelScope.launch {
            val sent = DailyVerseScheduler.showDailyVerseNotification(app)
            showBanner(if (sent) "Daily verse notification sent!" else "Please allow notification permission")
        }
    }

    // --- Notes Creation, Filtering, Detail & Edit ---

    fun startBlankNote() {
        _uiState.update {
            it.copy(
                activeTab = AppTab.NOTES,
                selectedNoteId = null,
                isEditingNote = true,
                actionVerse = null,
                noteDraft = NoteDraft(
                    editingNoteId = null,
                    category = NoteCategory.INSIGHT,
                    title = "",
                    content = "",
                    bookId = null,
                    chapter = null,
                    verse = null,
                    translation = it.prefs.primaryTranslation,
                    tagsCsv = "",
                    titleWasUserEdited = false,
                    isBlankNote = true
                )
            )
        }
    }

    fun startNewNote(
        category: NoteCategory,
        verse: BibleVerse? = null,
        book: BibleBook? = null,
        translation: BibleTranslation = _uiState.value.prefs.primaryTranslation
    ) {
        val refSuffix = if (book != null && verse != null) {
            " — ${book.nameEn} ${verse.chapter}:${verse.verse}"
        } else {
            ""
        }
        val initialTitle = "${category.defaultTitlePrefix}$refSuffix"
        _uiState.update {
            it.copy(
                activeTab = AppTab.NOTES,
                selectedNoteId = null,
                isEditingNote = true,
                actionVerse = null,
                noteDraft = NoteDraft(
                    editingNoteId = null,
                    category = category,
                    title = initialTitle,
                    content = "",
                    bookId = book?.id ?: verse?.bookId,
                    chapter = verse?.chapter,
                    verse = verse?.verse,
                    translation = translation,
                    tagsCsv = "",
                    titleWasUserEdited = false,
                    isBlankNote = false
                )
            )
        }
    }

    suspend fun importVerseIntoDraft(
        bookName: String,
        chapterInput: String,
        verseInput: String,
        translation: BibleTranslation?
    ): String? {
        val state = _uiState.value
        val cleanedBook = bookName.trim().lowercase()
        if (cleanedBook.isEmpty()) return "Please enter a Bible book name"
        val book = BibleReferenceParser.matchBook(cleanedBook, state.books)
            ?: return "Could not find book \"$bookName\""
        val chapter = chapterInput.trim().toIntOrNull()
            ?: return "Please enter a valid chapter number"
        if (chapter !in 1..book.chapterCount) {
            return "${book.nameEn} has chapters 1 to ${book.chapterCount}"
        }
        val verseNum = verseInput.trim().toIntOrNull()
            ?: return "Please enter a valid verse number"
        val verseObj = repository.getVerse(book.id, chapter, verseNum)
            ?: return "Verse $chapter:$verseNum not found in ${book.nameEn}"

        val snippet = when (translation) {
            BibleTranslation.KJV ->
                "\"${verseObj.textKjv}\" — ${book.nameEn} $chapter:$verseNum (KJV)"
            BibleTranslation.SWULB ->
                "\"${verseObj.textSw}\" — ${book.nameSw} $chapter:$verseNum (Kiswahili ULB)"
            BibleTranslation.BSB ->
                "\"${verseObj.textBsb}\" — ${book.nameEn} $chapter:$verseNum (BSB)"
            null ->
                "\"${verseObj.textKjv}\" — ${book.nameEn} $chapter:$verseNum (KJV)\n\"${verseObj.textSw}\" — ${book.nameSw} $chapter:$verseNum (Kiswahili ULB)"
        }

        _uiState.update { current ->
            val draft = current.noteDraft ?: return@update current
            val existing = draft.content
            val appended = when {
                existing.isBlank() -> "$snippet\n"
                existing.endsWith("\n") -> "$existing\n$snippet\n"
                else -> "$existing\n\n$snippet\n"
            }
            current.copy(
                noteDraft = draft.copy(
                    content = appended,
                    bookId = draft.bookId ?: book.id,
                    chapter = draft.chapter ?: chapter,
                    verse = draft.verse ?: verseNum
                )
            )
        }
        return null
    }

    fun openNoteDetail(note: NoteEntity) {
        _uiState.update {
            it.copy(
                activeTab = AppTab.NOTES,
                selectedNoteId = note.id,
                isEditingNote = false,
                noteDraft = null,
                selectedNoteVersePreview = null
            )
        }
        val bId = note.bookId
        val ch = note.chapter
        val vs = note.verse
        if (bId != null && ch != null && vs != null) {
            viewModelScope.launch {
                val preview = repository.getVerse(bId, ch, vs)
                _uiState.update { it.copy(selectedNoteVersePreview = preview) }
            }
        }
    }

    fun startEditingSelectedNote(note: NoteEntity) {
        val translation = runCatching {
            BibleTranslation.valueOf(note.translationCode)
        }.getOrDefault(BibleTranslation.KJV)
        _uiState.update {
            it.copy(
                isEditingNote = true,
                noteDraft = NoteDraft(
                    editingNoteId = note.id,
                    category = note.noteCategory(),
                    title = note.title,
                    content = note.content,
                    bookId = note.bookId,
                    chapter = note.chapter,
                    verse = note.verse,
                    translation = translation,
                    tagsCsv = note.tagsCsv,
                    titleWasUserEdited = true
                )
            )
        }
    }

    fun cancelNoteEditing() {
        val currentDraft = _uiState.value.noteDraft
        _uiState.update {
            it.copy(
                isEditingNote = false,
                noteDraft = null,
                selectedNoteId = currentDraft?.editingNoteId ?: it.selectedNoteId
            )
        }
    }

    fun closeNoteDetail() {
        _uiState.update {
            it.copy(
                selectedNoteId = null,
                isEditingNote = false,
                noteDraft = null,
                selectedNoteVersePreview = null
            )
        }
    }

    fun updateDraftCategory(category: NoteCategory) {
        _uiState.update { state ->
            val draft = state.noteDraft ?: return@update state
            val book = draft.bookId?.let { state.booksById[it] }
            val refSuffix = if (book != null && draft.chapter != null && draft.verse != null) {
                " — ${book.nameEn} ${draft.chapter}:${draft.verse}"
            } else {
                ""
            }
            val updatedTitle = if (!draft.titleWasUserEdited ||
                NoteCategory.entries.any { draft.title.startsWith(it.defaultTitlePrefix) }
            ) {
                val oldPrefix = draft.category.defaultTitlePrefix
                if (draft.title.startsWith(oldPrefix)) {
                    category.defaultTitlePrefix + draft.title.removePrefix(oldPrefix)
                } else {
                    "${category.defaultTitlePrefix}$refSuffix"
                }
            } else {
                draft.title
            }
            state.copy(
                noteDraft = draft.copy(
                    category = category,
                    title = updatedTitle
                )
            )
        }
    }

    fun updateDraftTitle(title: String) {
        _uiState.update { state ->
            val draft = state.noteDraft ?: return@update state
            state.copy(noteDraft = draft.copy(title = title, titleWasUserEdited = true))
        }
    }

    fun updateDraftContent(content: String) {
        _uiState.update { state ->
            val draft = state.noteDraft ?: return@update state
            state.copy(noteDraft = draft.copy(content = content))
        }
    }

    fun updateDraftTags(tagsCsv: String) {
        _uiState.update { state ->
            val draft = state.noteDraft ?: return@update state
            state.copy(noteDraft = draft.copy(tagsCsv = tagsCsv))
        }
    }

    fun updateDraftVerseLink(bookId: Int?, chapter: Int?, verse: Int?) {
        _uiState.update { state ->
            val draft = state.noteDraft ?: return@update state
            state.copy(
                noteDraft = draft.copy(
                    bookId = bookId,
                    chapter = chapter,
                    verse = verse
                )
            )
        }
    }

    fun saveNoteDraft() {
        val state = _uiState.value
        val draft = state.noteDraft ?: return
        val book = draft.bookId?.let { state.booksById[it] }
        val finalTitle = draft.title.trim().ifEmpty { draft.category.defaultTitlePrefix }
        val entity = NoteEntity(
            id = draft.editingNoteId ?: 0L,
            title = finalTitle,
            content = draft.content.trim(),
            category = draft.category.name,
            bookId = book?.id ?: draft.bookId,
            bookNameEn = book?.nameEn,
            bookNameSw = book?.nameSw,
            chapter = draft.chapter,
            verse = draft.verse,
            translationCode = draft.translation.code,
            tagsCsv = draft.tagsCsv
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .joinToString(", ")
        )
        viewModelScope.launch {
            val savedId = repository.saveNote(entity)
            _uiState.update {
                it.copy(
                    isEditingNote = false,
                    noteDraft = null,
                    selectedNoteId = savedId
                )
            }
            if (entity.bookId != null && entity.chapter != null && entity.verse != null) {
                val preview = repository.getVerse(entity.bookId, entity.chapter, entity.verse)
                _uiState.update { it.copy(selectedNoteVersePreview = preview) }
            }
            showBanner("Note saved")
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            _uiState.update {
                it.copy(
                    selectedNoteId = null,
                    isEditingNote = false,
                    noteDraft = null,
                    selectedNoteVersePreview = null
                )
            }
            showBanner("Note deleted")
        }
    }

    fun setNoteCategoryFilter(category: NoteCategory?) {
        _uiState.update { it.copy(noteCategoryFilter = category) }
    }

    fun setNoteBookFilter(bookId: Int?) {
        _uiState.update { it.copy(noteBookFilterId = bookId) }
    }

    fun setNoteTagFilter(tag: String?) {
        _uiState.update { it.copy(noteTagFilter = tag) }
    }

    fun setNoteQueryFilter(query: String) {
        _uiState.update { it.copy(noteQueryFilter = query) }
    }

    fun clearNoteFilters() {
        _uiState.update {
            it.copy(
                noteCategoryFilter = null,
                noteBookFilterId = null,
                noteTagFilter = null,
                noteQueryFilter = ""
            )
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }
}
