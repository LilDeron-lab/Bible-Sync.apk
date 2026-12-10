package com.example.data

import kotlinx.coroutines.flow.Flow

class BibleRepository(
    private val assetDb: BibleAssetDatabase,
    private val studyDb: UserStudyDatabase,
    val prefsRepo: UserPreferencesRepository
) {
    val allNotes: Flow<List<NoteEntity>> = studyDb.noteDao().getAllNotes()
    val allBookmarks: Flow<List<BookmarkEntity>> = studyDb.bookmarkDao().getAllBookmarks()
    val allHighlights: Flow<List<HighlightEntity>> = studyDb.highlightDao().getAllHighlights()
    val recentSearches: Flow<List<RecentSearchEntity>> = studyDb.recentSearchDao().getRecentSearches()

    suspend fun getAllBooks(): List<BibleBook> = assetDb.getAllBooks()

    suspend fun getChapterVerses(bookId: Int, chapter: Int): List<BibleVerse> =
        assetDb.getChapterVerses(bookId, chapter)

    suspend fun getVerse(bookId: Int, chapter: Int, verse: Int): BibleVerse? =
        assetDb.getVerse(bookId, chapter, verse)

    suspend fun searchVerses(
        query: String,
        translationFilter: BibleTranslation?,
        booksById: Map<Int, BibleBook>
    ): List<VerseSearchResult> = assetDb.searchVerses(query, translationFilter, booksById)

    suspend fun getDailyVerse(dayOfYear: Int): Pair<BibleVerse, BibleBook>? =
        assetDb.getDailyVerse(dayOfYear)

    suspend fun toggleBookmark(
        verse: BibleVerse,
        book: BibleBook,
        translation: BibleTranslation,
        currentlyBookmarked: Boolean
    ) {
        if (currentlyBookmarked) {
            studyDb.bookmarkDao().deleteBookmarkByVerseId(verse.id)
        } else {
            studyDb.bookmarkDao().insertBookmark(
                BookmarkEntity(
                    verseId = verse.id,
                    bookId = book.id,
                    bookNameEn = book.nameEn,
                    bookNameSw = book.nameSw,
                    chapter = verse.chapter,
                    verse = verse.verse,
                    translationCode = translation.code,
                    previewText = verse.textFor(translation)
                )
            )
        }
    }

    suspend fun removeBookmark(verseId: Long) {
        studyDb.bookmarkDao().deleteBookmarkByVerseId(verseId)
    }

    suspend fun setHighlight(
        verse: BibleVerse,
        book: BibleBook,
        color: HighlightColor?,
        translation: BibleTranslation
    ) {
        if (color == null) {
            studyDb.highlightDao().deleteHighlightByVerseId(verse.id)
        } else {
            studyDb.highlightDao().insertHighlight(
                HighlightEntity(
                    verseId = verse.id,
                    bookId = book.id,
                    bookNameEn = book.nameEn,
                    bookNameSw = book.nameSw,
                    chapter = verse.chapter,
                    verse = verse.verse,
                    colorName = color.name,
                    previewText = verse.textFor(translation)
                )
            )
        }
    }

    suspend fun saveNote(note: NoteEntity): Long {
        return if (note.id == 0L) {
            studyDb.noteDao().insertNote(note)
        } else {
            studyDb.noteDao().updateNote(note.copy(updatedAt = System.currentTimeMillis()))
            note.id
        }
    }

    suspend fun deleteNote(noteId: Long) {
        studyDb.noteDao().deleteNoteById(noteId)
    }

    suspend fun addRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.length >= 2) {
            studyDb.recentSearchDao().insertSearch(RecentSearchEntity(query = cleaned))
        }
    }

    suspend fun deleteRecentSearch(query: String) {
        studyDb.recentSearchDao().deleteSearch(query)
    }

    suspend fun clearRecentSearches() {
        studyDb.recentSearchDao().clearAll()
    }
}
