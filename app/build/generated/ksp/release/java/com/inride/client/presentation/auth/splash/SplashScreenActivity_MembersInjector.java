package com.inride.client.presentation.auth.splash;

import com.inride.client.data.repository.HomeRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class SplashScreenActivity_MembersInjector implements MembersInjector<SplashScreenActivity> {
  private final Provider<HomeRepository> homeRepositoryProvider;

  public SplashScreenActivity_MembersInjector(Provider<HomeRepository> homeRepositoryProvider) {
    this.homeRepositoryProvider = homeRepositoryProvider;
  }

  public static MembersInjector<SplashScreenActivity> create(
      Provider<HomeRepository> homeRepositoryProvider) {
    return new SplashScreenActivity_MembersInjector(homeRepositoryProvider);
  }

  @Override
  public void injectMembers(SplashScreenActivity instance) {
    injectHomeRepository(instance, homeRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.inride.client.presentation.auth.splash.SplashScreenActivity.homeRepository")
  public static void injectHomeRepository(SplashScreenActivity instance,
      HomeRepository homeRepository) {
    instance.homeRepository = homeRepository;
  }
}
