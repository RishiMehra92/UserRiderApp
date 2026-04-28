package com.inride.client.presentation.auth.splash;

import com.inride.client.data.repository.SplashRepositoryNew;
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
public final class SplashViewModel_Factory implements Factory<SplashViewModel> {
  private final Provider<SplashRepositoryNew> splashRepositoryProvider;

  public SplashViewModel_Factory(Provider<SplashRepositoryNew> splashRepositoryProvider) {
    this.splashRepositoryProvider = splashRepositoryProvider;
  }

  @Override
  public SplashViewModel get() {
    return newInstance(splashRepositoryProvider.get());
  }

  public static SplashViewModel_Factory create(
      Provider<SplashRepositoryNew> splashRepositoryProvider) {
    return new SplashViewModel_Factory(splashRepositoryProvider);
  }

  public static SplashViewModel newInstance(SplashRepositoryNew splashRepository) {
    return new SplashViewModel(splashRepository);
  }
}
