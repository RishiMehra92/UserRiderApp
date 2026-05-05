package com.inride.client.core.di;

import android.content.Context;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.GoogleMapsApiService;
import com.inride.client.data.remote.OpenStreetApiService;
import com.inride.client.data.repository.ChangeLocationRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class RepositoryModule_ProvideChangeLocationRepositoryFactory implements Factory<ChangeLocationRepository> {
  private final Provider<Context> appContextProvider;

  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<GoogleMapsApiService> googleMapsApiServiceProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  public RepositoryModule_ProvideChangeLocationRepositoryFactory(
      Provider<Context> appContextProvider, Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    this.appContextProvider = appContextProvider;
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.googleMapsApiServiceProvider = googleMapsApiServiceProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
  }

  @Override
  public ChangeLocationRepository get() {
    return provideChangeLocationRepository(appContextProvider.get(), apiServiceNewProvider.get(), googleMapsApiServiceProvider.get(), openStreetApiServiceProvider.get());
  }

  public static RepositoryModule_ProvideChangeLocationRepositoryFactory create(
      Provider<Context> appContextProvider, Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    return new RepositoryModule_ProvideChangeLocationRepositoryFactory(appContextProvider, apiServiceNewProvider, googleMapsApiServiceProvider, openStreetApiServiceProvider);
  }

  public static ChangeLocationRepository provideChangeLocationRepository(Context appContext,
      ApiInterface apiServiceNew, GoogleMapsApiService googleMapsApiService,
      OpenStreetApiService openStreetApiService) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideChangeLocationRepository(appContext, apiServiceNew, googleMapsApiService, openStreetApiService));
  }
}
