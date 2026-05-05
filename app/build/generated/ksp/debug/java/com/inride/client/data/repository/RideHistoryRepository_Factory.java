package com.inride.client.data.repository;

import com.inride.client.core.network.retrofit.ApiInterface;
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
public final class RideHistoryRepository_Factory implements Factory<RideHistoryRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RideHistoryRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public RideHistoryRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static RideHistoryRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new RideHistoryRepository_Factory(apiServiceNewProvider);
  }

  public static RideHistoryRepository newInstance(ApiInterface apiServiceNew) {
    return new RideHistoryRepository(apiServiceNew);
  }
}
