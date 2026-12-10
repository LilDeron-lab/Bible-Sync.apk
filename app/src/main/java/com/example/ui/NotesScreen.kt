package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BibleBook
import com.example.data.BibleReferenceParser
import com.example.data.BibleTranslation
import com.example.data.NoteCategory
import com.example.data.NoteEntity
import com.example.ui.theme.CrispBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScriptureSerifFamily
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotesScreen(
    uiState: BibleUiState,
    allNotes: List<NoteEntity>,
    filteredNotes: List<NoteEntity>,
    onStartBlankNote: () -> Unit,
    onStartNewNote: (NoteCategory) -> Unit,
    onOpenNoteDetail: (NoteEntity) -> Unit,
    onStartEditingNote: (NoteEntity) -> Unit,
    onCancelEditing: () -> Unit,
    onCloseDetail: () -> Unit,
    onUpdateDraftCategory: (NoteCategory) -> Unit,
    onUpdateDraftTitle: (String) -> Unit,
    onUpdateDraftContent: (String) -> Unit,
    onUpdateDraftTags: (String) -> Unit,
    onUpdateDraftVerseLink: (Int?, Int?, Int?) -> Unit,
    onImportVerseIntoDraft: suspend (String, String, String, BibleTranslation?) -> String?,
    onSaveDraft: () -> Unit,
    onDeleteNote: (Long) -> Unit,
    onSetCategoryFilter: (NoteCategory?) -> Unit,
    onSetBookFilter: (Int?) -> Unit,
    onSetTagFilter: (String?) -> Unit,
    onSetQueryFilter: (String) -> Unit,
    onClearFilters: () -> Unit,
    onOpenVerseInBible: (Int, Int, Int?) -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val selectedNote = remember(allNotes, uiState.selectedNoteId) {
        uiState.selectedNoteId?.let { id -> allNotes.firstOrNull { it.id == id } }
    }

    // 1. Editor View (Blank note page or editing existing note)
    if (uiState.isEditingNote && uiState.noteDraft != null) {
        BackHandler { onCancelEditing() }
        NoteEditorScreen(
            draft = uiState.noteDraft,
            books = uiState.books,
            booksById = uiState.booksById,
            onSelectCategory = onUpdateDraftCategory,
            onTitleChange = onUpdateDraftTitle,
            onContentChange = onUpdateDraftContent,
            onTagsChange = onUpdateDraftTags,
            onVerseLinkChange = onUpdateDraftVerseLink,
            onImportVerse = onImportVerseIntoDraft,
            onSave = onSaveDraft,
            onCancel = onCancelEditing,
            bottomBarPadding = bottomBarPadding,
            modifier = modifier
        )
        return
    }

    // 2. Read-Only Note View (with "Click here to edit" popup if user taps content area)
    if (selectedNote != null) {
        BackHandler { onCloseDetail() }
        NoteDetailScreen(
            note = selectedNote,
            versePreview = uiState.selectedNoteVersePreview,
            onBack = onCloseDetail,
            onEdit = { onStartEditingNote(selectedNote) },
            onDelete = { onDeleteNote(selectedNote.id) },
            onOpenInBible = {
                val bId = selectedNote.bookId
                val ch = selectedNote.chapter
                if (bId != null && ch != null) {
                    onOpenVerseInBible(bId, ch, selectedNote.verse)
                }
            },
            bottomBarPadding = bottomBarPadding,
            modifier = modifier
        )
        return
    }

    // 3. Notes Hub ("Splash Screen" of Notes)
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var showBookFilterSheet by remember { mutableStateOf(false) }

    val allTags = remember(allNotes) {
        allNotes.flatMap { it.tagsList() }.distinct().sorted()
    }
    val bookIdsWithNotes = remember(allNotes) {
        allNotes.mapNotNull { it.bookId }.toSet()
    }
    val activeBookFilterName = uiState.noteBookFilterId?.let { uiState.booksById[it]?.nameEn }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                bottom = bottomBarPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Study Notes",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Create a blank note or start with a quick reflection",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onStartBlankNote,
                        modifier = Modifier.testTag("create_new_note_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create New Notes")
                    }
                }
            }

            // 4 Quick Action Buttons (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickNoteCategoryButton(
                            category = NoteCategory.PRAYER,
                            onClick = { onStartNewNote(NoteCategory.PRAYER) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickNoteCategoryButton(
                            category = NoteCategory.INSIGHT,
                            onClick = { onStartNewNote(NoteCategory.INSIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickNoteCategoryButton(
                            category = NoteCategory.QUESTION,
                            onClick = { onStartNewNote(NoteCategory.QUESTION) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickNoteCategoryButton(
                            category = NoteCategory.SERMON,
                            onClick = { onStartNewNote(NoteCategory.SERMON) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Filter Bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.noteQueryFilter,
                            onValueChange = onSetQueryFilter,
                            placeholder = {
                                Text("Filter notes, e.g. \"Prayers in John\" or tag")
                            },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (uiState.noteQueryFilter.isNotEmpty()) {
                                    IconButton(onClick = { onSetQueryFilter("") }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear filter")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notes_filter_search_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = uiState.noteCategoryFilter == null,
                                    onClick = { onSetCategoryFilter(null) },
                                    label = { Text("All (${allNotes.size})") },
                                    modifier = Modifier.testTag("filter_cat_all")
                                )
                            }
                            items(NoteCategory.entries) { cat ->
                                val selected = uiState.noteCategoryFilter == cat
                                val accent = cat.accentColor()
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSetCategoryFilter(if (selected) null else cat)
                                    },
                                    label = { Text("${cat.emoji} ${cat.label}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accent.copy(alpha = 0.18f),
                                        selectedLabelColor = accent
                                    ),
                                    modifier = Modifier.testTag("filter_cat_${cat.name.lowercase()}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = uiState.noteBookFilterId != null,
                                onClick = { showBookFilterSheet = true },
                                leadingIcon = {
                                    Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text(activeBookFilterName?.let { "Book: $it" } ?: "Filter by Book")
                                },
                                modifier = Modifier.testTag("filter_by_book_btn")
                            )

                            if (uiState.noteCategoryFilter != null ||
                                uiState.noteBookFilterId != null ||
                                uiState.noteTagFilter != null ||
                                uiState.noteQueryFilter.isNotEmpty()
                            ) {
                                TextButton(onClick = onClearFilters) {
                                    Text("Reset")
                                }
                            }
                        }

                        if (allTags.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(allTags) { tag ->
                                    val selected = uiState.noteTagFilter.equals(tag, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSetTagFilter(if (selected) null else tag) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Tag, contentDescription = null, modifier = Modifier.size(14.dp))
                                        },
                                        label = { Text(tag) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Saved Notes List (with Read button on each note)
            if (filteredNotes.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (allNotes.isEmpty()) {
                                    "Ready for your first study note"
                                } else {
                                    "No notes match this filter"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (allNotes.isEmpty()) {
                                    "Tap Create New Notes for a blank page with verse import, or choose Prayer, Insight, Question, or Sermon above."
                                } else {
                                    "Try clearing your book, tag, or category filters to see all ${allNotes.size} saved notes."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "${filteredNotes.size} ${if (filteredNotes.size == 1) "Note" else "Notes"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                items(filteredNotes, key = { it.id }) { note ->
                    NoteListCard(
                        note = note,
                        onReadClick = { onOpenNoteDetail(note) }
                    )
                }
            }
        }
    }

    if (showBookFilterSheet) {
        BookFilterModalSheet(
            books = uiState.books,
            bookIdsWithNotes = bookIdsWithNotes,
            selectedBookId = uiState.noteBookFilterId,
            onSelectBook = { bId ->
                onSetBookFilter(bId)
                showBookFilterSheet = false
            },
            onDismiss = { showBookFilterSheet = false }
        )
    }
}

@Composable
private fun QuickNoteCategoryButton(
    category: NoteCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = category.accentColor()
    val bg = category.containerColor()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier
            .heightIn(min = 96.dp)
            .testTag("quick_note_btn_${category.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = category.emoji, fontSize = 20.sp)
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Text(
                text = category.promptHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteListCard(
    note: NoteEntity,
    onReadClick: () -> Unit
) {
    val cat = note.noteCategory()
    val accent = cat.accentColor()
    val dateStr = remember(note.updatedAt) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(note.updatedAt))
    }

    Surface(
        onClick = onReadClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .heightIn(min = 104.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = cat.containerColor()
                    ) {
                        Text(
                            text = "${cat.emoji} ${cat.label}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onReadClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("note_read_btn_${note.id}")
                        ) {
                            Text("Read", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (note.content.isNotBlank()) {
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    note.verseRefLabel()?.let { ref ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = ref,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    note.tagsList().forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NoteDetailScreen(
    note: NoteEntity,
    versePreview: com.example.data.BibleVerse?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenInBible: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val cat = note.noteCategory()
    val accent = cat.accentColor()
    val dateStr = remember(note.updatedAt) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(note.updatedAt))
    }
    var showClickToEditPopup by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(bottom = bottomBarPadding.calculateBottomPadding())
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "${cat.emoji} ${cat.label} (Read Only)",
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("note_detail_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Notes")
                }
            },
            actions = {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("note_detail_edit_btn")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", color = accent, fontWeight = FontWeight.Bold)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("note_detail_delete_btn")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Note")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = cat.containerColor()
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tapping title or content in read-only mode pops up "Click here to edit"
            Text(
                text = note.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showClickToEditPopup = true }
                    .testTag("read_only_title_area")
            )
            Text(
                text = "Updated $dateStr",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            note.verseRefLabel()?.let { ref ->
                Surface(
                    onClick = onOpenInBible,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ref,
                                style = MaterialTheme.typography.titleSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Open in Bible",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (versePreview != null) {
                            Text(
                                text = "KJV: ${versePreview.textKjv}",
                                fontFamily = ScriptureSerifFamily,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                            Text(
                                text = "Kiswahili (ULB): ${versePreview.textSw}",
                                fontFamily = ScriptureSerifFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (note.tagsList().isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    note.tagsList().forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = cat.containerColor()
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            Surface(
                onClick = { showClickToEditPopup = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp)
                    .testTag("read_only_content_area")
            ) {
                Text(
                    text = note.content.ifBlank { "No content written yet. Tap here to edit." },
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }

    if (showClickToEditPopup) {
        AlertDialog(
            onDismissRequest = { showClickToEditPopup = false },
            title = { Text("Read-Only Note") },
            text = {
                Text("This note is currently in read-only mode. Would you like to edit it?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClickToEditPopup = false
                        onEdit()
                    },
                    modifier = Modifier.testTag("popup_click_here_to_edit_btn")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Click here to edit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClickToEditPopup = false }) {
                    Text("Stay in Read Mode")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteEditorScreen(
    draft: NoteDraft,
    books: List<BibleBook>,
    booksById: Map<Int, BibleBook>,
    onSelectCategory: (NoteCategory) -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onVerseLinkChange: (Int?, Int?, Int?) -> Unit,
    onImportVerse: suspend (String, String, String, BibleTranslation?) -> String?,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    bottomBarPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val cat = draft.category
    val accent = cat.accentColor()
    var showImportVerseDialog by remember { mutableStateOf(false) }
    var showNoteOptionsSheet by remember { mutableStateOf(false) }

    val contentFocusRequester = remember { FocusRequester() }
    val tapInteractionSource = remember { MutableInteractionSource() }
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val effectiveBottomPadding = maxOf(bottomBarPadding.calculateBottomPadding(), imeBottom)
    val placeholderColor = Color(0xFF94A3B8)

    var verseQuery by remember(draft.bookId, draft.chapter, draft.verse) {
        val b = draft.bookId?.let { booksById[it] }
        mutableStateOf(
            if (b != null && draft.chapter != null) {
                if (draft.verse != null) "${b.nameEn} ${draft.chapter}:${draft.verse}" else "${b.nameEn} ${draft.chapter}"
            } else {
                ""
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(bottom = effectiveBottomPadding)
    ) {
        TopAppBar(
            title = {},
            navigationIcon = {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Cancel",
                        tint = InkPrimary
                    )
                }
            },
            actions = {
                TextButton(
                    onClick = { showImportVerseDialog = true },
                    modifier = Modifier.testTag("import_verse_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Import a Verse",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                IconButton(
                    onClick = { showNoteOptionsSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("note_options_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Note Category & Tags",
                        tint = Color(0xFF64748B)
                    )
                }

                TextButton(
                    onClick = onSave,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("note_editor_save_btn")
                ) {
                    Text(
                        text = "Save",
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PureWhite,
                scrolledContainerColor = PureWhite
            )
        )

        HorizontalDivider(color = CrispBorder.copy(alpha = 0.55f), thickness = 1.dp)

        // Plain, uncluttered white writing sheet
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .clickable(
                    interactionSource = tapInteractionSource,
                    indication = null
                ) {
                    contentFocusRequester.requestFocus()
                }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            BasicTextField(
                value = draft.title,
                onValueChange = onTitleChange,
                textStyle = TextStyle(
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                ),
                cursorBrush = SolidColor(InkPrimary),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (draft.title.isEmpty()) {
                            Text(
                                text = "Write the title",
                                fontSize = 24.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = placeholderColor
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_editor_title_input")
            )

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
            Spacer(Modifier.height(16.dp))

            BasicTextField(
                value = draft.content,
                onValueChange = onContentChange,
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    color = InkPrimary
                ),
                cursorBrush = SolidColor(InkPrimary),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (draft.content.isEmpty()) {
                            Text(
                                text = "Write your notes here...",
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                color = placeholderColor
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 460.dp)
                    .focusRequester(contentFocusRequester)
                    .testTag("note_editor_content_input")
            )
        }
    }

    if (showImportVerseDialog) {
        ImportVerseDialog(
            onImport = onImportVerse,
            onDismiss = { showImportVerseDialog = false }
        )
    }

    if (showNoteOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNoteOptionsSheet = false },
            containerColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Note Category & Tags",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoteCategory.entries.forEach { option ->
                        val selected = option == cat
                        val optAccent = option.accentColor()
                        Surface(
                            onClick = { onSelectCategory(option) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) optAccent else option.containerColor(),
                            border = BorderStroke(1.dp, optAccent),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_cat_${option.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(option.emoji, fontSize = 18.sp)
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else optAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = verseQuery,
                    onValueChange = { newText ->
                        verseQuery = newText
                        val parsed = BibleReferenceParser.parse(newText, books)
                        if (parsed != null) {
                            onVerseLinkChange(parsed.book.id, parsed.chapter, parsed.verse)
                        } else if (newText.isBlank()) {
                            onVerseLinkChange(null, null, null)
                        }
                    },
                    label = { Text("Link Book / Verse (e.g. John 3:16)") },
                    singleLine = true,
                    trailingIcon = {
                        if (verseQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                verseQuery = ""
                                onVerseLinkChange(null, null, null)
                            }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear verse")
                            }
                        }
                    },
                    supportingText = {
                        val linkedBook = draft.bookId?.let { booksById[it] }
                        if (linkedBook != null) {
                            val ref = if (draft.chapter != null && draft.verse != null) {
                                "${linkedBook.nameEn} ${draft.chapter}:${draft.verse}"
                            } else if (draft.chapter != null) {
                                "${linkedBook.nameEn} ${draft.chapter}"
                            } else {
                                linkedBook.nameEn
                            }
                            Text("Linked to: $ref", color = accent)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_editor_verse_input")
                )

                OutlinedTextField(
                    value = draft.tagsCsv,
                    onValueChange = onTagsChange,
                    label = { Text("Tags (comma separated, e.g. faith, sunday)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_editor_tags_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("faith", "grace", "family", "sunday", "healing", "peace")) { quickTag ->
                        Surface(
                            onClick = {
                                val existing = draft.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                if (existing.none { it.equals(quickTag, ignoreCase = true) }) {
                                    val next = (existing + quickTag).joinToString(", ")
                                    onTagsChange(next)
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "+ $quickTag",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportVerseDialog(
    onImport: suspend (String, String, String, BibleTranslation?) -> String?,
    onDismiss: () -> Unit
) {
    var bookName by remember { mutableStateOf("") }
    var chapterText by remember { mutableStateOf("") }
    var verseText by remember { mutableStateOf("") }
    var selectedTrans by remember { mutableStateOf<BibleTranslation?>(BibleTranslation.KJV) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import a Verse") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter book name, chapter, and verse to paste it at the end of your note.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = bookName,
                    onValueChange = {
                        bookName = it
                        errorMsg = null
                    },
                    label = { Text("Book Name (e.g. John, Yohana)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_verse_book_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chapterText,
                        onValueChange = { txt ->
                            chapterText = txt.filter { it.isDigit() }
                            errorMsg = null
                        },
                        label = { Text("Chapter") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_verse_chapter_input")
                    )
                    OutlinedTextField(
                        value = verseText,
                        onValueChange = { txt ->
                            verseText = txt.filter { it.isDigit() }
                            errorMsg = null
                        },
                        label = { Text("Verse") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_verse_number_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedTrans == BibleTranslation.KJV,
                        onClick = { selectedTrans = BibleTranslation.KJV },
                        label = { Text("KJV") }
                    )
                    FilterChip(
                        selected = selectedTrans == BibleTranslation.SWULB,
                        onClick = { selectedTrans = BibleTranslation.SWULB },
                        label = { Text("Kiswahili") }
                    )
                    FilterChip(
                        selected = selectedTrans == BibleTranslation.BSB,
                        onClick = { selectedTrans = BibleTranslation.BSB },
                        label = { Text("BSB") }
                    )
                    FilterChip(
                        selected = selectedTrans == null,
                        onClick = { selectedTrans = null },
                        label = { Text("KJV+SW") }
                    )
                }
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val err = onImport(bookName, chapterText, verseText, selectedTrans)
                        if (err == null) {
                            onDismiss()
                        } else {
                            errorMsg = err
                        }
                    }
                },
                modifier = Modifier.testTag("import_verse_confirm_btn")
            ) {
                Text("Import & Paste")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookFilterModalSheet(
    books: List<BibleBook>,
    bookIdsWithNotes: Set<Int>,
    selectedBookId: Int?,
    onSelectBook: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(books, search, bookIdsWithNotes) {
        val q = search.trim().lowercase()
        books.filter {
            q.isEmpty() || it.nameEn.lowercase().contains(q) || it.nameSw.lowercase().contains(q)
        }.sortedByDescending { bookIdsWithNotes.contains(it.id) }
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 520.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Filter Notes by Book", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search book (e.g. John, Yohana, Romans)...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = { onSelectBook(null) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("All Books")
                    }
                }
                items(filtered, key = { it.id }) { book ->
                    val hasNotes = bookIdsWithNotes.contains(book.id)
                    val isSelected = selectedBookId == book.id
                    Surface(
                        onClick = { onSelectBook(book.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            hasNotes -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${book.nameEn} • ${book.nameSw}", style = MaterialTheme.typography.bodyMedium)
                            if (hasNotes) {
                                Text(
                                    text = "Has notes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
