package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class BibleAssetDatabase(private val context: Context) {
    companion object {
        private const val ASSET_NAME = "bible.db"
        private const val OLD_DB_NAME_V1 = "bible_offline_v1.db"
        private const val OLD_DB_NAME_V2 = "bible_offline_v2.db"
        private const val DB_NAME = "bible_offline_v3.db"

        private val DAILY_VERSE_REFS = listOf(
            Triple(43, 3, 16),  // John 3:16
            Triple(19, 23, 1),  // Psalm 23:1
            Triple(20, 3, 5),   // Proverbs 3:5
            Triple(50, 4, 13),  // Philippians 4:13
            Triple(45, 8, 28),  // Romans 8:28
            Triple(23, 41, 10), // Isaiah 41:10
            Triple(24, 29, 11), // Jeremiah 29:11
            Triple(6, 1, 9),    // Joshua 1:9
            Triple(40, 11, 28), // Matthew 11:28
            Triple(19, 46, 1),  // Psalm 46:1
            Triple(19, 119, 105), // Psalm 119:105
            Triple(45, 12, 2),  // Romans 12:2
            Triple(48, 5, 22),  // Galatians 5:22
            Triple(50, 4, 6),   // Philippians 4:6
            Triple(58, 11, 1),  // Hebrews 11:1
            Triple(43, 14, 6),  // John 14:6
            Triple(40, 6, 33),  // Matthew 6:33
            Triple(47, 5, 7),   // 2 Corinthians 5:7
            Triple(19, 27, 1),  // Psalm 27:1
            Triple(23, 40, 31), // Isaiah 40:31
            Triple(66, 21, 4),  // Revelation 21:4
            Triple(1, 1, 1),    // Genesis 1:1
            Triple(59, 1, 5),   // James 1:5
            Triple(62, 4, 18),  // 1 John 4:18
            Triple(19, 121, 1), // Psalm 121:1
            Triple(45, 5, 8),   // Romans 5:8
            Triple(49, 2, 8),   // Ephesians 2:8
            Triple(55, 1, 7),   // 2 Timothy 1:7
            Triple(60, 5, 7),   // 1 Peter 5:7
            Triple(40, 5, 14),  // Matthew 5:14
            Triple(43, 1, 1)    // John 1:1
        )
    }

    @Volatile
    private var database: SQLiteDatabase? = null

    private fun ensureDatabase(): SQLiteDatabase {
        database?.let {
            if (it.isOpen) return it
        }
        synchronized(this) {
            database?.let {
                if (it.isOpen) return it
            }
            listOf(OLD_DB_NAME_V1, OLD_DB_NAME_V2).forEach { oldName ->
                val oldDbFile: File = context.getDatabasePath(oldName)
                if (oldDbFile.exists()) {
                    oldDbFile.delete()
                }
            }
            val dbFile: File = context.getDatabasePath(DB_NAME)
            if (!dbFile.exists() || dbFile.length() < 1_000_000L) {
                dbFile.parentFile?.mkdirs()
                context.assets.open(ASSET_NAME).use { input ->
                    FileOutputStream(dbFile).use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                    }
                }
            }
            val opened = SQLiteDatabase.openDatabase(
                dbFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            database = opened
            return opened
        }
    }

    suspend fun getAllBooks(): List<BibleBook> = withContext(Dispatchers.IO) {
        val db = ensureDatabase()
        val list = mutableListOf<BibleBook>()
        db.rawQuery(
            "SELECT id, testament, name_en, name_sw, abbr, chapter_count FROM books ORDER BY id ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    BibleBook(
                        id = cursor.getInt(0),
                        testament = cursor.getString(1),
                        nameEn = cursor.getString(2),
                        nameSw = cursor.getString(3),
                        abbr = cursor.getString(4),
                        chapterCount = cursor.getInt(5)
                    )
                )
            }
        }
        list
    }

    suspend fun getChapterVerses(bookId: Int, chapter: Int): List<BibleVerse> =
        withContext(Dispatchers.IO) {
            val db = ensureDatabase()
            val list = mutableListOf<BibleVerse>()
            db.rawQuery(
                "SELECT id, book_id, chapter, verse, text_kjv, text_sw, text_bsb FROM verses WHERE book_id = ? AND chapter = ? ORDER BY verse ASC",
                arrayOf(bookId.toString(), chapter.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        BibleVerse(
                            id = cursor.getLong(0),
                            bookId = cursor.getInt(1),
                            chapter = cursor.getInt(2),
                            verse = cursor.getInt(3),
                            textKjv = cursor.getString(4),
                            textSw = cursor.getString(5),
                            textBsb = cursor.getString(6)
                        )
                    )
                }
            }
            list
        }

    suspend fun getVerse(bookId: Int, chapter: Int, verse: Int): BibleVerse? =
        withContext(Dispatchers.IO) {
            val db = ensureDatabase()
            db.rawQuery(
                "SELECT id, book_id, chapter, verse, text_kjv, text_sw, text_bsb FROM verses WHERE book_id = ? AND chapter = ? AND verse = ? LIMIT 1",
                arrayOf(bookId.toString(), chapter.toString(), verse.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    BibleVerse(
                        id = cursor.getLong(0),
                        bookId = cursor.getInt(1),
                        chapter = cursor.getInt(2),
                        verse = cursor.getInt(3),
                        textKjv = cursor.getString(4),
                        textSw = cursor.getString(5),
                        textBsb = cursor.getString(6)
                    )
                } else {
                    null
                }
            }
        }

    suspend fun searchVerses(
        query: String,
        translationFilter: BibleTranslation?,
        booksById: Map<Int, BibleBook>,
        limit: Int = 120
    ): List<VerseSearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val db = ensureDatabase()
        val results = mutableListOf<VerseSearchResult>()
        val seenIds = HashSet<Long>()

        // 1. Check if it looks like a book/chapter/verse reference first
        val parsed = BibleReferenceParser.parse(trimmed, booksById.values.toList())
        if (parsed != null) {
            if (parsed.verse != null) {
                getVerse(parsed.book.id, parsed.chapter, parsed.verse)?.let { v ->
                    seenIds.add(v.id)
                    results.add(VerseSearchResult(v, parsed.book))
                }
            } else {
                getChapterVerses(parsed.book.id, parsed.chapter).take(20).forEach { v ->
                    seenIds.add(v.id)
                    results.add(VerseSearchResult(v, parsed.book))
                }
            }
        }

        // 2. Full-Bible phrase / keyword search across KJV, Kiswahili ULB, and BSB
        val escapedLike = trimmed
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
        val likeArg = "%$escapedLike%"

        val sql = when (translationFilter) {
            BibleTranslation.KJV ->
                "SELECT id, book_id, chapter, verse, text_kjv, text_sw, text_bsb FROM verses WHERE text_kjv LIKE ? ESCAPE '\\' ORDER BY id ASC LIMIT ?"
            BibleTranslation.SWULB ->
                "SELECT id, book_id, chapter, verse, text_kjv, text_sw, text_bsb FROM verses WHERE text_sw LIKE ? ESCAPE '\\' ORDER BY id ASC LIMIT ?"
            BibleTranslation.BSB ->
                "SELECT id, book_id, chapter, verse, text_kjv, text_sw, text_bsb FROM verses WHERE text_bsb LIKE ? ESCAPE '\\' ORDER BY id ASC LIMIT ?"
            null ->
                "SELECT id, book_id, chapter, verse, text_kjv, text_sw, text_bsb FROM verses WHERE text_kjv LIKE ? ESCAPE '\\' OR text_sw LIKE ? ESCAPE '\\' OR text_bsb LIKE ? ESCAPE '\\' ORDER BY id ASC LIMIT ?"
        }
        val args = when (translationFilter) {
            null -> arrayOf(likeArg, likeArg, likeArg, limit.toString())
            else -> arrayOf(likeArg, limit.toString())
        }

        db.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                if (seenIds.add(id)) {
                    val bookId = cursor.getInt(1)
                    val book = booksById[bookId] ?: continue
                    results.add(
                        VerseSearchResult(
                            verse = BibleVerse(
                                id = id,
                                bookId = bookId,
                                chapter = cursor.getInt(2),
                                verse = cursor.getInt(3),
                                textKjv = cursor.getString(4),
                                textSw = cursor.getString(5),
                                textBsb = cursor.getString(6)
                            ),
                            book = book
                        )
                    )
                }
            }
        }
        results
    }

    suspend fun getDailyVerse(dayOfYear: Int): Pair<BibleVerse, BibleBook>? =
        withContext(Dispatchers.IO) {
            val books = getAllBooks()
            val booksMap = books.associateBy { it.id }
            val ref = DAILY_VERSE_REFS[Math.floorMod(dayOfYear, DAILY_VERSE_REFS.size)]
            val verse = getVerse(ref.first, ref.second, ref.third)
            val book = booksMap[ref.first]
            if (verse != null && book != null) verse to book else null
        }
}
