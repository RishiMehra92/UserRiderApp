package com.inride.client.data.repository;

import android.content.Context;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.GoogleMapsApiService;
import com.inride.client.data.remote.OpenStreetApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class ChangeLocationRepository_Factory implements Factory<ChangeLocationRepository> {
  private final Provider<Context> appContextProvider;

  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<GoogleMapsApiService> googleMapsApiServiceProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  public ChangeLocationRepository_Factory(Provider<Context> appContextProvider,
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    this.appContextProvider = appContextProvider;
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.googleMapsApiServiceProvider = googleMapsApiServiceProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
  }

  @Override
  public ChangeLocationRepository get() {
    return newInstance(appContextProvider.get(), apiServiceNewProvider.get(), googleMapsApiServiceProvider.get(), openStreetApiServiceProvider.get());
  }

  public static ChangeLocationRepository_Factory create(Provider<Context> appContextProvider,
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    return new ChangeLocationRepository_Factory(appContextProvider, apiServiceNewProvider, googleMapsApiServiceProvider, openStreetApiServiceProvider);
  }

  public static ChangeLocationRepository newInstance(Context appContext, ApiInterface apiServiceNew,
      GoogleMapsApiService googleMapsApiService, OpenStreetApiService openStreetApiService) {
    return new ChangeLocationRepository(appContext, apiServiceNew, googleMapsApiService, openStreetApiService);
  }
}
