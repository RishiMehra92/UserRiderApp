package com.inride.client.data.repository;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.GoogleMapsApiService;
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
public final class SavedPlaceSearchRepository_Factory implements Factory<SavedPlaceSearchRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<GoogleMapsApiService> googleMapsApiServiceProvider;

  public SavedPlaceSearchRepository_Factory(Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.googleMapsApiServiceProvider = googleMapsApiServiceProvider;
  }

  @Override
  public SavedPlaceSearchRepository get() {
    return newInstance(apiServiceNewProvider.get(), googleMapsApiServiceProvider.get());
  }

  public static SavedPlaceSearchRepository_Factory create(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider) {
    return new SavedPlaceSearchRepository_Factory(apiServiceNewProvider, googleMapsApiServiceProvider);
  }

  public static SavedPlaceSearchRepository newInstance(ApiInterface apiServiceNew,
      GoogleMapsApiService googleMapsApiService) {
    return new SavedPlaceSearchRepository(apiServiceNew, googleMapsApiService);
  }
}
