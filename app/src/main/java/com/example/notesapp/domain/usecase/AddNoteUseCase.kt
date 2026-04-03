package com.example.notesapp.domain.usecase

import com.example.notesapp.data.model.Note
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddNoteUseCase @Inject constructor(
    private val repository: NotesRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(title: String, content: String): Result<Note> {
        return withContext(ioDispatcher) {
            try {
                if (title.isBlank()) {
                    return@withContext Result.failure(IllegalArgumentException("Заголовок не может быть пустым"))
                }
                if (content.isBlank()) {
                    return@withContext Result.failure(IllegalArgumentException("Содержимое не может быть пустым"))
                }

                val note = Note(
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis(),
                    isSynced = false
                )

                repository.insertNote(note)
                Result.success(note)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}