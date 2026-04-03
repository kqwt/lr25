package com.example.notesapp.fake

import com.example.notesapp.data.NotesDataSource
import com.example.notesapp.data.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNotesDataSource : NotesDataSource {

    private val notes = mutableListOf<Note>()

    private val flow = MutableStateFlow<List<Note>>(emptyList())

    override fun getAllNotes(): Flow<List<Note>> = flow

    override suspend fun insertNote(note: Note) {

        notes.add(note.copy(id = notes.size + 1))

        flow.value = notes.toList()

    }

    override suspend fun updateNote(note: Note) {

        val index =
            notes.indexOfFirst { it.id == note.id }

        if (index != -1) {

            notes[index] = note

            flow.value = notes.toList()

        }

    }

    override suspend fun deleteNote(note: Note) {

        notes.removeAll { it.id == note.id }

        flow.value = notes.toList()

    }

    override suspend fun getNoteById(id: Int): Note? {

        return notes.find { it.id == id }

    }

}