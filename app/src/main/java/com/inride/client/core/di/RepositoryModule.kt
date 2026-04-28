package com.inride.client.core.di

import android.content.Context
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.data.repository.AccountRepository
import com.inride.client.data.repository.AddPlaceRepository
import com.inride.client.data.repository.ChangeLanguageRepository
import com.inride.client.data.repository.EditAccountRepository
import com.inride.client.data.repository.EnterPromocodeRepository
import com.inride.client.data.repository.HomeRepository
import com.inride.client.data.repository.SavedLocationRepository
import com.inride.client.data.repository.ChooseLoginRepository
import com.inride.client.data.repository.LoginMobileRepository
import com.inride.client.data.repository.OTPConfirmRepository
import com.inride.client.data.repository.PlacePickerRepository
import com.inride.client.data.repository.SignupRepository
import com.inride.client.data.repository.SplashRepositoryNew
import com.inride.client.data.repository.StartBidRepository
import com.inride.client.data.repository.ChangeLocationRepository
import com.inride.client.data.repository.RideHistoryRepository
import com.inride.client.data.repository.RideIssueSupportRepository
import com.inride.client.data.repository.ScheduleRepository
import com.inride.client.data.repository.SupportChatRepository
import com.inride.client.data.repository.VerifyEmailRepository
import com.inride.client.data.repository.RatingRepository
import com.inride.client.data.repository.SavedPlaceSearchRepository
import com.inride.client.data.repository.WalletRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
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
    fun provideSplashRepository(apiServiceNew: ApiInterface): SplashRepositoryNew {
        return SplashRepositoryNew(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideChooseLoginRepository(apiServiceNew: ApiInterface): ChooseLoginRepository {
        return ChooseLoginRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideLoginMobileRepository(apiServiceNew: ApiInterface): LoginMobileRepository {
        return LoginMobileRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideOTPConfirmRepository(apiServiceNew: ApiInterface): OTPConfirmRepository {
        return OTPConfirmRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideSignupRepository(apiServiceNew: ApiInterface): SignupRepository {
        return SignupRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideVerifyEmailRepository(apiServiceNew: ApiInterface): VerifyEmailRepository {
        return VerifyEmailRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideAccountRepository(apiServiceNew: ApiInterface): AccountRepository {
        return AccountRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideChangeLanguageRepository(apiServiceNew: ApiInterface): ChangeLanguageRepository {
        return ChangeLanguageRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideEditAccountRepository(apiServiceNew: ApiInterface): EditAccountRepository {
        return EditAccountRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideEnterPromocodeRepository(apiServiceNew: ApiInterface): EnterPromocodeRepository {
        return EnterPromocodeRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideAddPlaceRepository(apiServiceNew: ApiInterface): AddPlaceRepository {
        return AddPlaceRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideSavedLocationRepository(
        @ApplicationContext appContext: Context,
        apiServiceNew: ApiInterface
    ): SavedLocationRepository {
        return SavedLocationRepository(appContext, apiServiceNew)
    }

    @Provides
    @Singleton
    fun providePlacePickerRepository(
        apiServiceNew: ApiInterface,
        openStreetApiService: OpenStreetApiService
    ): PlacePickerRepository {
        return PlacePickerRepository(apiServiceNew, openStreetApiService)
    }

    @Provides
    @Singleton
    fun provideHomeRepository(
        @ApplicationContext appContext: Context,
        apiServiceNew: ApiInterface,
        openStreetApiService: OpenStreetApiService,
        googleMapsApiService: GoogleMapsApiService,
        polylineApiService: PolylineApiService
    ): HomeRepository {
        return HomeRepository(
            appContext,
            apiServiceNew,
            openStreetApiService,
            googleMapsApiService,
            polylineApiService
        )
    }

    @Provides
    @Singleton
    fun provideSupportChatRepository(
        apiServiceNew: ApiInterface
    ): SupportChatRepository {
        return SupportChatRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideStartBidRepository(
        apiServiceNew: ApiInterface,
        openStreetApiService: OpenStreetApiService,
        polylineApiService: PolylineApiService
    ): StartBidRepository {
        return StartBidRepository(apiServiceNew, openStreetApiService, polylineApiService)
    }

    @Provides
    @Singleton
    fun provideChangeLocationRepository(
        @ApplicationContext appContext: Context,
        apiServiceNew: ApiInterface,
        googleMapsApiService: GoogleMapsApiService,
        openStreetApiService: OpenStreetApiService
    ): ChangeLocationRepository {
        return ChangeLocationRepository(
            appContext,
            apiServiceNew,
            googleMapsApiService,
            openStreetApiService
        )
    }

    @Provides
    @Singleton
    fun provideRideHistoryRepository(
        apiServiceNew: ApiInterface
    ): RideHistoryRepository {
        return RideHistoryRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideRideIssueSupportRepository(
        apiServiceNew: ApiInterface
    ): RideIssueSupportRepository {
        return RideIssueSupportRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideScheduleRepository(
        @ApplicationContext appContext: Context,
        apiServiceNew: ApiInterface,
        openStreetApiService: OpenStreetApiService,
        googleMapsApiService: GoogleMapsApiService,
        polylineApiService: PolylineApiService
    ): ScheduleRepository {
        return ScheduleRepository(
            appContext,
            apiServiceNew,
            openStreetApiService,
            googleMapsApiService,
            polylineApiService
        )
    }

    @Provides
    @Singleton
    fun provideWalletRepository(
        apiServiceNew: ApiInterface
    ): WalletRepository {
        return WalletRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideRatingRepository(
        apiServiceNew: ApiInterface,
        @ApplicationContext appContext: Context
    ): RatingRepository {
        return RatingRepository(apiServiceNew, appContext)
    }

    @Provides
    @Singleton
    fun provideSavedPlaceSearchRepository(
        apiServiceNew: ApiInterface,
        googleMapsApiService: GoogleMapsApiService
    ): SavedPlaceSearchRepository {
        return SavedPlaceSearchRepository(apiServiceNew, googleMapsApiService)
    }
}
