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
public final class WalletRepository_Factory implements Factory<WalletRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public WalletRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public WalletRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static WalletRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new WalletRepository_Factory(apiServiceNewProvider);
  }

  public static WalletRepository newInstance(ApiInterface apiServiceNew) {
    return new WalletRepository(apiServiceNew);
  }
}
