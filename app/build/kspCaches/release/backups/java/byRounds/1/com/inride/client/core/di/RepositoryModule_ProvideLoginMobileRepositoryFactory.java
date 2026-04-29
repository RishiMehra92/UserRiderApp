package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.LoginMobileRepository;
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
public final class RepositoryModule_ProvideLoginMobileRepositoryFactory implements Factory<LoginMobileRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RepositoryModule_ProvideLoginMobileRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public LoginMobileRepository get() {
    return provideLoginMobileRepository(apiServiceNewProvider.get());
  }

  public static RepositoryModule_ProvideLoginMobileRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new RepositoryModule_ProvideLoginMobileRepositoryFactory(apiServiceNewProvider);
  }

  public static LoginMobileRepository provideLoginMobileRepository(ApiInterface apiServiceNew) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideLoginMobileRepository(apiServiceNew));
  }
}
