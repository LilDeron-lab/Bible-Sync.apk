package com.example.ui.kids

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BibleUserPrefs
import com.example.data.KidsAchievementStatus
import com.example.data.KidsLanguage
import com.example.data.KidsProgressEntity
import com.example.data.KidsStory
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite

@Composable
fun KidsQuizScreen(
    story: KidsStory,
    questionIndex: Int,
    selectedOption: Int?,
    correctCount: Int,
    finished: Boolean,
    language: KidsLanguage,
    savedReflection: String,
    onSaveReflection: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onReplayQuiz: () -> Unit,
    onBackHome: () -> Unit,
    onToggleLanguage: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackHome() }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(
                top = statusBarTop,
                bottom = bottomBarPadding.calculateBottomPadding()
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBackHome, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
                Column {
                    Text(
                        text = story.title(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = if (language == KidsLanguage.EN) "Story Quiz" else "Jaribio la Hadithi",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF059669),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(50),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(1.dp, Color(0xFFF59E0B))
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

        HorizontalDivider(color = CrispBorder)

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!finished) {
                val safeIdx = questionIndex.coerceIn(0, story.quiz.lastIndex)
                val q = story.quiz[safeIdx]
                val options = q.options(language)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == KidsLanguage.EN) {
                            "Question ${safeIdx + 1} of ${story.quiz.size}"
                        } else {
                            "Swali la ${safeIdx + 1} / ${story.quiz.size}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0284C7)
                    )
                    Text(
                        text = "⭐ $correctCount",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD97706)
                    )
                }

                LinearProgressIndicator(
                    progress = { (safeIdx + 1).toFloat() / story.quiz.size.toFloat() },
                    color = Color(0xFF0284C7),
                    trackColor = Color(0xFFE2E8F0),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF0F9FF),
                    border = BorderStroke(1.5.dp, Color(0xFFBAE6FD)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = q.question(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                val letters = listOf("A", "B", "C", "D")
                options.forEachIndexed { idx, optText ->
                    val answered = selectedOption != null
                    val isSelected = selectedOption == idx
                    val isRight = idx == q.correctIndex

                    val bgColor = when {
                        !answered -> PureWhite
                        isRight -> Color(0xFFDCFCE7)
                        isSelected && !isRight -> Color(0xFFFEF3C7)
                        else -> Color(0xFFF8FAFC)
                    }
                    val borderColor = when {
                        !answered -> CrispBorder
                        isRight -> Color(0xFF16A34A)
                        isSelected && !isRight -> Color(0xFFF59E0B)
                        else -> CrispBorder
                    }

                    Surface(
                        onClick = { onSelectOption(idx) },
                        enabled = !answered,
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected || (answered && isRight)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kids_quiz_opt_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (answered && isRight) Color(0xFF16A34A) else Color(0xFFE0F2FE),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = letters.getOrElse(idx) { "${idx + 1}" },
                                        fontWeight = FontWeight.Bold,
                                        color = if (answered && isRight) Color.White else Color(0xFF0369A1)
                                    )
                                }
                            }
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (selectedOption != null) {
                    val gotIt = selectedOption == q.correctIndex
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (gotIt) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, if (gotIt) Color(0xFF10B981) else Color(0xFFF59E0B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (gotIt) {
                                    if (language == KidsLanguage.EN) "Great job! That's right! ⭐" else "Hongera sana! Umejibu sahihi! ⭐"
                                } else {
                                    if (language == KidsLanguage.EN) "Good try! Let's learn together:" else "Jaribio zuri! Tujifunze pamoja:"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (gotIt) Color(0xFF047857) else Color(0xFFB45309)
                            )
                            Text(
                                text = q.explanation(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }

                    Button(
                        onClick = onNextQuestion,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0284C7),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kids_quiz_next_btn")
                    ) {
                        Text(
                            text = if (safeIdx + 1 < story.quiz.size) {
                                if (language == KidsLanguage.EN) "Next Question" else "Swali Linalofuata"
                            } else {
                                if (language == KidsLanguage.EN) "See Your Stars!" else "Ona Nyota Zako!"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Encouraging Quiz Summary
                val stars = when {
                    correctCount >= 5 -> 3
                    correctCount >= 3 -> 2
                    else -> 1
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(2.dp, Color(0xFFF59E0B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "⭐".repeat(stars), fontSize = 40.sp)
                        Text(
                            text = if (language == KidsLanguage.EN) {
                                "Awesome Explorer!"
                            } else {
                                "Mchunguzi Hodari!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = if (language == KidsLanguage.EN) {
                                "You answered $correctCount out of ${story.quiz.size} questions right and earned $stars Quiz Stars!"
                            } else {
                                "Umejibu maswali $correctCount kati ya ${story.quiz.size} kwa usahihi na umepata Nyota $stars!"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkSecondary
                        )
                        Text(
                            text = story.moral(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF047857)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReplayQuiz,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (language == KidsLanguage.EN) "Play Again" else "Cheza Tena")
                            }
                            Button(
                                onClick = onBackHome,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (language == KidsLanguage.EN) "More Stories" else "Hadithi Zaidi")
                            }
                        }
                    }
                }

                KidsWhatDidYouLearnCard(
                    storyId = story.id,
                    language = language,
                    savedReflection = savedReflection,
                    onSaveReflection = onSaveReflection
                )
            }
        }
    }
}

@Composable
fun KidsQuizzesHubSection(
    stories: List<KidsStory>,
    progressMap: Map<Int, KidsProgressEntity>,
    language: KidsLanguage,
    onStartQuiz: (Int) -> Unit
) {
    val completedCount = progressMap.values.count { it.quizCompleted }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFF6EE7B7)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (language == KidsLanguage.EN) "Bible Quizzes" else "Majaribio ya Biblia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46)
                    )
                    Text(
                        text = if (language == KidsLanguage.EN) {
                            "$completedCount of 40 quizzes completed (200 total questions)"
                        } else {
                            "Majaribio $completedCount kati ya 40 yamekamilika (maswali 200)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF047857)
                    )
                }
                Icon(Icons.Filled.Quiz, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(30.dp))
            }
        }

        stories.forEach { story ->
            val prog = progressMap[story.id]
            val done = prog?.quizCompleted == true
            Surface(
                onClick = { onStartQuiz(story.id) },
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, if (done) Color(0xFF86EFAC) else CrispBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${story.id}. ${story.title(language)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "${story.reference} • ${story.quiz.size} ${if (language == KidsLanguage.EN) "questions" else "maswali"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    if (done) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFDCFCE7)
                        ) {
                            Text(
                                text = "${prog!!.bestQuizScore}/5 • ${"⭐".repeat(prog.quizStars.coerceAtLeast(1))}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Text(
                                text = if (language == KidsLanguage.EN) "Start" else "Anza",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0284C7),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KidsAchievementsSection(
    achievements: List<KidsAchievementStatus>,
    totalStars: Int,
    completedStories: Int,
    completedQuizzes: Int,
    language: KidsLanguage
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.5.dp, Color(0xFFFCD34D)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AchievementStatPill("⭐ $totalStars", if (language == KidsLanguage.EN) "Stars" else "Nyota")
                AchievementStatPill("$completedStories/40", if (language == KidsLanguage.EN) "Stories" else "Hadithi")
                AchievementStatPill("$completedQuizzes/40", if (language == KidsLanguage.EN) "Quizzes" else "Majaribio")
            }
        }

        achievements.forEach { item ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (item.unlocked) Color(0xFFF0FDF4) else PureWhite,
                border = BorderStroke(1.5.dp, if (item.unlocked) Color(0xFF22C55E) else CrispBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (item.unlocked) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(item.badge.emoji, fontSize = 24.sp)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.badge.title(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = item.badge.desc(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    if (item.unlocked) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Unlocked", tint = Color(0xFF16A34A))
                    } else {
                        Text(
                            text = item.progressLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementStatPill(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = InkPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
    }
}

@Composable
fun KidsParentSettingsDialog(
    prefs: BibleUserPrefs,
    onSetTimeLimit: (Int) -> Unit,
    onSetAudioEnabled: (Boolean) -> Unit,
    onSetAgeGroup: (String) -> Unit,
    onResetTimerToday: () -> Unit,
    onResetAllProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var unlocked by remember { mutableStateOf(false) }
    var mathInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (unlocked) Icons.Filled.VerifiedUser else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = Color(0xFF0284C7)
                )
                Text(if (unlocked) "Parent & Safety Controls" else "Parent Gate")
            }
        },
        text = {
            if (!unlocked) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Please solve this check to open parent settings: What is 6 × 7?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = mathInput,
                        onValueChange = {
                            mathInput = it.filter { ch -> ch.isDigit() }
                            gateError = false
                        },
                        label = { Text("Answer") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_gate_input")
                    )
                    if (gateError) {
                        Text("Please try again.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Daily Kids Screen-Time Limit",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Off", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (mins, lbl) ->
                            FilterChip(
                                selected = prefs.kidsDailyTimeLimitMinutes == mins,
                                onClick = { onSetTimeLimit(mins) },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Text(
                        text = "Reading Level / Age Group",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("3-6" to "Ages 3–6", "7-12" to "Ages 7–12", "3-12" to "All 3–12").forEach { (key, lbl) ->
                            FilterChip(
                                selected = prefs.kidsAgeGroup == key,
                                onClick = { onSetAgeGroup(key) },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Allow Audio Narration", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = prefs.kidsAudioNarrationEnabled, onCheckedChange = onSetAudioEnabled)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF0FDF4),
                        border = BorderStroke(1.dp, Color(0xFF86EFAC))
                    ) {
                        Text(
                            text = "Child Safe: 100% offline stories & quizzes. No ads, no public chat, and no external links.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF166534),
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onResetTimerToday, modifier = Modifier.weight(1f)) {
                            Text("Reset Today Timer", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = onResetAllProgress, modifier = Modifier.weight(1f)) {
                            Text("Reset Progress", fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!unlocked) {
                Button(
                    onClick = {
                        if (mathInput.trim() == "42") unlocked = true else gateError = true
                    },
                    modifier = Modifier.testTag("parent_gate_unlock_btn")
                ) {
                    Text("Unlock")
                }
            } else {
                Button(onClick = onDismiss) { Text("Done") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
