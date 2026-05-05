package com.inride.client.data.repository;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.OpenStreetApiService;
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
public final class PlacePickerRepository_Factory implements Factory<PlacePickerRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  public PlacePickerRepository_Factory(Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
  }

  @Override
  public PlacePickerRepository get() {
    return newInstance(apiServiceNewProvider.get(), openStreetApiServiceProvider.get());
  }

  public static PlacePickerRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    return new PlacePickerRepository_Factory(apiServiceNewProvider, openStreetApiServiceProvider);
  }

  public static PlacePickerRepository newInstance(ApiInterface apiServiceNew,
      OpenStreetApiService openStreetApiService) {
    return new PlacePickerRepository(apiServiceNew, openStreetApiService);
  }
}
