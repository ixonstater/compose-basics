package com.example.learningcompose

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.learningcompose.message.dao.MessageDao
import com.example.learningcompose.message.entities.Message
import com.example.learningcompose.timedisplay.TimeDataClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppDatabaseModule {
    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext app: Context
    ) = Room.databaseBuilder(
        app,
        AppDatabase::class.java,
        "app_database"
    ).build()

    @Singleton
    @Provides
    fun provideMessageDao(db: AppDatabase) = db.messageDao()

    @Singleton
    @Provides
    fun provideTimeDataClient() = TimeDataClient()
}


@Database(entities = [Message::class], version = 1)
abstract class AppDatabase: RoomDatabase() {
    abstract fun messageDao(): MessageDao
}