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
public final class VerifyEmailRepository_Factory implements Factory<VerifyEmailRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public VerifyEmailRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public VerifyEmailRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static VerifyEmailRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new VerifyEmailRepository_Factory(apiServiceNewProvider);
  }

  public static VerifyEmailRepository newInstance(ApiInterface apiServiceNew) {
    return new VerifyEmailRepository(apiServiceNew);
  }
}
