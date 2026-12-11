package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Note
import com.example.data.NoteDatabase
import com.example.data.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository

    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory

    val categories = listOf("الكل", "عام", "شغل", "شخصي", "أفكار")

    @OptIn(ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<Note>> = combine(_searchQuery, _selectedCategory) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        if (query.isNotBlank()) {
            repository.searchNotes(query)
        } else if (category != "الكل") {
            repository.getNotesByCategory(category)
        } else {
            repository.allNotes
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addNote(title: String, content: String, category: String, colorIndex: Int) {
        viewModelScope.launch {
            repository.insertNote(
                Note(
                    title = title.ifBlank { "ملاحظة بدون عنوان" },
                    content = content,
                    category = category,
                    colorIndex = colorIndex,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateNote(note: Note, title: String, content: String, category: String, colorIndex: Int) {
        viewModelScope.launch {
            repository.updateNote(
                note.copy(
                    title = title.ifBlank { "ملاحظة بدون عنوان" },
                    content = content,
                    category = category,
                    colorIndex = colorIndex,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }
}
