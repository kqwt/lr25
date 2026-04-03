package com.example.notesapp.repository

import app.cash.turbine.test
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.fake.FakeNotesDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesRepositoryTest {

    private val local =
        FakeNotesDataSource()

    private val remote =
        FakeNotesDataSource()

    private val repository =
        NotesRepository(
            local,
            remote,
            Dispatchers.Unconfined
        )

    @Test
    fun insertNote_noteAppearsInFlow() = runTest {

        repository.insertNote(
            com.example.notesapp.data.model.Note(
                title = "title",
                content = "content"
            )
        )

        repository.getAllNotes().test {

            val notes =
                awaitItem()

            assertEquals(1, notes.size)

        }

    }

}