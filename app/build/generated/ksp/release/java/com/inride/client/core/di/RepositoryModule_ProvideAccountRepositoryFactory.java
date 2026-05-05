package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.AccountRepository;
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
public final class RepositoryModule_ProvideAccountRepositoryFactory implements Factory<AccountRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RepositoryModule_ProvideAccountRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public AccountRepository get() {
    return provideAccountRepository(apiServiceNewProvider.get());
  }

  public static RepositoryModule_ProvideAccountRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new RepositoryModule_ProvideAccountRepositoryFactory(apiServiceNewProvider);
  }

  public static AccountRepository provideAccountRepository(ApiInterface apiServiceNew) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideAccountRepository(apiServiceNew));
  }
}
