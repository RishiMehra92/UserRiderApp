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
public final class SignupRepository_Factory implements Factory<SignupRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public SignupRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public SignupRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static SignupRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new SignupRepository_Factory(apiServiceNewProvider);
  }

  public static SignupRepository newInstance(ApiInterface apiServiceNew) {
    return new SignupRepository(apiServiceNew);
  }
}
