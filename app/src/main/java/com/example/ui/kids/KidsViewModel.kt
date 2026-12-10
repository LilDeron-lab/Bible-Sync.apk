package com.example.ui.kids

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BibleUserPrefs
import com.example.data.KidsAchievementId
import com.example.data.KidsAchievementStatus
import com.example.data.KidsAssetRepository
import com.example.data.KidsCategory
import com.example.data.KidsLanguage
import com.example.data.KidsProgressEntity
import com.example.data.KidsStory
import com.example.data.UserPreferencesRepository
import com.example.data.UserStudyDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class KidsHubSection {
    EXPLORE,
    QUIZZES,
    ACHIEVEMENTS
}

enum class KidsActiveScreen {
    HOME,
    READER,
    QUIZ
}

data class KidsUiState(
    val isLoading: Boolean = true,
    val stories: List<KidsStory> = emptyList(),
    val storiesById: Map<Int, KidsStory> = emptyMap(),
    val prefs: BibleUserPrefs = BibleUserPrefs(),
    val hubSection: KidsHubSection = KidsHubSection.EXPLORE,
    val selectedCategory: KidsCategory? = null,
    val activeScreen: KidsActiveScreen = KidsActiveScreen.HOME,
    val activeStoryId: Int? = null,
    val activeSceneIndex: Int = 0,
    val quizQuestionIndex: Int = 0,
    val quizSelectedOption: Int? = null,
    val quizCorrectCount: Int = 0,
    val quizFinished: Boolean = false,
    val isParentSettingsOpen: Boolean = false
) {
    val language: KidsLanguage get() = prefs.kidsLanguage
    val activeStory: KidsStory? get() = activeStoryId?.let { storiesById[it] }
}

class KidsViewModel(application: Application) : AndroidViewModel(application) {
    private val assetRepo = KidsAssetRepository(application)
    private val progressDao = UserStudyDatabase.getInstance(application).kidsProgressDao()
    private val prefsRepo = UserPreferencesRepository(application)
    val narrator = KidsAudioNarrator(application)

    private val _uiState = MutableStateFlow(KidsUiState())
    val uiState: StateFlow<KidsUiState> = _uiState.asStateFlow()

    val progressMap: StateFlow<Map<Int, KidsProgressEntity>> = combine(
        progressDao.getAllProgress(),
        _uiState
    ) { list, _ ->
        list.associateBy { it.storyId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
        viewModelScope.launch {
            val loaded = assetRepo.getAllStories()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    stories = loaded,
                    storiesById = loaded.associateBy { story -> story.id }
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        narrator.shutdown()
    }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun isScreenTimeLimitReached(prefs: BibleUserPrefs): Boolean {
        if (prefs.kidsDailyTimeLimitMinutes <= 0) return false
        if (prefs.kidsUsageDateKey != todayKey()) return false
        return prefs.kidsSecondsUsedToday >= prefs.kidsDailyTimeLimitMinutes * 60
    }

    fun remainingMinutesToday(prefs: BibleUserPrefs): Int? {
        if (prefs.kidsDailyTimeLimitMinutes <= 0) return null
        val usedSec = if (prefs.kidsUsageDateKey == todayKey()) prefs.kidsSecondsUsedToday else 0
        val remSec = (prefs.kidsDailyTimeLimitMinutes * 60 - usedSec).coerceAtLeast(0)
        return (remSec + 59) / 60
    }

    fun recordUsageTick(seconds: Int) {
        viewModelScope.launch {
            prefsRepo.recordKidsSeconds(todayKey(), seconds)
        }
    }

    fun toggleLanguage(target: KidsLanguage? = null) {
        val next = target ?: _uiState.value.language.toggled()
        narrator.stop()
        viewModelScope.launch {
            prefsRepo.setKidsLanguage(next)
        }
    }

    fun setHubSection(section: KidsHubSection) {
        _uiState.update { it.copy(hubSection = section) }
    }

    fun setSelectedCategory(category: KidsCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun storyOfTheDay(stories: List<KidsStory>): KidsStory? {
        if (stories.isEmpty()) return null
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return stories[(day - 1).mod(stories.size)]
    }

    fun continueReadingStory(
        stories: List<KidsStory>,
        progress: Map<Int, KidsProgressEntity>
    ): Pair<KidsStory, KidsProgressEntity>? {
        val unfinished = progress.values
            .filter { !it.storyCompleted && it.lastSceneIndex >= 0 }
            .maxByOrNull { it.updatedAt } ?: return null
        val story = stories.firstOrNull { it.id == unfinished.storyId } ?: return null
        return story to unfinished
    }

    fun openStory(storyId: Int, startFromBeginning: Boolean = false) {
        val story = _uiState.value.storiesById[storyId] ?: return
        narrator.stop()
        viewModelScope.launch {
            val existing = progressDao.getProgressForStory(storyId)
            val resumeIdx = if (startFromBeginning || existing == null || existing.storyCompleted) {
                0
            } else {
                existing.lastSceneIndex.coerceIn(0, story.scenes.lastIndex)
            }
            val updated = (existing ?: KidsProgressEntity(storyId = storyId, totalScenes = story.scenes.size)).copy(
                lastSceneIndex = resumeIdx,
                totalScenes = story.scenes.size,
                updatedAt = System.currentTimeMillis()
            )
            progressDao.upsertProgress(updated)
            _uiState.update {
                it.copy(
                    activeScreen = KidsActiveScreen.READER,
                    activeStoryId = storyId,
                    activeSceneIndex = resumeIdx
                )
            }
        }
    }

    fun goToScene(index: Int) {
        val story = _uiState.value.activeStory ?: return
        val clamped = index.coerceIn(0, story.scenes.lastIndex)
        narrator.stop()
        val isLast = clamped == story.scenes.lastIndex
        _uiState.update { it.copy(activeSceneIndex = clamped) }
        viewModelScope.launch {
            val existing = progressDao.getProgressForStory(story.id)
                ?: KidsProgressEntity(storyId = story.id, totalScenes = story.scenes.size)
            val completedNow = existing.storyCompleted || isLast
            progressDao.upsertProgress(
                existing.copy(
                    lastSceneIndex = clamped,
                    totalScenes = story.scenes.size,
                    storyCompleted = completedNow,
                    storyStars = if (completedNow) maxOf(existing.storyStars, 1) else existing.storyStars,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun saveStoryReflection(storyId: Int, reflection: String) {
        val story = _uiState.value.storiesById[storyId] ?: return
        val cleaned = reflection.trim()
        viewModelScope.launch {
            val existing = progressDao.getProgressForStory(storyId)
                ?: KidsProgressEntity(storyId = storyId, totalScenes = story.scenes.size)
            progressDao.upsertProgress(
                existing.copy(
                    reflectionAnswer = cleaned,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun closeSubScreen() {
        narrator.stop()
        _uiState.update {
            it.copy(
                activeScreen = KidsActiveScreen.HOME,
                quizSelectedOption = null,
                quizFinished = false
            )
        }
    }

    fun startQuiz(storyId: Int) {
        narrator.stop()
        _uiState.update {
            it.copy(
                activeScreen = KidsActiveScreen.QUIZ,
                activeStoryId = storyId,
                quizQuestionIndex = 0,
                quizSelectedOption = null,
                quizCorrectCount = 0,
                quizFinished = false
            )
        }
    }

    fun selectQuizAnswer(optionIndex: Int) {
        val state = _uiState.value
        val story = state.activeStory ?: return
        if (state.quizSelectedOption != null || state.quizFinished) return
        val question = story.quiz.getOrNull(state.quizQuestionIndex) ?: return
        val isCorrect = optionIndex == question.correctIndex
        _uiState.update {
            it.copy(
                quizSelectedOption = optionIndex,
                quizCorrectCount = if (isCorrect) it.quizCorrectCount + 1 else it.quizCorrectCount
            )
        }
    }

    fun advanceQuiz() {
        val state = _uiState.value
        val story = state.activeStory ?: return
        if (state.quizSelectedOption == null) return
        val nextIdx = state.quizQuestionIndex + 1
        if (nextIdx < story.quiz.size) {
            _uiState.update {
                it.copy(
                    quizQuestionIndex = nextIdx,
                    quizSelectedOption = null
                )
            }
        } else {
            val score = state.quizCorrectCount
            val starsEarned = when {
                score >= 5 -> 3
                score >= 3 -> 2
                else -> 1 // Always encouraging!
            }
            _uiState.update { it.copy(quizFinished = true) }
            viewModelScope.launch {
                val existing = progressDao.getProgressForStory(story.id)
                    ?: KidsProgressEntity(storyId = story.id, totalScenes = story.scenes.size)
                progressDao.upsertProgress(
                    existing.copy(
                        quizCompleted = true,
                        bestQuizScore = maxOf(existing.bestQuizScore, score),
                        quizStars = maxOf(existing.quizStars, starsEarned),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun speakCurrentScene() {
        val state = _uiState.value
        val story = state.activeStory ?: return
        val scene = story.scenes.getOrNull(state.activeSceneIndex) ?: return
        val lang = state.language
        val speechText = buildString {
            append(scene.heading(lang))
            append(". ")
            append(scene.text(lang))
            if (state.activeSceneIndex == story.scenes.lastIndex) {
                append(" ")
                append(if (lang == KidsLanguage.EN) "Moral lesson: " else "Somo la maadili: ")
                append(story.moral(lang))
            }
        }
        narrator.speak(speechText, lang)
    }

    fun openParentSettings(open: Boolean) {
        _uiState.update { it.copy(isParentSettingsOpen = open) }
    }

    fun updateDailyTimeLimit(minutes: Int) {
        viewModelScope.launch { prefsRepo.setKidsDailyTimeLimit(minutes) }
    }

    fun updateKidsAudioEnabled(enabled: Boolean) {
        if (!enabled) narrator.stop()
        viewModelScope.launch { prefsRepo.setKidsAudioNarrationEnabled(enabled) }
    }

    fun updateKidsAgeGroup(ageGroup: String) {
        viewModelScope.launch { prefsRepo.setKidsAgeGroup(ageGroup) }
    }

    fun resetTodayScreenTimer() {
        viewModelScope.launch { prefsRepo.resetKidsUsageToday(todayKey()) }
    }

    fun resetAllKidsProgress() {
        viewModelScope.launch { progressDao.resetAllProgress() }
    }

    fun computeAchievements(progress: Map<Int, KidsProgressEntity>): List<KidsAchievementStatus> {
        val storiesDone = progress.values.count { it.storyCompleted }
        val quizzesDone = progress.values.count { it.quizCompleted }
        return listOf(
            KidsAchievementStatus(
                badge = KidsAchievementId.STORY_STAR,
                unlocked = storiesDone >= 1,
                progressLabel = "${minOf(storiesDone, 1)}/1"
            ),
            KidsAchievementStatus(
                badge = KidsAchievementId.QUIZ_STAR,
                unlocked = quizzesDone >= 1,
                progressLabel = "${minOf(quizzesDone, 1)}/1"
            ),
            KidsAchievementStatus(
                badge = KidsAchievementId.BIBLE_READER,
                unlocked = storiesDone >= 10,
                progressLabel = "${minOf(storiesDone, 10)}/10"
            ),
            KidsAchievementStatus(
                badge = KidsAchievementId.BIBLE_EXPLORER,
                unlocked = storiesDone >= 20,
                progressLabel = "${minOf(storiesDone, 20)}/20"
            ),
            KidsAchievementStatus(
                badge = KidsAchievementId.BIBLE_CHAMPION,
                unlocked = storiesDone >= 40 && quizzesDone >= 40,
                progressLabel = "${minOf(storiesDone, 40)}/40"
            )
        )
    }
}
