package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BibleTranslation
import com.example.data.KidsLanguage
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SacredNavy
import com.example.ui.theme.ScriptureSerifFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: BibleUiState,
    bookmarksCount: Int,
    highlightsCount: Int,
    notesCount: Int,
    recentSearchesCount: Int,
    onSetPrimaryTranslation: (BibleTranslation) -> Unit,
    onSetCompareTranslation: (BibleTranslation) -> Unit,
    onSetReaderFontSize: (Float) -> Unit,
    onSetReaderLineSpacing: (Float) -> Unit,
    onSetShowBilingualBookNames: (Boolean) -> Unit,
    onSetKeepScreenAwakeReading: (Boolean) -> Unit,
    onSetHomeBackgroundBrightness: (Float) -> Unit,
    onSetHomeAutoRotateBackground: (Boolean) -> Unit,
    onSelectHomeBackground: (Int) -> Unit,
    onOpenNotificationsSheet: () -> Unit,
    onSetKidsLanguage: (KidsLanguage) -> Unit,
    onSetKidsAudioEnabled: (Boolean) -> Unit,
    onSetKidsAgeGroup: (String) -> Unit,
    onSetKidsDailyTimeLimit: (Int) -> Unit,
    onResetKidsUsageToday: () -> Unit,
    onClearRecentSearches: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.prefs
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val brightPreviewMatrix = ColorMatrix(
        floatArrayOf(
            1.02f, 0f, 0f, 0f, (prefs.homeBackgroundBrightness - 0.85f) * 62f,
            0f, 1.02f, 0f, 0f, (prefs.homeBackgroundBrightness - 0.85f) * 62f,
            0f, 0f, 1.02f, 0f, (prefs.homeBackgroundBrightness - 0.85f) * 62f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = statusBarTop + 14.dp,
                bottom = bottomBarPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SacredNavy.copy(alpha = 0.1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = SacredNavy,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "App Settings",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Customize Bible versions, brightness, notifications, Kids Mode & legal rules",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            // 1. Bible Versions & Reading Settings
            item {
                SettingsSectionCard(
                    title = "Bible Translations & Reader",
                    icon = Icons.AutoMirrored.Filled.MenuBook
                ) {
                    Text(
                        text = "Primary Bible Translation",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BibleTranslation.entries.forEach { t ->
                            FilterChip(
                                selected = prefs.primaryTranslation == t,
                                onClick = { onSetPrimaryTranslation(t) },
                                label = { Text("${t.shortLabel} (${t.code})") },
                                modifier = Modifier.testTag("settings_primary_trans_${t.code.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = "${prefs.primaryTranslation.fullName} — ${prefs.primaryTranslation.licenseSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SacredNavy
                    )

                    HorizontalDivider(color = CrispBorder)

                    Text(
                        text = "Split-Screen Comparison Translation",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BibleTranslation.entries.forEach { t ->
                            FilterChip(
                                selected = prefs.compareTranslation == t,
                                onClick = { onSetCompareTranslation(t) },
                                label = { Text("${t.shortLabel} (${t.code})") },
                                modifier = Modifier.testTag("settings_compare_trans_${t.code.lowercase()}")
                            )
                        }
                    }

                    HorizontalDivider(color = CrispBorder)

                    SettingsSwitchRow(
                        title = "Bilingual Book Titles",
                        subtitle = "Display English & Kiswahili book names together (e.g. John • Yohana)",
                        checked = prefs.showBilingualBookNames,
                        onCheckedChange = onSetShowBilingualBookNames,
                        testTag = "settings_bilingual_books_switch"
                    )

                    HorizontalDivider(color = CrispBorder)

                    SettingsSwitchRow(
                        title = "Keep Screen Awake While Reading",
                        subtitle = "Prevent screen sleep during sermons or quiet study in Bible tab",
                        checked = prefs.keepScreenAwakeReading,
                        onCheckedChange = onSetKeepScreenAwakeReading,
                        testTag = "settings_keep_awake_switch"
                    )
                }
            }

            // 2. Typography & Live Verse Preview
            item {
                SettingsSectionCard(
                    title = "Reader Text Size & Spacing",
                    icon = Icons.Filled.FormatSize
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Font Size", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                        Text("${prefs.readerFontSize.roundToInt()} pt", style = MaterialTheme.typography.labelMedium, color = SacredNavy)
                    }
                    Slider(
                        value = prefs.readerFontSize,
                        onValueChange = onSetReaderFontSize,
                        valueRange = 14f..26f,
                        modifier = Modifier.testTag("settings_font_size_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Line Spacing", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                        Text("%.2fx".format(prefs.readerLineSpacing), style = MaterialTheme.typography.labelMedium, color = SacredNavy)
                    }
                    Slider(
                        value = prefs.readerLineSpacing,
                        onValueChange = onSetReaderLineSpacing,
                        valueRange = 1.25f..1.85f,
                        modifier = Modifier.testTag("settings_line_spacing_slider")
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, CrispBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Preview (${prefs.primaryTranslation.shortLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = SacredNavy,
                                fontWeight = FontWeight.Bold
                            )
                            val previewSample = when (prefs.primaryTranslation) {
                                BibleTranslation.KJV ->
                                    "1 The LORD is my shepherd; I shall not want."
                                BibleTranslation.SWULB ->
                                    "1 Yahwe ni mchungaji wangu; sita pungukiwa na kitu."
                                BibleTranslation.BSB ->
                                    "1 The LORD is my shepherd; I shall not want."
                            }
                            Text(
                                text = previewSample,
                                fontFamily = ScriptureSerifFamily,
                                fontSize = prefs.readerFontSize.sp,
                                lineHeight = (prefs.readerFontSize * prefs.readerLineSpacing).sp,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            // 3. Home Background Brightness & Slideshow
            item {
                SettingsSectionCard(
                    title = "Home Background & Brightness",
                    icon = Icons.Filled.BrightnessHigh
                ) {
                    val brightnessPct = (((prefs.homeBackgroundBrightness - 0.9f) / 0.6f) * 100f).roundToInt().coerceIn(0, 100)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Background Image Brightness", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                        Text(
                            text = when {
                                brightnessPct >= 70 -> "Ultra Bright ($brightnessPct%)"
                                brightnessPct >= 40 -> "Bright ($brightnessPct%)"
                                else -> "Soft ($brightnessPct%)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = SacredNavy
                        )
                    }
                    Slider(
                        value = prefs.homeBackgroundBrightness,
                        onValueChange = onSetHomeBackgroundBrightness,
                        valueRange = 0.9f..1.5f,
                        modifier = Modifier.testTag("settings_brightness_slider")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HOME_BACKDROPS, key = { it.index }) { bg ->
                            val selected = prefs.homeBackgroundIndex == bg.index
                            Box(
                                modifier = Modifier
                                    .size(width = 64.dp, height = 84.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) SacredNavy else CrispBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectHomeBackground(bg.index) }
                            ) {
                                Image(
                                    painter = painterResource(id = bg.drawableRes),
                                    contentDescription = bg.title,
                                    contentScale = ContentScale.Crop,
                                    colorFilter = ColorFilter.colorMatrix(brightPreviewMatrix),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    SettingsSwitchRow(
                        title = "Auto-Rotate Backdrops (Every 6s)",
                        subtitle = "Cycle seamlessly through all 6 bright daylight backgrounds",
                        checked = prefs.homeAutoRotateBackground,
                        onCheckedChange = onSetHomeAutoRotateBackground,
                        testTag = "settings_autorotate_switch"
                    )
                }
            }

            // 4. Daily Verse Notifications
            item {
                SettingsSectionCard(
                    title = "Daily Verse Notifications",
                    icon = Icons.Filled.NotificationsActive
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (prefs.dailyNotificationEnabled) {
                                    "Enabled at %02d:%02d daily".format(prefs.dailyNotificationHour, prefs.dailyNotificationMinute)
                                } else {
                                    "Daily reminder is off"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                            Text(
                                text = "Delivers an offline KJV & Kiswahili (ULB) daily verse",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenNotificationsSheet,
                            modifier = Modifier.testTag("settings_configure_notif_btn")
                        ) {
                            Text("Configure")
                        }
                    }
                }
            }

            // 5. Kids Mode Settings
            item {
                SettingsSectionCard(
                    title = "Little Bible Explorers (Kids Mode)",
                    icon = Icons.Filled.AutoStories
                ) {
                    Text("Kids Story Language", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KidsLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.kidsLanguage == lang,
                                onClick = { onSetKidsLanguage(lang) },
                                label = { Text(if (lang == KidsLanguage.EN) "English" else "Kiswahili") }
                            )
                        }
                    }

                    Text("Age Group Filter", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("3-12" to "All (3–12)", "3-6" to "Ages 3–6", "7-12" to "Ages 7–12").forEach { (code, label) ->
                            FilterChip(
                                selected = prefs.kidsAgeGroup == code,
                                onClick = { onSetKidsAgeGroup(code) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("Daily Screen Time Limit", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0 to "Unlimited", 15 to "15 min", 30 to "30 min", 45 to "45 min", 60 to "60 min").forEach { (mins, label) ->
                            FilterChip(
                                selected = prefs.kidsDailyTimeLimitMinutes == mins,
                                onClick = { onSetKidsDailyTimeLimit(mins) },
                                label = { Text(label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Used today: ${prefs.kidsSecondsUsedToday / 60} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        TextButton(onClick = onResetKidsUsageToday) {
                            Text("Reset Today's Timer")
                        }
                    }

                    HorizontalDivider(color = CrispBorder)

                    SettingsSwitchRow(
                        title = "Story Read-Aloud Narration",
                        subtitle = "Enable built-in voice narration inside Little Bible Explorers",
                        checked = prefs.kidsAudioNarrationEnabled,
                        onCheckedChange = onSetKidsAudioEnabled,
                        testTag = "settings_kids_audio_switch"
                    )
                }
            }

            // 6. Offline Study Data Management
            item {
                SettingsSectionCard(
                    title = "Offline Library & Study Data",
                    icon = Icons.Filled.DeleteSweep
                ) {
                    Text(
                        text = "Saved locally on device: $bookmarksCount Bookmarks • $highlightsCount Highlights • $notesCount Notes • $recentSearchesCount Recent Searches",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedButton(
                        onClick = onClearRecentSearches,
                        enabled = recentSearchesCount > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_recent_searches_btn")
                    ) {
                        Text(if (recentSearchesCount > 0) "Clear Recent Searches ($recentSearchesCount)" else "No Recent Searches to Clear")
                    }
                }
            }

            // 7. Legal, Terms & Conditions, Copyrights & Policy Rules
            item {
                SettingsSectionCard(
                    title = "Terms, Copyright & Policy Rules",
                    icon = Icons.Filled.Gavel
                ) {
                    LegalMenuRow(
                        icon = Icons.Filled.Gavel,
                        title = "Terms & Conditions of Use",
                        subtitle = "Usage license, copyright rules, ShareAlike terms & user note ownership",
                        onClick = { onOpenLegalDoc(LegalDocType.TERMS) },
                        testTag = "settings_terms_row"
                    )
                    HorizontalDivider(color = CrispBorder)
                    LegalMenuRow(
                        icon = Icons.Filled.Copyright,
                        title = "Scripture Copyright & Licenses",
                        subtitle = "KJV (Public Domain), Kiswahili ULB (CC BY-SA 4.0) & BSB (CC0)",
                        onClick = { onOpenLegalDoc(LegalDocType.COPYRIGHTS) },
                        testTag = "settings_copyrights_row"
                    )
                    HorizontalDivider(color = CrispBorder)
                    LegalMenuRow(
                        icon = Icons.Filled.VerifiedUser,
                        title = "Policy Rules & Privacy Policy",
                        subtitle = "Zero-tracking offline privacy, minimum permissions & Kids safety rules",
                        onClick = { onOpenLegalDoc(LegalDocType.POLICY_RULES) },
                        testTag = "settings_policy_rules_row"
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, CrispBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SacredNavy,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun LegalMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SacredNavy,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open $title",
            tint = InkSecondary
        )
    }
}
