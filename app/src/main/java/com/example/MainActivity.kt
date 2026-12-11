package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screen.AddEditNoteScreen
import com.example.ui.screen.NotesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.NoteViewModel

sealed class Screen {
    object Home : Screen()
    data class AddEdit(val noteId: Long?) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: NoteViewModel = viewModel()
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

                when (val screen = currentScreen) {
                    is Screen.Home -> {
                        NotesScreen(
                            viewModel = viewModel,
                            onAddNoteClick = { currentScreen = Screen.AddEdit(null) },
                            onEditNoteClick = { noteId -> currentScreen = Screen.AddEdit(noteId) }
                        )
                    }
                    is Screen.AddEdit -> {
                        BackHandler {
                            currentScreen = Screen.Home
                        }
                        AddEditNoteScreen(
                            viewModel = viewModel,
                            noteId = screen.noteId,
                            onNavigateBack = { currentScreen = Screen.Home }
                        )
                    }
                }
            }
        }
    }
}
