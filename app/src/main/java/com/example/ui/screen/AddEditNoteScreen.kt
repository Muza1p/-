package com.example.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Note
import com.example.ui.theme.NoteCardColors
import com.example.ui.theme.NoteCardDarkColors
import com.example.ui.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditNoteScreen(
    viewModel: NoteViewModel,
    noteId: Long?,
    onNavigateBack: () -> Unit
) {
    val categories = viewModel.categories.filter { it != "الكل" }

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "عام") }
    var colorIndex by remember { mutableStateOf(0) }
    var existingNote by remember { mutableStateOf<Note?>(null) }

    val isDark = isSystemInDarkTheme()
    val colorList = if (isDark) NoteCardDarkColors else NoteCardColors

    // Load existing note if editing
    LaunchedEffect(noteId) {
        if (noteId != null && noteId > 0L) {
            val note = viewModel.notes.value.find { it.id == noteId }
            if (note != null) {
                existingNote = note
                title = note.title
                content = note.content
                category = note.category
                colorIndex = note.colorIndex
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteId == null || noteId == 0L) "إضافة ملاحظة" else "تعديل الملاحظة") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (noteId == null || noteId == 0L) {
                                viewModel.addNote(title, content, category, colorIndex)
                            } else {
                                existingNote?.let {
                                    viewModel.updateNote(it, title, content, category, colorIndex)
                                }
                            }
                            onNavigateBack()
                        },
                        modifier = Modifier.testTag("save_note_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "حفظ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Color Picker
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(colorList) { index, color ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (colorIndex == index) 3.dp else 1.dp,
                                color = if (colorIndex == index) MaterialTheme.colorScheme.primary else Color.LightGray,
                                shape = CircleShape
                            )
                            .clickable { colorIndex = index }
                            .testTag("color_option_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorIndex == index) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "محدد",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Category Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories.size) { index ->
                    val cat = categories[index]
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("edit_category_chip_$cat")
                    )
                }
            }

            // Title TextField
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("العنوان") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input"),
                shape = RoundedCornerShape(12.dp)
            )

            // Content TextField
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("محتوى الملاحظة...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("note_content_input"),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}
