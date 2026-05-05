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
public final class OTPConfirmRepository_Factory implements Factory<OTPConfirmRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public OTPConfirmRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public OTPConfirmRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static OTPConfirmRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new OTPConfirmRepository_Factory(apiServiceNewProvider);
  }

  public static OTPConfirmRepository newInstance(ApiInterface apiServiceNew) {
    return new OTPConfirmRepository(apiServiceNew);
  }
}
