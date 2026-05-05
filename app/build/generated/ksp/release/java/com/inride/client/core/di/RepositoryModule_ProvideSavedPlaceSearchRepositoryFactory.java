package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.GoogleMapsApiService;
import com.inride.client.data.repository.SavedPlaceSearchRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class RepositoryModule_ProvideSavedPlaceSearchRepositoryFactory implements Factory<SavedPlaceSearchRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<GoogleMapsApiService> googleMapsApiServiceProvider;

  public RepositoryModule_ProvideSavedPlaceSearchRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.googleMapsApiServiceProvider = googleMapsApiServiceProvider;
  }

  @Override
  public SavedPlaceSearchRepository get() {
    return provideSavedPlaceSearchRepository(apiServiceNewProvider.get(), googleMapsApiServiceProvider.get());
  }

  public static RepositoryModule_ProvideSavedPlaceSearchRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<GoogleMapsApiService> googleMapsApiServiceProvider) {
    return new RepositoryModule_ProvideSavedPlaceSearchRepositoryFactory(apiServiceNewProvider, googleMapsApiServiceProvider);
  }

  public static SavedPlaceSearchRepository provideSavedPlaceSearchRepository(
      ApiInterface apiServiceNew, GoogleMapsApiService googleMapsApiService) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideSavedPlaceSearchRepository(apiServiceNew, googleMapsApiService));
  }
}
