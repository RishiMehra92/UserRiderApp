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
public final class LoginMobileRepository_Factory implements Factory<LoginMobileRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public LoginMobileRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public LoginMobileRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static LoginMobileRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new LoginMobileRepository_Factory(apiServiceNewProvider);
  }

  public static LoginMobileRepository newInstance(ApiInterface apiServiceNew) {
    return new LoginMobileRepository(apiServiceNew);
  }
}
