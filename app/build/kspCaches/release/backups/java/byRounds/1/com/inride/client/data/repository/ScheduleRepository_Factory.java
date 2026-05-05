package com.inride.client.data.repository;

import android.content.Context;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.GoogleMapsApiService;
import com.inride.client.data.remote.OpenStreetApiService;
import com.inride.client.data.remote.PolylineApiService;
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
public final class ScheduleRepository_Factory implements Factory<ScheduleRepository> {
  private final Provider<Context> appContextProvider;

  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  private final Provider<GoogleMapsApiService> googleMapsApiServiceProvider;

  private final Provider<PolylineApiService> polylineApiServiceProvider;

  public ScheduleRepository_Factory(Provider<Context> appContextProvider,
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider,
      Provider<PolylineApiService> polylineApiServiceProvider) {
    this.appContextProvider = appContextProvider;
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
    this.googleMapsApiServiceProvider = googleMapsApiServiceProvider;
    this.polylineApiServiceProvider = polylineApiServiceProvider;
  }

  @Override
  public ScheduleRepository get() {
    return newInstance(appContextProvider.get(), apiServiceNewProvider.get(), openStreetApiServiceProvider.get(), googleMapsApiServiceProvider.get(), polylineApiServiceProvider.get());
  }

  public static ScheduleRepository_Factory create(Provider<Context> appContextProvider,
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider,
      Provider<PolylineApiService> polylineApiServiceProvider) {
    return new ScheduleRepository_Factory(appContextProvider, apiServiceNewProvider, openStreetApiServiceProvider, googleMapsApiServiceProvider, polylineApiServiceProvider);
  }

  public static ScheduleRepository newInstance(Context appContext, ApiInterface apiServiceNew,
      OpenStreetApiService openStreetApiService, GoogleMapsApiService googleMapsApiService,
      PolylineApiService polylineApiService) {
    return new ScheduleRepository(appContext, apiServiceNew, openStreetApiService, googleMapsApiService, polylineApiService);
  }
}
