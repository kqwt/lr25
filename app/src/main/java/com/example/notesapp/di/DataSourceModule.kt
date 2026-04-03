package com.example.notesapp.di

import com.example.notesapp.data.NotesDataSource
import com.example.notesapp.data.datasource.LocalNotesDataSource
import com.example.notesapp.data.datasource.RemoteNotesDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    @LocalDataSource
    abstract fun bindLocalDataSource(localDataSource: LocalNotesDataSource): NotesDataSource

    @Binds
    @Singleton
    @RemoteDataSource
    abstract fun bindRemoteDataSource(remoteDataSource: RemoteNotesDataSource): NotesDataSource
}