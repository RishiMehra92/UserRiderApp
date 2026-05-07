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
public final class ChangeLanguageRepository_Factory implements Factory<ChangeLanguageRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public ChangeLanguageRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public ChangeLanguageRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static ChangeLanguageRepository_Factory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new ChangeLanguageRepository_Factory(apiServiceNewProvider);
  }

  public static ChangeLanguageRepository newInstance(ApiInterface apiServiceNew) {
    return new ChangeLanguageRepository(apiServiceNew);
  }
}
