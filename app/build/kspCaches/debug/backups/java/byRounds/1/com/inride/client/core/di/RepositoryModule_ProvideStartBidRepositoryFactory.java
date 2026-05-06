package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.remote.OpenStreetApiService;
import com.inride.client.data.remote.PolylineApiService;
import com.inride.client.data.repository.StartBidRepository;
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
public final class RepositoryModule_ProvideStartBidRepositoryFactory implements Factory<StartBidRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<OpenStreetApiService> openStreetApiServiceProvider;

  private final Provider<PolylineApiService> polylineApiServiceProvider;

  public RepositoryModule_ProvideStartBidRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider,
      Provider<PolylineApiService> polylineApiServiceProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.openStreetApiServiceProvider = openStreetApiServiceProvider;
    this.polylineApiServiceProvider = polylineApiServiceProvider;
  }

  @Override
  public StartBidRepository get() {
    return provideStartBidRepository(apiServiceNewProvider.get(), openStreetApiServiceProvider.get(), polylineApiServiceProvider.get());
  }

  public static RepositoryModule_ProvideStartBidRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider,
      Provider<OpenStreetApiService> openStreetApiServiceProvider,
      Provider<PolylineApiService> polylineApiServiceProvider) {
    return new RepositoryModule_ProvideStartBidRepositoryFactory(apiServiceNewProvider, openStreetApiServiceProvider, polylineApiServiceProvider);
  }

  public static StartBidRepository provideStartBidRepository(ApiInterface apiServiceNew,
      OpenStreetApiService openStreetApiService, PolylineApiService polylineApiService) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideStartBidRepository(apiServiceNew, openStreetApiService, polylineApiService));
  }
}
