package com.example.notesapp.usecase

import app.cash.turbine.test
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.domain.usecase.GetAllNotesUseCase
import com.example.notesapp.fake.FakeNotesDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAllNotesUseCaseTest {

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
        GetAllNotesUseCase(
            repository,
            Dispatchers.Unconfined
        )

    @Test
    fun getNotes_returnsList() = runTest {

        fakeLocal.insertNote(
            com.example.notesapp.data.model.Note(
                title = "t",
                content = "c"
            )
        )

        useCase().test {

            val list =
                awaitItem()

            assertEquals(1, list.size)

        }

    }

}