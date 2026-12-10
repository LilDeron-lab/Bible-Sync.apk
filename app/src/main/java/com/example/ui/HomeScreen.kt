package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkEntity
import com.example.data.HighlightEntity
import com.example.data.RecentSearchEntity
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SacredNavy
import com.example.ui.theme.ScriptureSerifFamily
import kotlinx.coroutines.delay

import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.data.BibleTranslation

@Composable
fun HomeScreen(
    uiState: BibleUiState,
    bookmarks: List<BookmarkEntity>,
    highlights: List<HighlightEntity>,
    recentSearches: List<RecentSearchEntity>,
    onSelectBackground: (Int) -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBibleChapter: (Int, Int, Int?) -> Unit,
    onOpenSplitCompare: (Int, Int, Int?) -> Unit,
    onToggleBookmarkDaily: () -> Unit,
    onAddNoteForDaily: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val activeBackdrop = HOME_BACKDROPS.getOrElse(uiState.prefs.homeBackgroundIndex) { HOME_BACKDROPS.first() }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val dailyPair = uiState.dailyVerse
    val dailyBookmarked = dailyPair?.let { pair -> bookmarks.any { it.verseId == pair.first.id } } ?: false

    val currentBgIndex by rememberUpdatedState(uiState.prefs.homeBackgroundIndex)
    val autoRotate by rememberUpdatedState(uiState.prefs.homeAutoRotateBackground)
    LaunchedEffect(autoRotate) {
        if (!autoRotate) return@LaunchedEffect
        while (true) {
            delay(6000L)
            val nextIndex = (currentBgIndex + 1) % HOME_BACKDROPS.size
            onSelectBackground(nextIndex)
        }
    }

    val brightnessFactor = uiState.prefs.homeBackgroundBrightness
    val brightMatrix = ColorMatrix(
        floatArrayOf(
            1.02f, 0f, 0f, 0f, (brightnessFactor - 0.85f) * 62f,
            0f, 1.02f, 0f, 0f, (brightnessFactor - 0.85f) * 62f,
            0f, 0f, 1.02f, 0f, (brightnessFactor - 0.85f) * 62f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    val homeMotion = rememberInfiniteTransition(label = "home_ken_burns")
    val bgScale by homeMotion.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "home_bg_scale"
    )
    val bgPanX by homeMotion.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "home_bg_pan_x"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed 6-image bright background occupying the entire Home Page with gentle Ken Burns motion
        Crossfade(
            targetState = activeBackdrop,
            animationSpec = tween(durationMillis = 900),
            label = "home_backdrop_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { backdrop ->
            Image(
                painter = painterResource(id = backdrop.drawableRes),
                contentDescription = backdrop.title,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(brightMatrix),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bgScale
                        scaleY = bgScale
                        translationX = bgPanX
                    }
            )
        }

        // Airy radiant white veil so background photos shine brightly while white cards remain crisp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x96FFFFFF),
                            Color(0x2EFFFFFF),
                            Color(0xB8FFFFFF)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = statusBarTop + 12.dp,
                bottom = bottomBarPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BibleSync",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "KJV • Kiswahili ULB • BSB (Offline)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SacredNavy
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f))
                                .border(1.dp, CrispBorder, CircleShape)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.prefs.dailyNotificationEnabled) {
                                    Icons.Filled.NotificationsActive
                                } else {
                                    Icons.Filled.NotificationsNone
                                },
                                contentDescription = "Daily Verse Notifications",
                                tint = if (uiState.prefs.dailyNotificationEnabled) SacredNavy else InkPrimary
                            )
                        }

                        IconButton(
                            onClick = { onOpenSearch("") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f))
                                .border(1.dp, CrispBorder, CircleShape)
                                .testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search entire Bible",
                                tint = InkPrimary
                            )
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f))
                                .border(1.dp, CrispBorder, CircleShape)
                                .testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "App Settings",
                                tint = InkPrimary
                            )
                        }
                    }
                }
            }

            // Full-Bible Search Quick Bar
            item {
                Surface(
                    onClick = { onOpenSearch("") },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, CrispBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = SacredNavy
                        )
                        Text(
                            text = "Search verses or keywords (English & Kiswahili)...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 6-Image Home Background Selector (interchanging every 6 seconds)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Backdrop (${activeBackdrop.index + 1}/6 • ${activeBackdrop.title})",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(HOME_BACKDROPS, key = { it.index }) { backdrop ->
                            val isSelected = backdrop.index == activeBackdrop.index
                            Box(
                                modifier = Modifier
                                    .size(width = 72.dp, height = 96.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) SacredNavy else Color.White,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectBackground(backdrop.index) }
                                    .testTag("home_bg_thumb_${backdrop.index}")
                            ) {
                                Image(
                                    painter = painterResource(id = backdrop.drawableRes),
                                    contentDescription = "Select ${backdrop.title} background",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xAA000000))
                                            )
                                        )
                                )
                                Text(
                                    text = backdrop.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Verse of the Day Card (White Frosted Card)
            if (dailyPair != null) {
                val (verse, book) = dailyPair
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, CrispBorder),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "VERSE OF THE DAY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SacredNavy,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp
                                    )
                                    Text(
                                        text = "${book.nameEn} ${verse.chapter}:${verse.verse}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = onToggleBookmarkDaily,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("daily_verse_bookmark_btn")
                                ) {
                                    Icon(
                                        imageVector = if (dailyBookmarked) {
                                            Icons.Filled.Bookmark
                                        } else {
                                            Icons.Filled.BookmarkBorder
                                        },
                                        contentDescription = "Bookmark Daily Verse",
                                        tint = SacredNavy
                                    )
                                }
                            }

                            Text(
                                text = "“${verse.textKjv}”",
                                fontFamily = ScriptureSerifFamily,
                                fontSize = 17.sp,
                                lineHeight = 25.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = "KJV",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(CrispBorder)
                            )

                            val secondaryTrans = if (uiState.prefs.compareTranslation == BibleTranslation.KJV) {
                                BibleTranslation.SWULB
                            } else {
                                uiState.prefs.compareTranslation
                            }
                            Text(
                                text = "“${verse.textFor(secondaryTrans)}”",
                                fontFamily = ScriptureSerifFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = "${secondaryTrans.fullName} (${secondaryTrans.licenseSummary})",
                                style = MaterialTheme.typography.labelSmall,
                                color = SacredNavy
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenBibleChapter(book.id, verse.chapter, verse.verse) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SacredNavy,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("daily_read_chapter_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Read", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onAddNoteForDaily,
                                    border = BorderStroke(1.dp, SacredNavy.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SacredNavy),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("daily_add_note_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.EditNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Note", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions: Continue Reading & Split Screen Compare
            item {
                val currentBook = uiState.booksById[uiState.primaryBookId]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = {
                            onOpenBibleChapter(uiState.primaryBookId, uiState.primaryChapter, null)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, CrispBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_continue_reading_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = SacredNavy
                            )
                            Text(
                                text = "Continue",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Text(
                                text = if (currentBook != null) {
                                    "${currentBook.displayName(uiState.prefs.primaryTranslation)} ${uiState.primaryChapter}"
                                } else {
                                    "John 3"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            val topBook = uiState.topBookId
                            val topChap = uiState.topChapter
                            onOpenSplitCompare(topBook, topChap, uiState.topTargetVerse)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, CrispBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_split_compare_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Splitscreen,
                                contentDescription = null,
                                tint = SacredNavy
                            )
                            Text(
                                text = "Split View",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Text(
                                text = "Compare 2 Verses",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Bookmarks & Highlights Summary
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, CrispBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bookmarks (${bookmarks.size}) & Highlights (${highlights.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            TextButton(
                                onClick = onOpenBookmarks,
                                modifier = Modifier.testTag("home_view_bookmarks_btn")
                            ) {
                                Text("View All", color = SacredNavy)
                            }
                        }

                        if (bookmarks.isEmpty() && highlights.isEmpty()) {
                            Text(
                                text = "Tap any verse while reading or searching to highlight or bookmark it for quick offline study.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(bookmarks.take(8), key = { "bm_${it.verseId}" }) { bm ->
                                    Surface(
                                        onClick = { onOpenBibleChapter(bm.bookId, bm.chapter, bm.verse) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, CrispBorder),
                                        modifier = Modifier.width(190.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Bookmark,
                                                    contentDescription = null,
                                                    tint = SacredNavy,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "${bm.bookNameEn} ${bm.chapter}:${bm.verse}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SacredNavy
                                                )
                                            }
                                            Text(
                                                text = bm.previewText,
                                                style = MaterialTheme.typography.bodySmall,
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
            }

            // Recent Searches
            if (recentSearches.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, CrispBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    tint = SacredNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Recent Searches",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(recentSearches, key = { it.query }) { entry ->
                                    Surface(
                                        onClick = { onOpenSearch(entry.query) },
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, CrispBorder)
                                    ) {
                                        Text(
                                            text = entry.query,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
