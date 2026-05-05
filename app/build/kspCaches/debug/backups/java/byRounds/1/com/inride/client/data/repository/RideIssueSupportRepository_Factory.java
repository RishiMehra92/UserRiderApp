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
public final class RideIssueSupportRepository_Factory implements Factory<RideIssueSupportRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RideIssueSupportRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public RideIssueSupportRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static RideIssueSupportRepository_Factory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new RideIssueSupportRepository_Factory(apiServiceNewProvider);
  }

  public static RideIssueSupportRepository newInstance(ApiInterface apiServiceNew) {
    return new RideIssueSupportRepository(apiServiceNew);
  }
}
