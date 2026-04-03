package com.example.notesapp.ui.screens

import com.example.notesapp.data.model.Note

/**
 * События (интенты) от UI к ViewModel
 * Представляют действия пользователя
 */
sealed class NotesEvent {
    // Загрузка данных
    object LoadNotes : NotesEvent()

    // Обновление списка
    object RefreshNotes : NotesEvent()

    // Добавление заметки
    data class AddNote(val title: String, val content: String) : NotesEvent()

    // Удаление заметки
    data class DeleteNote(val note: Note) : NotesEvent()

    // Обновление заметки
    data class UpdateNote(val note: Note) : NotesEvent()

    // Открыть диалог добавления
    object ShowAddDialog : NotesEvent()

    // Закрыть диалог добавления
    object HideAddDialog : NotesEvent()

    // Изменение заголовка в диалоге
    data class UpdateNewNoteTitle(val title: String) : NotesEvent()

    // Изменение содержимого в диалоге
    data class UpdateNewNoteContent(val content: String) : NotesEvent()

    // Очистить ошибку
    object ClearError : NotesEvent()

    // Повторить загрузку при ошибке
    object RetryLoad : NotesEvent()
}