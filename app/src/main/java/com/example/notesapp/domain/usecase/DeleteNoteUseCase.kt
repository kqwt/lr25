package com.example.notesapp.domain.usecase

import com.example.notesapp.data.model.Note
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeleteNoteUseCase @Inject constructor(
    private val repository: NotesRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(note: Note): Result<Unit> {
        return withContext(ioDispatcher) {
            try {
                if (note.id <= 0) {
                    return@withContext Result.failure(IllegalArgumentException("Неверный ID заметки"))
                }
                repository.deleteNote(note)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}