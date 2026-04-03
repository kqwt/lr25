package com.example.notesapp.ui.screens

import com.example.notesapp.data.model.Note  // ← ПРАВИЛЬНЫЙ ИМПОРТ

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAddDialogVisible: Boolean = false,
    val newNoteTitle: String = "",
    val newNoteContent: String = ""
) {
    val hasNotes: Boolean = notes.isNotEmpty()
    val isEmpty: Boolean = notes.isEmpty() && !isLoading
    val hasError: Boolean = error != null
}