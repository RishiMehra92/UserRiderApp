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
public final class ChooseLoginRepository_Factory implements Factory<ChooseLoginRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public ChooseLoginRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public ChooseLoginRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static ChooseLoginRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new ChooseLoginRepository_Factory(apiServiceNewProvider);
  }

  public static ChooseLoginRepository newInstance(ApiInterface apiServiceNew) {
    return new ChooseLoginRepository(apiServiceNew);
  }
}
