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
public final class AccountRepository_Factory implements Factory<AccountRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public AccountRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public AccountRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static AccountRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new AccountRepository_Factory(apiServiceNewProvider);
  }

  public static AccountRepository newInstance(ApiInterface apiServiceNew) {
    return new AccountRepository(apiServiceNew);
  }
}
