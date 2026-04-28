package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.OTPConfirmRepository;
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
public final class RepositoryModule_ProvideOTPConfirmRepositoryFactory implements Factory<OTPConfirmRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RepositoryModule_ProvideOTPConfirmRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public OTPConfirmRepository get() {
    return provideOTPConfirmRepository(apiServiceNewProvider.get());
  }

  public static RepositoryModule_ProvideOTPConfirmRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new RepositoryModule_ProvideOTPConfirmRepositoryFactory(apiServiceNewProvider);
  }

  public static OTPConfirmRepository provideOTPConfirmRepository(ApiInterface apiServiceNew) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideOTPConfirmRepository(apiServiceNew));
  }
}
