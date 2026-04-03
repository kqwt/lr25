package com.example.notesapp.data.repository

import com.example.notesapp.data.NotesDataSource
import com.example.notesapp.data.model.Note
import com.example.notesapp.di.IoDispatcher
import com.example.notesapp.di.LocalDataSource
import com.example.notesapp.di.RemoteDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepository @Inject constructor(
    @LocalDataSource private val localDataSource: NotesDataSource,
    @RemoteDataSource private val remoteDataSource: NotesDataSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    fun getAllNotes(): Flow<List<Note>> {
        return localDataSource.getAllNotes()
            .map { localNotes ->
                if (localNotes.isEmpty()) {
                    syncNotesFromRemote()
                }
                localNotes
            }
            .catch { e ->
                println("Error loading notes: ${e.message}")
                emit(emptyList())
            }
            .flowOn(ioDispatcher)
    }

    suspend fun insertNote(note: Note) {
        withContext(ioDispatcher) {
            try {
                localDataSource.insertNote(note)
                try {
                    remoteDataSource.insertNote(note)
                    val syncedNote = note.copy(isSynced = true)
                    localDataSource.updateNote(syncedNote)
                } catch (e: Exception) {
                    println("Failed to sync note: ${e.message}")
                }
            } catch (e: Exception) {
                println("Failed to insert note locally: ${e.message}")
                throw e
            }
        }
    }

    suspend fun updateNote(note: Note) {
        withContext(ioDispatcher) {
            try {
                localDataSource.updateNote(note)
                try {
                    remoteDataSource.updateNote(note)
                    val syncedNote = note.copy(isSynced = true)
                    localDataSource.updateNote(syncedNote)
                } catch (e: Exception) {
                    println("Failed to sync update: ${e.message}")
                }
            } catch (e: Exception) {
                println("Failed to update note locally: ${e.message}")
                throw e
            }
        }
    }

    suspend fun deleteNote(note: Note) {
        withContext(ioDispatcher) {
            try {
                localDataSource.deleteNote(note)
                try {
                    remoteDataSource.deleteNote(note)
                } catch (e: Exception) {
                    println("Failed to sync delete: ${e.message}")
                }
            } catch (e: Exception) {
                println("Failed to delete note locally: ${e.message}")
                throw e
            }
        }
    }

    suspend fun getNoteById(id: Int): Note? {
        return withContext(ioDispatcher) {
            try {
                localDataSource.getNoteById(id)
            } catch (e: Exception) {
                println("Failed to get note by id: ${e.message}")
                null
            }
        }
    }

    private suspend fun syncNotesFromRemote() {
        try {
            remoteDataSource.getAllNotes().collect { remoteNotes ->
                remoteNotes.forEach { note ->
                    localDataSource.insertNote(note)
                }
            }
        } catch (e: Exception) {
            println("Failed to sync from remote: ${e.message}")
        }
    }
}