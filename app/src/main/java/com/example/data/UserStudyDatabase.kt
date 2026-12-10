package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

enum class NoteCategory(
    val emoji: String,
    val label: String,
    val promptHint: String,
    val defaultTitlePrefix: String
) {
    PRAYER(
        emoji = "\uD83D\uDE4F",
        label = "Prayer",
        promptHint = "What am I praying about from this verse?",
        defaultTitlePrefix = "Prayer"
    ),
    INSIGHT(
        emoji = "\uD83D\uDCA1",
        label = "Insight",
        promptHint = "What did I learn?",
        defaultTitlePrefix = "Insight"
    ),
    QUESTION(
        emoji = "❓",
        label = "Question",
        promptHint = "What don't I understand?",
        defaultTitlePrefix = "Question"
    ),
    SERMON(
        emoji = "\uD83D\uDCE2",
        label = "Sermon",
        promptHint = "What pastor said on Sunday",
        defaultTitlePrefix = "Sermon"
    )
}

enum class HighlightColor(val label: String) {
    GOLD("Gold"),
    GREEN("Green"),
    BLUE("Blue"),
    ROSE("Rose"),
    LAVENDER("Lavender")
}

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // NoteCategory.name
    val bookId: Int? = null,
    val bookNameEn: String? = null,
    val bookNameSw: String? = null,
    val chapter: Int? = null,
    val verse: Int? = null,
    val translationCode: String = BibleTranslation.KJV.code,
    val tagsCsv: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun noteCategory(): NoteCategory =
        runCatching { NoteCategory.valueOf(category) }.getOrDefault(NoteCategory.INSIGHT)

    fun tagsList(): List<String> =
        tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun verseRefLabel(): String? {
        val b = bookNameEn ?: return null
        val c = chapter ?: return b
        return if (verse != null) "$b $c:$verse" else "$b $c"
    }
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val verseId: Long,
    val bookId: Int,
    val bookNameEn: String,
    val bookNameSw: String,
    val chapter: Int,
    val verse: Int,
    val translationCode: String,
    val previewText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey val verseId: Long,
    val bookId: Int,
    val bookNameEn: String,
    val bookNameSw: String,
    val chapter: Int,
    val verse: Int,
    val colorName: String,
    val previewText: String,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun highlightColor(): HighlightColor =
        runCatching { HighlightColor.valueOf(colorName) }.getOrDefault(HighlightColor.GOLD)
}

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "kids_progress")
data class KidsProgressEntity(
    @PrimaryKey val storyId: Int,
    val lastSceneIndex: Int = 0,
    val totalScenes: Int = 5,
    val storyCompleted: Boolean = false,
    val storyStars: Int = 0,
    val quizCompleted: Boolean = false,
    val bestQuizScore: Int = 0,
    val quizStars: Int = 0,
    val reflectionAnswer: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeNoteById(id: Long): Flow<NoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE verseId = :verseId")
    suspend fun deleteBookmarkByVerseId(verseId: Long)
}

@Dao
interface HighlightDao {
    @Query("SELECT * FROM highlights ORDER BY updatedAt DESC")
    fun getAllHighlights(): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE verseId = :verseId")
    suspend fun deleteHighlightByVerseId(verseId: Long)
}

@Dao
interface RecentSearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY timestamp DESC LIMIT 15")
    fun getRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(entry: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteSearch(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearAll()
}

@Dao
interface KidsProgressDao {
    @Query("SELECT * FROM kids_progress ORDER BY updatedAt DESC")
    fun getAllProgress(): Flow<List<KidsProgressEntity>>

    @Query("SELECT * FROM kids_progress WHERE storyId = :storyId LIMIT 1")
    suspend fun getProgressForStory(storyId: Int): KidsProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: KidsProgressEntity)

    @Query("DELETE FROM kids_progress")
    suspend fun resetAllProgress()
}

@Database(
    entities = [
        NoteEntity::class,
        BookmarkEntity::class,
        HighlightEntity::class,
        RecentSearchEntity::class,
        KidsProgressEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class UserStudyDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun highlightDao(): HighlightDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun kidsProgressDao(): KidsProgressDao

    companion object {
        @Volatile
        private var INSTANCE: UserStudyDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `kids_progress` (
                        `storyId` INTEGER NOT NULL,
                        `lastSceneIndex` INTEGER NOT NULL,
                        `totalScenes` INTEGER NOT NULL,
                        `storyCompleted` INTEGER NOT NULL,
                        `storyStars` INTEGER NOT NULL,
                        `quizCompleted` INTEGER NOT NULL,
                        `bestQuizScore` INTEGER NOT NULL,
                        `quizStars` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`storyId`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `kids_progress` ADD COLUMN `reflectionAnswer` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getInstance(context: Context): UserStudyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UserStudyDatabase::class.java,
                    "user_study_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
