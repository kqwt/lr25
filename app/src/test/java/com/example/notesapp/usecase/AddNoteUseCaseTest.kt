package com.example.notesapp.usecase

import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.domain.usecase.AddNoteUseCase
import com.example.notesapp.fake.FakeNotesDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class AddNoteUseCaseTest {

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
        AddNoteUseCase(
            repository,
            Dispatchers.Unconfined
        )

    @Test
    fun addNote_success() = runTest {

        val result =
            useCase(
                "title",
                "content"
            )

        assertTrue(result.isSuccess)

    }

    @Test
    fun addNote_emptyTitle_returnsError() = runTest {

        val result =
            useCase(
                "",
                "content"
            )

        assertTrue(result.isFailure)

    }

}