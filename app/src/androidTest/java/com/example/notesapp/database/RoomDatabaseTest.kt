package com.example.notesapp.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.notesapp.data.database.AppDatabase
import com.example.notesapp.data.model.Note
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RoomDatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {

        db =
            Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase::class.java
            ).allowMainThreadQueries().build()

    }

    @After
    fun close() {

        db.close()

    }

    @Test
    fun insertAndReadNote() = runBlocking {

        val note =
            Note(
                title = "title",
                content = "content"
            )

        db.noteDao().insertNote(note)

        val notes =
            db.noteDao().getAllNotes()

        notes.collect {

            assertEquals(1, it.size)

        }

    }

}