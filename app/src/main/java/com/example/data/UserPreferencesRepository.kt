package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bible_prefs")

data class BibleUserPrefs(
    val primaryTranslation: BibleTranslation = BibleTranslation.KJV,
    val compareTranslation: BibleTranslation = BibleTranslation.SWULB,
    val homeBackgroundIndex: Int = 0,
    val homeBackgroundBrightness: Float = 1.22f,
    val homeAutoRotateBackground: Boolean = true,
    val dailyNotificationEnabled: Boolean = false,
    val dailyNotificationHour: Int = 7,
    val dailyNotificationMinute: Int = 30,
    val lastBookId: Int = 43, // John
    val lastChapter: Int = 3,
    val readerFontSize: Float = 18f,
    val readerLineSpacing: Float = 1.48f,
    val showBilingualBookNames: Boolean = true,
    val keepScreenAwakeReading: Boolean = false,
    // Kids Mode settings
    val kidsLanguage: KidsLanguage = KidsLanguage.EN,
    val kidsAudioNarrationEnabled: Boolean = true,
    val kidsDailyTimeLimitMinutes: Int = 0, // 0 = Unlimited
    val kidsSecondsUsedToday: Int = 0,
    val kidsUsageDateKey: String = "",
    val kidsAgeGroup: String = "3-12" // "3-6", "7-12", "3-12"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val PRIMARY_TRANSLATION = stringPreferencesKey("primary_translation")
        val COMPARE_TRANSLATION = stringPreferencesKey("compare_translation")
        val HOME_BG_INDEX = intPreferencesKey("home_bg_index")
        val HOME_BG_BRIGHTNESS = floatPreferencesKey("home_bg_brightness")
        val HOME_AUTO_ROTATE_BG = booleanPreferencesKey("home_auto_rotate_bg")
        val DAILY_NOTIF_ENABLED = booleanPreferencesKey("daily_notif_enabled")
        val DAILY_NOTIF_HOUR = intPreferencesKey("daily_notif_hour")
        val DAILY_NOTIF_MINUTE = intPreferencesKey("daily_notif_minute")
        val LAST_BOOK_ID = intPreferencesKey("last_book_id")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val READER_FONT_SIZE = floatPreferencesKey("reader_font_size")
        val READER_LINE_SPACING = floatPreferencesKey("reader_line_spacing")
        val SHOW_BILINGUAL_BOOK_NAMES = booleanPreferencesKey("show_bilingual_book_names")
        val KEEP_SCREEN_AWAKE_READING = booleanPreferencesKey("keep_screen_awake_reading")

        val KIDS_LANGUAGE = stringPreferencesKey("kids_language")
        val KIDS_AUDIO_ENABLED = booleanPreferencesKey("kids_audio_enabled")
        val KIDS_DAILY_LIMIT_MIN = intPreferencesKey("kids_daily_limit_min")
        val KIDS_SECONDS_USED_TODAY = intPreferencesKey("kids_seconds_used_today")
        val KIDS_USAGE_DATE_KEY = stringPreferencesKey("kids_usage_date_key")
        val KIDS_AGE_GROUP = stringPreferencesKey("kids_age_group")
    }

    val prefsFlow: Flow<BibleUserPrefs> = context.dataStore.data.map { prefs ->
        BibleUserPrefs(
            primaryTranslation = runCatching {
                BibleTranslation.valueOf(prefs[Keys.PRIMARY_TRANSLATION] ?: "KJV")
            }.getOrDefault(BibleTranslation.KJV),
            compareTranslation = runCatching {
                BibleTranslation.valueOf(prefs[Keys.COMPARE_TRANSLATION] ?: "SWULB")
            }.getOrDefault(BibleTranslation.SWULB),
            homeBackgroundIndex = (prefs[Keys.HOME_BG_INDEX] ?: 0).coerceIn(0, 5),
            homeBackgroundBrightness = (prefs[Keys.HOME_BG_BRIGHTNESS] ?: 1.22f).coerceIn(0.9f, 1.5f),
            homeAutoRotateBackground = prefs[Keys.HOME_AUTO_ROTATE_BG] ?: true,
            dailyNotificationEnabled = prefs[Keys.DAILY_NOTIF_ENABLED] ?: false,
            dailyNotificationHour = prefs[Keys.DAILY_NOTIF_HOUR] ?: 7,
            dailyNotificationMinute = prefs[Keys.DAILY_NOTIF_MINUTE] ?: 30,
            lastBookId = prefs[Keys.LAST_BOOK_ID] ?: 43,
            lastChapter = prefs[Keys.LAST_CHAPTER] ?: 3,
            readerFontSize = (prefs[Keys.READER_FONT_SIZE] ?: 18f).coerceIn(14f, 26f),
            readerLineSpacing = (prefs[Keys.READER_LINE_SPACING] ?: 1.48f).coerceIn(1.25f, 1.85f),
            showBilingualBookNames = prefs[Keys.SHOW_BILINGUAL_BOOK_NAMES] ?: true,
            keepScreenAwakeReading = prefs[Keys.KEEP_SCREEN_AWAKE_READING] ?: false,
            kidsLanguage = runCatching {
                KidsLanguage.valueOf(prefs[Keys.KIDS_LANGUAGE] ?: "EN")
            }.getOrDefault(KidsLanguage.EN),
            kidsAudioNarrationEnabled = prefs[Keys.KIDS_AUDIO_ENABLED] ?: true,
            kidsDailyTimeLimitMinutes = prefs[Keys.KIDS_DAILY_LIMIT_MIN] ?: 0,
            kidsSecondsUsedToday = prefs[Keys.KIDS_SECONDS_USED_TODAY] ?: 0,
            kidsUsageDateKey = prefs[Keys.KIDS_USAGE_DATE_KEY] ?: "",
            kidsAgeGroup = prefs[Keys.KIDS_AGE_GROUP] ?: "3-12"
        )
    }

    suspend fun setPrimaryTranslation(translation: BibleTranslation) {
        context.dataStore.edit { it[Keys.PRIMARY_TRANSLATION] = translation.name }
    }

    suspend fun setCompareTranslation(translation: BibleTranslation) {
        context.dataStore.edit { it[Keys.COMPARE_TRANSLATION] = translation.name }
    }

    suspend fun setHomeBackgroundIndex(index: Int) {
        context.dataStore.edit { it[Keys.HOME_BG_INDEX] = index.coerceIn(0, 5) }
    }

    suspend fun setHomeBackgroundBrightness(brightness: Float) {
        context.dataStore.edit { it[Keys.HOME_BG_BRIGHTNESS] = brightness.coerceIn(0.9f, 1.5f) }
    }

    suspend fun setHomeAutoRotateBackground(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HOME_AUTO_ROTATE_BG] = enabled }
    }

    suspend fun setDailyNotification(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.DAILY_NOTIF_ENABLED] = enabled
            it[Keys.DAILY_NOTIF_HOUR] = hour
            it[Keys.DAILY_NOTIF_MINUTE] = minute
        }
    }

    suspend fun setLastLocation(bookId: Int, chapter: Int) {
        context.dataStore.edit {
            it[Keys.LAST_BOOK_ID] = bookId
            it[Keys.LAST_CHAPTER] = chapter
        }
    }

    suspend fun setReaderFontSize(size: Float) {
        context.dataStore.edit { it[Keys.READER_FONT_SIZE] = size.coerceIn(14f, 26f) }
    }

    suspend fun setReaderLineSpacing(spacing: Float) {
        context.dataStore.edit { it[Keys.READER_LINE_SPACING] = spacing.coerceIn(1.25f, 1.85f) }
    }

    suspend fun setShowBilingualBookNames(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BILINGUAL_BOOK_NAMES] = enabled }
    }

    suspend fun setKeepScreenAwakeReading(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_AWAKE_READING] = enabled }
    }

    suspend fun setKidsLanguage(language: KidsLanguage) {
        context.dataStore.edit { it[Keys.KIDS_LANGUAGE] = language.name }
    }

    suspend fun setKidsAudioNarrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KIDS_AUDIO_ENABLED] = enabled }
    }

    suspend fun setKidsDailyTimeLimit(minutes: Int) {
        context.dataStore.edit { it[Keys.KIDS_DAILY_LIMIT_MIN] = minutes.coerceAtLeast(0) }
    }

    suspend fun setKidsAgeGroup(ageGroup: String) {
        context.dataStore.edit { it[Keys.KIDS_AGE_GROUP] = ageGroup }
    }

    suspend fun recordKidsSeconds(dateKey: String, deltaSeconds: Int) {
        context.dataStore.edit { prefs ->
            val currentKey = prefs[Keys.KIDS_USAGE_DATE_KEY] ?: ""
            val currentSec = if (currentKey == dateKey) (prefs[Keys.KIDS_SECONDS_USED_TODAY] ?: 0) else 0
            prefs[Keys.KIDS_USAGE_DATE_KEY] = dateKey
            prefs[Keys.KIDS_SECONDS_USED_TODAY] = currentSec + deltaSeconds
        }
    }

    suspend fun resetKidsUsageToday(dateKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KIDS_USAGE_DATE_KEY] = dateKey
            prefs[Keys.KIDS_SECONDS_USED_TODAY] = 0
        }
    }
}
