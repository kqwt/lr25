package com.example.notesapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.model.Note
import com.example.notesapp.domain.usecase.AddNoteUseCase
import com.example.notesapp.domain.usecase.DeleteNoteUseCase
import com.example.notesapp.domain.usecase.GetAllNotesUseCase
import com.example.notesapp.di.IoDispatcher
import com.example.notesapp.di.MainDispatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана заметок
 * Реализует MVVM паттерн:
 * - Управляет состоянием (UiState)
 * - Обрабатывает события от UI (NotesEvent)
 * - Использует UseCase для бизнес-логики
 */
@HiltViewModel
class NotesViewModel @Inject constructor(
    private val getAllNotesUseCase: GetAllNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher
) : ViewModel() {

    // Состояние экрана - единый источник правды для UI
    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        // При создании ViewModel загружаем заметки
        loadNotes()
    }

    /**
     * Обработка событий от UI
     * Все действия пользователя проходят через этот метод
     */
    fun onEvent(event: NotesEvent) {
        when (event) {
            is NotesEvent.LoadNotes -> loadNotes()
            is NotesEvent.RefreshNotes -> refreshNotes()
            is NotesEvent.AddNote -> addNote(event.title, event.content)
            is NotesEvent.DeleteNote -> deleteNote(event.note)
            is NotesEvent.UpdateNote -> updateNote(event.note)
            is NotesEvent.ShowAddDialog -> showAddDialog()
            is NotesEvent.HideAddDialog -> hideAddDialog()
            is NotesEvent.UpdateNewNoteTitle -> updateNewNoteTitle(event.title)
            is NotesEvent.UpdateNewNoteContent -> updateNewNoteContent(event.content)
            is NotesEvent.ClearError -> clearError()
            is NotesEvent.RetryLoad -> retryLoad()
        }
    }

    // ============== Приватные методы ==============

    /**
     * Загрузка заметок из репозитория
     */
    private fun loadNotes() {
        viewModelScope.launch(mainDispatcher) {
            // Обновляем состояние: начинаем загрузку
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    error = null
                )
            }

            getAllNotesUseCase()
                .catch { exception ->
                    // Обработка ошибки
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            error = exception.message ?: "Неизвестная ошибка при загрузке"
                        )
                    }
                }
                .collect { notesList ->
                    // Успешная загрузка
                    _uiState.update { currentState ->
                        currentState.copy(
                            notes = notesList,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    /**
     * Принудительное обновление заметок
     */
    private fun refreshNotes() {
        loadNotes()
    }

    /**
     * Добавление новой заметки
     */
    private fun addNote(title: String, content: String) {
        viewModelScope.launch(mainDispatcher) {
            // Показываем загрузку
            _uiState.update { currentState ->
                currentState.copy(isLoading = true)
            }

            val result = addNoteUseCase(title, content)

            result.onSuccess { note ->
                // Успешное добавление
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        isAddDialogVisible = false,
                        newNoteTitle = "",
                        newNoteContent = ""
                    )
                }
                // Перезагружаем список
                loadNotes()
            }.onFailure { exception ->
                // Ошибка при добавлении
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка при добавлении заметки"
                    )
                }
            }
        }
    }

    /**
     * Удаление заметки
     */
    private fun deleteNote(note: Note) {
        viewModelScope.launch(mainDispatcher) {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true)
            }

            val result = deleteNoteUseCase(note)

            result.onSuccess {
                _uiState.update { currentState ->
                    currentState.copy(isLoading = false)
                }
                loadNotes()
            }.onFailure { exception ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка при удалении заметки"
                    )
                }
            }
        }
    }

    /**
     * Обновление заметки
     */
    private fun updateNote(note: Note) {
        // TODO: Реализовать обновление заметки (можно добавить UpdateNoteUseCase)
        // Пока просто перезагружаем список
        loadNotes()
    }

    /**
     * Показать диалог добавления заметки
     */
    private fun showAddDialog() {
        _uiState.update { currentState ->
            currentState.copy(
                isAddDialogVisible = true,
                newNoteTitle = "",
                newNoteContent = ""
            )
        }
    }

    /**
     * Закрыть диалог добавления заметки
     */
    private fun hideAddDialog() {
        _uiState.update { currentState ->
            currentState.copy(
                isAddDialogVisible = false,
                newNoteTitle = "",
                newNoteContent = ""
            )
        }
    }

    /**
     * Обновить заголовок новой заметки в диалоге
     */
    private fun updateNewNoteTitle(title: String) {
        _uiState.update { currentState ->
            currentState.copy(newNoteTitle = title)
        }
    }

    /**
     * Обновить содержимое новой заметки в диалоге
     */
    private fun updateNewNoteContent(content: String) {
        _uiState.update { currentState ->
            currentState.copy(newNoteContent = content)
        }
    }

    /**
     * Очистить сообщение об ошибке
     */
    private fun clearError() {
        _uiState.update { currentState ->
            currentState.copy(error = null)
        }
    }

    /**
     * Повторить загрузку при ошибке
     */
    private fun retryLoad() {
        loadNotes()
    }
}