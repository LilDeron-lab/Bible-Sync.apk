package com.example.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleTranslation
import com.example.data.HighlightColor
import com.example.data.NoteCategory
import com.example.ui.theme.HighlightBlueDark
import com.example.ui.theme.HighlightBlueLight
import com.example.ui.theme.HighlightGoldDark
import com.example.ui.theme.HighlightGoldLight
import com.example.ui.theme.HighlightGreenDark
import com.example.ui.theme.HighlightGreenLight
import com.example.ui.theme.HighlightLavenderDark
import com.example.ui.theme.HighlightLavenderLight
import com.example.ui.theme.HighlightRoseDark
import com.example.ui.theme.HighlightRoseLight
import com.example.ui.theme.InsightYellow
import com.example.ui.theme.InsightYellowBg
import com.example.ui.theme.InsightYellowDarkBg
import com.example.ui.theme.PrayerBlue
import com.example.ui.theme.PrayerBlueBg
import com.example.ui.theme.PrayerBlueDarkBg
import com.example.ui.theme.QuestionRed
import com.example.ui.theme.QuestionRedBg
import com.example.ui.theme.QuestionRedDarkBg
import com.example.ui.theme.SermonGreen
import com.example.ui.theme.SermonGreenBg
import com.example.ui.theme.SermonGreenDarkBg

data class HomeBackdrop(
    val index: Int,
    val title: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int
)

val HOME_BACKDROPS = listOf(
    HomeBackdrop(0, "Galilee Morning", "Bright sunrise over olive hills", R.drawable.img_bg_olive_dawn),
    HomeBackdrop(1, "Sunlit Study", "Bright morning light on the Word", R.drawable.img_bg_bright_study),
    HomeBackdrop(2, "Bright Waters", "Crystal alpine lake in morning sun", R.drawable.img_bg_bright_waters),
    HomeBackdrop(3, "Radiant Hills", "Golden sunbeams & wildflowers", R.drawable.img_bg_bright_hills),
    HomeBackdrop(4, "Daylight Hall", "White sanctuary bathed in sunlight", R.drawable.img_bg_bright_sanctuary),
    HomeBackdrop(5, "Golden Harvest", "Sunlit wheat fields at dawn", R.drawable.img_bg_wheat_harvest)
)

fun NoteCategory.accentColor(): Color = when (this) {
    NoteCategory.PRAYER -> PrayerBlue
    NoteCategory.INSIGHT -> InsightYellow
    NoteCategory.QUESTION -> QuestionRed
    NoteCategory.SERMON -> SermonGreen
}

@Composable
fun NoteCategory.containerColor(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        NoteCategory.PRAYER -> if (dark) PrayerBlueDarkBg else PrayerBlueBg
        NoteCategory.INSIGHT -> if (dark) InsightYellowDarkBg else InsightYellowBg
        NoteCategory.QUESTION -> if (dark) QuestionRedDarkBg else QuestionRedBg
        NoteCategory.SERMON -> if (dark) SermonGreenDarkBg else SermonGreenBg
    }
}

fun HighlightColor.swatchColor(): Color = when (this) {
    HighlightColor.GOLD -> Color(0xFFFBC02D)
    HighlightColor.GREEN -> Color(0xFF43A047)
    HighlightColor.BLUE -> Color(0xFF1E88E5)
    HighlightColor.ROSE -> Color(0xFFE91E63)
    HighlightColor.LAVENDER -> Color(0xFF8E24AA)
}

@Composable
fun HighlightColor.verseBackgroundColor(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        HighlightColor.GOLD -> if (dark) HighlightGoldDark else HighlightGoldLight
        HighlightColor.GREEN -> if (dark) HighlightGreenDark else HighlightGreenLight
        HighlightColor.BLUE -> if (dark) HighlightBlueDark else HighlightBlueLight
        HighlightColor.ROSE -> if (dark) HighlightRoseDark else HighlightRoseLight
        HighlightColor.LAVENDER -> if (dark) HighlightLavenderDark else HighlightLavenderLight
    }
}

@Composable
fun TranslationTogglePill(
    selected: BibleTranslation,
    onSelect: (BibleTranslation) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "translation_toggle"
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BibleTranslation.entries.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    )
                    .clickable { onSelect(option) }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .testTag("${testTagPrefix}_${option.code.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
