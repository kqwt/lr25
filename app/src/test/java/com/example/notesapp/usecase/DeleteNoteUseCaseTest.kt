package com.example.notesapp.usecase

import com.example.notesapp.data.model.Note
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.domain.usecase.DeleteNoteUseCase
import com.example.notesapp.fake.FakeNotesDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteNoteUseCaseTest {

    private val fakeLocal =
        FakeNotesDataSource()

    private val fakeRemote =
        FakeNotesDataSource()

    private val repository =
        NotesRepository(
            fakeLocal,
            fakeRemote,
            Dispatchers.Unconfined
        )

    private val useCase =
        DeleteNoteUseCase(
            repository,
            Dispatchers.Unconfined
        )

    @Test
    fun deleteNote_success() = runTest {

        val note =
            Note(
                id = 1,
                title = "title",
                content = "content"
            )

        fakeLocal.insertNote(note)

        val result =
            useCase(note)

        assertTrue(result.isSuccess)

    }

}