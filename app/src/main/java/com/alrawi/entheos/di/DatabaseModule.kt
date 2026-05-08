package com.alrawi.entheos.di

import android.content.Context
import androidx.room.Room
import com.alrawi.entheos.data.JournalDao
import com.alrawi.entheos.data.JournalDatabase
import com.alrawi.entheos.data.SessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JournalDatabase {
        return Room.databaseBuilder(
            context,
            JournalDatabase::class.java,
            "entheos_journal"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideJournalDao(database: JournalDatabase): JournalDao {
        return database.journalDao()
    }

    @Provides
    fun provideSessionDao(database: JournalDatabase): SessionDao {
        return database.sessionDao()
    }
}
