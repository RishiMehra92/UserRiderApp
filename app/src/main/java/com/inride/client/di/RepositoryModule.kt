package com.inride.client.di

import com.inride.client.data.remote.ApiServiceNew
import com.inride.client.data.repository.ChooseLoginRepository
import com.inride.client.data.repository.LoginMobileRepository
import com.inride.client.data.repository.OTPConfirmRepository
import com.inride.client.data.repository.SignupRepository
import com.inride.client.data.repository.SplashRepositoryNew
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing repository instances.
 * Only new repositories are provided here.
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideSplashRepository(apiServiceNew: ApiServiceNew): SplashRepositoryNew {
        return SplashRepositoryNew(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideChooseLoginRepository(apiServiceNew: ApiServiceNew): ChooseLoginRepository {
        return ChooseLoginRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideLoginMobileRepository(apiServiceNew: ApiServiceNew): LoginMobileRepository {
        return LoginMobileRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideOTPConfirmRepository(apiServiceNew: ApiServiceNew): OTPConfirmRepository {
        return OTPConfirmRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideSignupRepository(apiServiceNew: ApiServiceNew): SignupRepository {
        return SignupRepository(apiServiceNew)
    }
}
