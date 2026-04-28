package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.ChangeLanguageRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class RepositoryModule_ProvideChangeLanguageRepositoryFactory implements Factory<ChangeLanguageRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RepositoryModule_ProvideChangeLanguageRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public ChangeLanguageRepository get() {
    return provideChangeLanguageRepository(apiServiceNewProvider.get());
  }

  public static RepositoryModule_ProvideChangeLanguageRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new RepositoryModule_ProvideChangeLanguageRepositoryFactory(apiServiceNewProvider);
  }

  public static ChangeLanguageRepository provideChangeLanguageRepository(
      ApiInterface apiServiceNew) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideChangeLanguageRepository(apiServiceNew));
  }
}
