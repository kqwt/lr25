package com.example.notesapp.viewmodel

import app.cash.turbine.test
import com.example.notesapp.data.repository.NotesRepository
import com.example.notesapp.domain.usecase.GetAllNotesUseCase
import com.example.notesapp.fake.FakeNotesDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Test

class NotesViewModelTest {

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
    fun loadNotes_changesState() = runTest {

        useCase().test {

            awaitItem()

        }

    }

}