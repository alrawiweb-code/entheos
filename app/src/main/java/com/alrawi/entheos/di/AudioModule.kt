package com.alrawi.entheos.di

import android.content.Context
import com.alrawi.entheos.audio.MeditationAudioManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AudioModule {

    @Provides
    @Singleton
    fun provideMeditationAudioManager(
        @ApplicationContext context: Context
    ): MeditationAudioManager {
        return MeditationAudioManager(context)
    }
}
