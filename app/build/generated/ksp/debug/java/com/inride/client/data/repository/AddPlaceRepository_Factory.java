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
public final class AddPlaceRepository_Factory implements Factory<AddPlaceRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public AddPlaceRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public AddPlaceRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static AddPlaceRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new AddPlaceRepository_Factory(apiServiceNewProvider);
  }

  public static AddPlaceRepository newInstance(ApiInterface apiServiceNew) {
    return new AddPlaceRepository(apiServiceNew);
  }
}
