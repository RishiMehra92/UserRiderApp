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
public final class SplashRepositoryNew_Factory implements Factory<SplashRepositoryNew> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public SplashRepositoryNew_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public SplashRepositoryNew get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static SplashRepositoryNew_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new SplashRepositoryNew_Factory(apiServiceNewProvider);
  }

  public static SplashRepositoryNew newInstance(ApiInterface apiServiceNew) {
    return new SplashRepositoryNew(apiServiceNew);
  }
}
