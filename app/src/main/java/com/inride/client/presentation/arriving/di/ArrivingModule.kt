package com.inride.client.presentation.arriving.di

import android.content.Context
import com.inride.client.presentation.arriving.repository.ArrivingDriverRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ArrivingModule {

    @Provides
    @Singleton
    fun provideArrivingDriverRepository(
        @ApplicationContext context: Context
    ): ArrivingDriverRepository {
        return ArrivingDriverRepository(context)
    }
}
