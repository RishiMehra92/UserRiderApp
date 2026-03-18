package com.inride.client.core.di

import com.inride.client.data.remote.ApiServiceNew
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

    @Provides
    @Singleton
    fun provideVerifyEmailRepository(apiServiceNew: ApiServiceNew): VerifyEmailRepository {
        return VerifyEmailRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideAccountRepository(apiServiceNew: ApiServiceNew): AccountRepository {
        return AccountRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideChangeLanguageRepository(apiServiceNew: ApiServiceNew): ChangeLanguageRepository {
        return ChangeLanguageRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideEditAccountRepository(apiServiceNew: ApiServiceNew): EditAccountRepository {
        return EditAccountRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideEnterPromocodeRepository(apiServiceNew: ApiServiceNew): EnterPromocodeRepository {
        return EnterPromocodeRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideAddPlaceRepository(apiServiceNew: ApiServiceNew): AddPlaceRepository {
        return AddPlaceRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideSavedLocationRepository(apiServiceNew: ApiServiceNew): SavedLocationRepository {
        return SavedLocationRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun providePlacePickerRepository(
        apiServiceNew: ApiServiceNew,
        openStreetApiService: OpenStreetApiService
    ): PlacePickerRepository {
        return PlacePickerRepository(apiServiceNew, openStreetApiService)
    }

    @Provides
    @Singleton
    fun provideHomeRepository(
        apiServiceNew: ApiServiceNew,
        openStreetApiService: OpenStreetApiService,
        googleMapsApiService: GoogleMapsApiService,
        polylineApiService: PolylineApiService
    ): HomeRepository {
        return HomeRepository(apiServiceNew, openStreetApiService, googleMapsApiService, polylineApiService)
    }

    @Provides
    @Singleton
    fun provideSupportChatRepository(
        apiServiceNew: ApiServiceNew
    ): SupportChatRepository {
        return SupportChatRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideStartBidRepository(
        apiServiceNew: ApiServiceNew,
        openStreetApiService: OpenStreetApiService,
        polylineApiService: PolylineApiService
    ): StartBidRepository {
        return StartBidRepository(apiServiceNew, openStreetApiService, polylineApiService)
    }

    @Provides
    @Singleton
    fun provideChangeLocationRepository(
        apiServiceNew: ApiServiceNew,
        googleMapsApiService: GoogleMapsApiService,
        openStreetApiService: OpenStreetApiService
    ): ChangeLocationRepository {
        return ChangeLocationRepository(apiServiceNew, googleMapsApiService, openStreetApiService)
    }

    @Provides
    @Singleton
    fun provideRideHistoryRepository(
        apiServiceNew: ApiServiceNew
    ): RideHistoryRepository {
        return RideHistoryRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideRideIssueSupportRepository(
        apiServiceNew: ApiServiceNew
    ): RideIssueSupportRepository {
        return RideIssueSupportRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideScheduleRepository(
        apiServiceNew: ApiServiceNew,
        openStreetApiService: OpenStreetApiService,
        googleMapsApiService: GoogleMapsApiService,
        polylineApiService: PolylineApiService
    ): ScheduleRepository {
        return ScheduleRepository(apiServiceNew, openStreetApiService, googleMapsApiService, polylineApiService)
    }

    @Provides
    @Singleton
    fun provideWalletRepository(
        apiServiceNew: ApiServiceNew
    ): WalletRepository {
        return WalletRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideRatingRepository(
        apiServiceNew: ApiServiceNew
    ): RatingRepository {
        return RatingRepository(apiServiceNew)
    }

    @Provides
    @Singleton
    fun provideSavedPlaceSearchRepository(
        apiServiceNew: ApiServiceNew,
        googleMapsApiService: GoogleMapsApiService
    ): SavedPlaceSearchRepository {
        return SavedPlaceSearchRepository(apiServiceNew, googleMapsApiService)
    }
}
