package com.example.ui.kids

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.KidsCategory
import com.example.data.KidsLanguage
import com.example.data.KidsProgressEntity
import com.example.data.KidsStory
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

@Composable
fun KidsModeRoot(
    viewModel: KidsViewModel,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.narrator.isSpeaking.collectAsStateWithLifecycle()

    // Gentle screen-time usage tracker every 15 seconds while in Kids Mode
    LaunchedEffect(uiState.prefs.kidsDailyTimeLimitMinutes) {
        while (true) {
            delay(15_000L)
            viewModel.recordUsageTick(15)
        }
    }

    val limitReached = viewModel.isScreenTimeLimitReached(uiState.prefs)

    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PureWhite)
                .padding(bottomBarPadding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF0284C7))
        }
    } else if (limitReached) {
        KidsTimeUpOverlay(
            remainingMinutesLabel = "${uiState.prefs.kidsDailyTimeLimitMinutes} min",
            language = uiState.language,
            onOpenParentSettings = { viewModel.openParentSettings(true) },
            bottomBarPadding = bottomBarPadding,
            modifier = modifier
        )
    } else {
        when (uiState.activeScreen) {
            KidsActiveScreen.READER -> {
                val story = uiState.activeStory
                if (story != null) {
                    KidsStoryReaderScreen(
                        story = story,
                        sceneIndex = uiState.activeSceneIndex,
                        language = uiState.language,
                        audioEnabled = uiState.prefs.kidsAudioNarrationEnabled,
                        isSpeaking = isSpeaking,
                        ageGroup = uiState.prefs.kidsAgeGroup,
                        savedReflection = progressMap[story.id]?.reflectionAnswer.orEmpty(),
                        onSaveReflection = { text -> viewModel.saveStoryReflection(story.id, text) },
                        onBack = viewModel::closeSubScreen,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onSelectScene = viewModel::goToScene,
                        onSpeakOrStop = {
                            if (isSpeaking) viewModel.narrator.stop() else viewModel.speakCurrentScene()
                        },
                        onStartQuiz = { viewModel.startQuiz(story.id) },
                        bottomBarPadding = bottomBarPadding,
                        modifier = modifier
                    )
                }
            }

            KidsActiveScreen.QUIZ -> {
                val story = uiState.activeStory
                if (story != null) {
                    KidsQuizScreen(
                        story = story,
                        questionIndex = uiState.quizQuestionIndex,
                        selectedOption = uiState.quizSelectedOption,
                        correctCount = uiState.quizCorrectCount,
                        finished = uiState.quizFinished,
                        language = uiState.language,
                        savedReflection = progressMap[story.id]?.reflectionAnswer.orEmpty(),
                        onSaveReflection = { text -> viewModel.saveStoryReflection(story.id, text) },
                        onSelectOption = viewModel::selectQuizAnswer,
                        onNextQuestion = viewModel::advanceQuiz,
                        onReplayQuiz = { viewModel.startQuiz(story.id) },
                        onBackHome = viewModel::closeSubScreen,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        bottomBarPadding = bottomBarPadding,
                        modifier = modifier
                    )
                }
            }

            KidsActiveScreen.HOME -> {
                KidsHomepageContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    progressMap = progressMap,
                    bottomBarPadding = bottomBarPadding,
                    modifier = modifier
                )
            }
        }
    }

    if (uiState.isParentSettingsOpen) {
        KidsParentSettingsDialog(
            prefs = uiState.prefs,
            onSetTimeLimit = viewModel::updateDailyTimeLimit,
            onSetAudioEnabled = viewModel::updateKidsAudioEnabled,
            onSetAgeGroup = viewModel::updateKidsAgeGroup,
            onResetTimerToday = viewModel::resetTodayScreenTimer,
            onResetAllProgress = viewModel::resetAllKidsProgress,
            onDismiss = { viewModel.openParentSettings(false) }
        )
    }
}

@Composable
private fun KidsHomepageContent(
    viewModel: KidsViewModel,
    uiState: KidsUiState,
    progressMap: Map<Int, KidsProgressEntity>,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val lang = uiState.language
    val totalStars = progressMap.values.sumOf { it.storyStars + it.quizStars }
    val completedStories = progressMap.values.count { it.storyCompleted }
    val completedQuizzes = progressMap.values.count { it.quizCompleted }
    val storyOfTheDay = viewModel.storyOfTheDay(uiState.stories)
    val continuePair = viewModel.continueReadingStory(uiState.stories, progressMap)
    val achievements = viewModel.computeAchievements(progressMap)
    val remainingMin = viewModel.remainingMinutesToday(uiState.prefs)

    val visibleStories = if (uiState.selectedCategory == null) {
        uiState.stories
    } else {
        uiState.stories.filter { it.category == uiState.selectedCategory }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = statusBarTop + 12.dp,
                bottom = bottomBarPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Welcome Banner ("Hello, Little Explorer!")
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, CrispBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val bannerMotion = rememberInfiniteTransition(label = "kids_banner_motion")
                        val bannerScale by bannerMotion.animateFloat(
                            initialValue = 1.0f,
                            targetValue = 1.07f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "kids_banner_scale"
                        )
                        Image(
                            painter = painterResource(id = R.drawable.img_kids_welcome_banner),
                            contentDescription = "Little Bible Explorers banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    scaleX = bannerScale
                                    scaleY = bannerScale
                                }
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xD9FFFFFF),
                                            Color(0x9EFFFFFF),
                                            Color(0xE6FFFFFF)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFFEF3C7),
                                    border = BorderStroke(1.dp, Color(0xFFF59E0B))
                                ) {
                                    Text(
                                        text = if (lang == KidsLanguage.EN) "Little Bible Explorers" else "Wachunguzi Wadogo wa Biblia",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PureWhite.copy(alpha = 0.94f),
                                        border = BorderStroke(1.dp, CrispBorder)
                                    ) {
                                        Text(
                                            text = "⭐ $totalStars",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD97706),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }

                                    // Language Toggle (English / Kiswahili)
                                    Surface(
                                        onClick = { viewModel.toggleLanguage() },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF0284C7),
                                        modifier = Modifier.testTag("kids_home_lang_btn")
                                    ) {
                                        Text(
                                            text = if (lang == KidsLanguage.EN) "EN • Swahili" else "SW • English",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }

                                    // Parent Controls Gate Button
                                    Surface(
                                        onClick = { viewModel.openParentSettings(true) },
                                        shape = RoundedCornerShape(50),
                                        color = PureWhite.copy(alpha = 0.94f),
                                        border = BorderStroke(1.dp, CrispBorder),
                                        modifier = Modifier.testTag("kids_parent_settings_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Parent Controls",
                                            tint = InkSecondary,
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (lang == KidsLanguage.EN) {
                                    "Hello, Little Explorer!"
                                } else {
                                    "Habari, Mchunguzi Mdogo!"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = if (lang == KidsLanguage.EN) {
                                    "Discover amazing Bible stories and learn something new every day!"
                                } else {
                                    "Gundua hadithi za ajabu za Biblia na ujifunze jambo jipya kila siku!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )

                            if (remainingMin != null) {
                                Text(
                                    text = if (lang == KidsLanguage.EN) {
                                        "Screen time left today: $remainingMin min"
                                    } else {
                                        "Muda uliobaki leo: dakika $remainingMin"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0369A1),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Kids Navigation Sub-Pills: Explore Stories | Bible Quizzes | My Achievements
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KidsHubPill(
                        selected = uiState.hubSection == KidsHubSection.EXPLORE,
                        label = if (lang == KidsLanguage.EN) "Stories (40)" else "Hadithi (40)",
                        icon = Icons.Filled.AutoStories,
                        activeBg = Color(0xFFE0F2FE),
                        activeFg = Color(0xFF0284C7),
                        onClick = { viewModel.setHubSection(KidsHubSection.EXPLORE) },
                        modifier = Modifier.weight(1f)
                    )
                    KidsHubPill(
                        selected = uiState.hubSection == KidsHubSection.QUIZZES,
                        label = if (lang == KidsLanguage.EN) "Quizzes" else "Majaribio",
                        icon = Icons.Filled.Quiz,
                        activeBg = Color(0xFFDCFCE7),
                        activeFg = Color(0xFF059669),
                        onClick = { viewModel.setHubSection(KidsHubSection.QUIZZES) },
                        modifier = Modifier.weight(1f)
                    )
                    KidsHubPill(
                        selected = uiState.hubSection == KidsHubSection.ACHIEVEMENTS,
                        label = if (lang == KidsLanguage.EN) "Badges" else "Tuzo",
                        icon = Icons.Filled.EmojiEvents,
                        activeBg = Color(0xFFFEF3C7),
                        activeFg = Color(0xFFD97706),
                        onClick = { viewModel.setHubSection(KidsHubSection.ACHIEVEMENTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when (uiState.hubSection) {
                KidsHubSection.QUIZZES -> {
                    item {
                        KidsQuizzesHubSection(
                            stories = uiState.stories,
                            progressMap = progressMap,
                            language = lang,
                            onStartQuiz = viewModel::startQuiz
                        )
                    }
                }

                KidsHubSection.ACHIEVEMENTS -> {
                    item {
                        KidsAchievementsSection(
                            achievements = achievements,
                            totalStars = totalStars,
                            completedStories = completedStories,
                            completedQuizzes = completedQuizzes,
                            language = lang
                        )
                    }
                }

                KidsHubSection.EXPLORE -> {
                    // 2. Story of the Day
                    if (storyOfTheDay != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = PureWhite,
                                border = BorderStroke(1.5.dp, Color(0xFFFDE68A)),
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                                        Text(
                                            text = if (lang == KidsLanguage.EN) "STORY OF THE DAY" else "HADITHI YA LEO",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD97706)
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, CrispBorder),
                                            modifier = Modifier
                                                .size(104.dp)
                                        ) {
                                            KidsSceneIllustration(
                                                drawableRes = resolveCoverDrawable(storyOfTheDay),
                                                spec = storyOfTheDay.coverIllustration,
                                                animate = true,
                                                sceneSeed = storyOfTheDay.id,
                                                contentDescription = storyOfTheDay.title(lang),
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = storyOfTheDay.title(lang),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "${storyOfTheDay.reference} • ${storyOfTheDay.scenes.size} ${if (lang == KidsLanguage.EN) "scenes" else "picha"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                            Button(
                                                onClick = { viewModel.openStory(storyOfTheDay.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF0284C7),
                                                    contentColor = Color.White
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("kids_story_of_day_btn")
                                            ) {
                                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (lang == KidsLanguage.EN) "Read Story" else "Soma Hadithi")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Continue Reading
                    if (continuePair != null) {
                        val (contStory, contProg) = continuePair
                        val sceneNum = (contProg.lastSceneIndex + 1).coerceIn(1, contStory.scenes.size)
                        val frac = sceneNum.toFloat() / contStory.scenes.size.toFloat()
                        item {
                            Surface(
                                onClick = { viewModel.openStory(contStory.id) },
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFFF0F9FF),
                                border = BorderStroke(1.5.dp, Color(0xFF7DD3FC)),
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
                                            text = if (lang == KidsLanguage.EN) "Continue Reading" else "Endelea Kusoma",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0369A1)
                                        )
                                        Text(
                                            text = if (lang == KidsLanguage.EN) {
                                                "Scene $sceneNum of ${contStory.scenes.size}"
                                            } else {
                                                "Sehemu $sceneNum / ${contStory.scenes.size}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF0284C7),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${contStory.title(lang)} (${contStory.reference})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        color = Color(0xFF0284C7),
                                        trackColor = PureWhite,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }

                    // 4. Explore Bible Stories — 4 Illustrated Categories
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (lang == KidsLanguage.EN) "Explore Bible Stories" else "Chunguza Hadithi za Biblia",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                if (uiState.selectedCategory != null) {
                                    OutlinedButton(
                                        onClick = { viewModel.setSelectedCategory(null) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text(if (lang == KidsLanguage.EN) "All 40" else "Zote 40", fontSize = 12.sp)
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(KidsCategory.entries) { category ->
                                    val selected = uiState.selectedCategory == category
                                    Surface(
                                        onClick = {
                                            viewModel.setSelectedCategory(if (selected) null else category)
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = PureWhite,
                                        border = BorderStroke(
                                            if (selected) 2.5.dp else 1.dp,
                                            if (selected) Color(0xFF0284C7) else CrispBorder
                                        ),
                                        modifier = Modifier
                                            .width(172.dp)
                                            .testTag("kids_cat_${category.key.lowercase()}")
                                    ) {
                                        Column {
                                            Image(
                                                painter = painterResource(id = category.coverRes),
                                                contentDescription = category.title(lang),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(92.dp)
                                            )
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = "${category.badgeEmoji} ${category.title(lang)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = InkPrimary,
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

                    // Story Cards (Paired in clean 2-column rows for comfortable reading!)
                    val paired = visibleStories.chunked(2)
                    items(paired) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { story ->
                                KidsStoryCard(
                                    story = story,
                                    progress = progressMap[story.id],
                                    language = lang,
                                    onClick = { viewModel.openStory(story.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsHubPill(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeBg: Color,
    activeFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) activeBg else PureWhite,
        border = BorderStroke(1.5.dp, if (selected) activeFg else CrispBorder),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) activeFg else InkSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) activeFg else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KidsStoryCard(
    story: KidsStory,
    progress: KidsProgressEntity?,
    language: KidsLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, if (progress?.storyCompleted == true) Color(0xFF86EFAC) else CrispBorder),
        shadowElevation = 1.dp,
        modifier = modifier.testTag("kids_story_card_${story.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                KidsSceneIllustration(
                    drawableRes = resolveCoverDrawable(story),
                    spec = story.coverIllustration,
                    animate = false,
                    sceneSeed = story.id,
                    contentDescription = story.title(language),
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.90f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "#${story.id}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (progress?.storyCompleted == true) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Completed",
                        tint = Color(0xFF16A34A),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = story.title(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = story.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF0284C7),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${story.scenes.size} ${if (language == KidsLanguage.EN) "scenes" else "picha"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                    val totalCardStars = (progress?.storyStars ?: 0) + (progress?.quizStars ?: 0)
                    if (totalCardStars > 0) {
                        Text(
                            text = "⭐$totalCardStars",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD97706)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsTimeUpOverlay(
    remainingMinutesLabel: String,
    language: KidsLanguage,
    onOpenParentSettings: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp)
            .padding(bottom = bottomBarPadding.calculateBottomPadding()),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFF0F9FF),
            border = BorderStroke(1.5.dp, Color(0xFF7DD3FC)),
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(48.dp))
                Text(
                    text = if (language == KidsLanguage.EN) "Great Exploring Today!" else "Uchunguzi Mzuri Leo!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = if (language == KidsLanguage.EN) {
                        "Your daily Kids Mode limit ($remainingMinutesLabel) is complete. Ask a parent if you want to adjust screen time."
                    } else {
                        "Muda wako wa kila siku ($remainingMinutesLabel) umekamilika. Mwombe mzazi abadilishe muda."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                OutlinedButton(onClick = onOpenParentSettings) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (language == KidsLanguage.EN) "Parent Controls" else "Mipangilio ya Wazazi")
                }
            }
        }
    }
}
