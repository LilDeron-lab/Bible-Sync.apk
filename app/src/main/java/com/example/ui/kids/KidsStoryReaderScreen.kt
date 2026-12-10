package com.example.ui.kids

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KidsLanguage
import com.example.data.KidsStory
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite

@Composable
fun KidsStoryReaderScreen(
    story: KidsStory,
    sceneIndex: Int,
    language: KidsLanguage,
    audioEnabled: Boolean,
    isSpeaking: Boolean,
    ageGroup: String,
    savedReflection: String,
    onSaveReflection: (String) -> Unit,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectScene: (Int) -> Unit,
    onSpeakOrStop: () -> Unit,
    onStartQuiz: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val safeIndex = sceneIndex.coerceIn(0, story.scenes.lastIndex)
    val scene = story.scenes[safeIndex]
    val sceneDrawables = remember(story.id) { resolveStorySceneDrawables(story) }
    var pulseBoost by remember(story.id, safeIndex) { mutableStateOf(false) }
    val isFirst = safeIndex == 0
    val isLast = safeIndex == story.scenes.lastIndex
    val progress = (safeIndex + 1).toFloat() / story.scenes.size.toFloat()
    val textSizeSp = if (ageGroup == "3-6") 19.sp else 17.sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(
                top = statusBarTop,
                bottom = bottomBarPadding.calculateBottomPadding()
            )
    ) {
        // Clean Kids Reader Header
        Surface(color = PureWhite, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("kids_reader_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (language == KidsLanguage.EN) "Back" else "Rudi",
                                tint = InkPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.title(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = story.reference,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0284C7),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (audioEnabled) {
                            Surface(
                                onClick = onSpeakOrStop,
                                shape = RoundedCornerShape(50),
                                color = if (isSpeaking) Color(0xFFFEE2E2) else Color(0xFFE0F2FE),
                                modifier = Modifier.testTag("kids_audio_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Audio Narration",
                                        tint = if (isSpeaking) Color(0xFFDC2626) else Color(0xFF0284C7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isSpeaking) {
                                            if (language == KidsLanguage.EN) "Stop" else "Zima"
                                        } else {
                                            if (language == KidsLanguage.EN) "Listen" else "Sikiliza"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSpeaking) Color(0xFFDC2626) else Color(0xFF0284C7)
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onToggleLanguage,
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier.testTag("kids_reader_lang_btn")
                        ) {
                            Text(
                                text = language.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Reading progress bar + scene counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = Color(0xFF10B981),
                        trackColor = Color(0xFFE2E8F0),
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = if (language == KidsLanguage.EN) {
                            "Scene ${safeIndex + 1} of ${story.scenes.size}"
                        } else {
                            "Sehemu ${safeIndex + 1} / ${story.scenes.size}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857)
                    )
                }
            }
        }

        HorizontalDivider(color = CrispBorder)

        // Scene Content
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Scene quick selector pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(story.scenes) { idx, _ ->
                    val current = idx == safeIndex
                    Surface(
                        onClick = { onSelectScene(idx) },
                        shape = CircleShape,
                        color = when {
                            current -> Color(0xFF0284C7)
                            idx < safeIndex -> Color(0xFFD1FAE5)
                            else -> Color(0xFFF1F5F9)
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    current -> Color.White
                                    idx < safeIndex -> Color(0xFF047857)
                                    else -> Color(0xFF475569)
                                }
                            )
                        }
                    }
                }
            }

            // Dedicated Realistic Animated Scene Illustration Card (changes per page)
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, CrispBorder),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clickable { pulseBoost = !pulseBoost }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = safeIndex,
                        transitionSpec = {
                            val forward = targetState >= initialState
                            val enterOffset: (Int) -> Int = { w -> if (forward) w / 4 else -w / 4 }
                            val exitOffset: (Int) -> Int = { w -> if (forward) -w / 4 else w / 4 }
                            (slideInHorizontally(tween(460), enterOffset) +
                                fadeIn(tween(460)) +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(460)))
                                .togetherWith(
                                    slideOutHorizontally(tween(420), exitOffset) +
                                        fadeOut(tween(380)) +
                                        scaleOut(targetScale = 1.03f, animationSpec = tween(420))
                                )
                        },
                        label = "kids_scene_page_transition",
                        modifier = Modifier.fillMaxSize()
                    ) { targetIdx ->
                        val targetScene = story.scenes[targetIdx.coerceIn(0, story.scenes.lastIndex)]
                        val targetDrawable = sceneDrawables.getOrElse(targetIdx) { sceneDrawables.first() }
                        KidsSceneIllustration(
                            drawableRes = targetDrawable,
                            spec = targetScene.illustration,
                            animate = true,
                            sceneSeed = story.id * 10 + targetIdx,
                            pulseScaleBoost = pulseBoost,
                            contentDescription = targetScene.heading(language),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Scene badge top-left
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (language == KidsLanguage.EN) {
                                "Scene ${scene.sceneNumber}"
                            } else {
                                "Picha ya ${scene.sceneNumber}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    // Scene Bible verse reference badge top-right
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = scene.reference,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0284C7)
                            )
                        }
                    }
                }
            }

            // Scene Heading & Paragraph
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, CrispBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = scene.heading(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = scene.text(language),
                        fontSize = textSizeSp,
                        lineHeight = textSizeSp * 1.5f,
                        color = InkPrimary
                    )
                }
            }

            // Moral Lesson + Start Quiz Card on the final scene
            if (isLast) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.5.dp, Color(0xFFF59E0B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kids_moral_lesson_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFD97706)
                            )
                            Text(
                                text = if (language == KidsLanguage.EN) {
                                    "Moral Lesson ⭐ Story Complete!"
                                } else {
                                    "Somo la Maadili ⭐ Hadithi Imekamilika!"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                        }
                        Text(
                            text = story.moral(language),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                        Button(
                            onClick = onStartQuiz,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kids_start_quiz_btn")
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (language == KidsLanguage.EN) {
                                    "Start Story Quiz (5 Questions)"
                                } else {
                                    "Anza Jaribio la Hadithi (Maswali 5)"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Interactive "What did you learn today?" reflection question at the end of the story
                KidsWhatDidYouLearnCard(
                    storyId = story.id,
                    language = language,
                    savedReflection = savedReflection,
                    onSaveReflection = onSaveReflection
                )
            }
        }

        // Bottom Previous / Next Scene Controls
        HorizontalDivider(color = CrispBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { onSelectScene(safeIndex - 1) },
                enabled = !isFirst,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("kids_prev_scene_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (language == KidsLanguage.EN) "Previous" else "Iliyopita")
            }

            if (!isLast) {
                Button(
                    onClick = { onSelectScene(safeIndex + 1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0284C7),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("kids_next_scene_btn")
                ) {
                    Text(
                        text = if (language == KidsLanguage.EN) "Next Scene" else "Inayofuata",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            } else {
                Button(
                    onClick = onStartQuiz,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (language == KidsLanguage.EN) "Take Quiz" else "Fanya Jaribio",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
internal fun KidsWhatDidYouLearnCard(
    storyId: Int,
    language: KidsLanguage,
    savedReflection: String,
    onSaveReflection: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(storyId, savedReflection) { mutableStateOf(savedReflection) }
    var isEditing by remember(storyId, savedReflection) { mutableStateOf(savedReflection.isBlank()) }

    val suggestions = if (language == KidsLanguage.EN) {
        listOf(
            "God always watches over me",
            "I can trust and obey God",
            "I should be kind and helpful",
            "I will forgive and love others",
            "God gives courage when I pray"
        )
    } else {
        listOf(
            "Mungu ananilinda siku zote",
            "Ninaweza kumwamini na kumtii Mungu",
            "Niwe mwema na mwenye msaada",
            "Nitasamehe na kuwapenda wengine",
            "Mungu hunipa ujasiri ninapoomba"
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF0F9FF),
        border = BorderStroke(1.5.dp, Color(0xFF38BDF8)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("kids_what_learned_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = Color(0xFF0284C7)
                )
                Text(
                    text = if (language == KidsLanguage.EN) {
                        "What did you learn today?"
                    } else {
                        "Ulijifunza nini leo?"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0C4A6E)
                )
            }

            if (!isEditing && savedReflection.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, Color(0xFF34D399)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF059669)
                        )
                        Text(
                            text = savedReflection,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { isEditing = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (language == KidsLanguage.EN) "Edit" else "Hariri")
                        }
                    }
                }
            } else {
                Text(
                    text = if (language == KidsLanguage.EN) {
                        "Tap an idea or write your own answer below:"
                    } else {
                        "Gusa wazo au andika jibu lako hapa chini:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0369A1)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(suggestions) { _, chipText ->
                        FilterChip(
                            selected = draft == chipText,
                            onClick = { draft = chipText },
                            label = { Text(chipText, maxLines = 1) }
                        )
                    }
                }

                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            if (language == KidsLanguage.EN) {
                                "Today I learned..."
                            } else {
                                "Leo nimejifunza..."
                            }
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kids_reflection_input")
                )

                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSaveReflection(draft)
                            isEditing = false
                        }
                    },
                    enabled = draft.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0284C7),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kids_reflection_save_btn")
                ) {
                    Text(
                        text = if (language == KidsLanguage.EN) {
                            "Save What I Learned ⭐"
                        } else {
                            "Hifadhi Nilichojifunza ⭐"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
