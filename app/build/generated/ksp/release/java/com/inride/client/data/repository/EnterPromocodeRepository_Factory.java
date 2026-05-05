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
public final class EnterPromocodeRepository_Factory implements Factory<EnterPromocodeRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public EnterPromocodeRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public EnterPromocodeRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static EnterPromocodeRepository_Factory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new EnterPromocodeRepository_Factory(apiServiceNewProvider);
  }

  public static EnterPromocodeRepository newInstance(ApiInterface apiServiceNew) {
    return new EnterPromocodeRepository(apiServiceNew);
  }
}
