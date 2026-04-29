package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.OpenStreetApiService;
import com.inride.client.data.repository.PlacePickerRepository;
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
public final class RepositoryModule_ProvidePlacePickerRepositoryFactory implements Factory<PlacePickerRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  public RepositoryModule_ProvidePlacePickerRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
  }

  @Override
  public PlacePickerRepository get() {
    return providePlacePickerRepository(apiServiceNewProvider.get(), openStreetApiServiceProvider.get());
  }

  public static RepositoryModule_ProvidePlacePickerRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider) {
    return new RepositoryModule_ProvidePlacePickerRepositoryFactory(apiServiceNewProvider, openStreetApiServiceProvider);
  }

  public static PlacePickerRepository providePlacePickerRepository(ApiInterface apiServiceNew,
      OpenStreetApiService openStreetApiService) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.providePlacePickerRepository(apiServiceNew, openStreetApiService));
  }
}
