package com.inride.client.data.repository;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.OpenStreetApiService;
import com.inride.client.data.remote.PolylineApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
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
public final class StartBidRepository_Factory implements Factory<StartBidRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  private final Provider<PolylineApiService> polylineApiServiceProvider;

  public StartBidRepository_Factory(Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider,
      Provider<PolylineApiService> polylineApiServiceProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
    this.polylineApiServiceProvider = polylineApiServiceProvider;
  }

  @Override
  public StartBidRepository get() {
    return newInstance(apiServiceNewProvider.get(), openStreetApiServiceProvider.get(), polylineApiServiceProvider.get());
  }

  public static StartBidRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider,
      Provider<PolylineApiService> polylineApiServiceProvider) {
    return new StartBidRepository_Factory(apiServiceNewProvider, openStreetApiServiceProvider, polylineApiServiceProvider);
  }

  public static StartBidRepository newInstance(ApiInterface apiServiceNew,
      OpenStreetApiService openStreetApiService, PolylineApiService polylineApiService) {
    return new StartBidRepository(apiServiceNew, openStreetApiService, polylineApiService);
  }
}
