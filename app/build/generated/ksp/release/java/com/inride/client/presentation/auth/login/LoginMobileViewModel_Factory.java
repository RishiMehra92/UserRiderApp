package com.inride.client.presentation.auth.login;

import com.inride.client.data.repository.LoginMobileRepository;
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
public final class LoginMobileViewModel_Factory implements Factory<LoginMobileViewModel> {
  private final Provider<LoginMobileRepository> loginMobileRepositoryProvider;

  public LoginMobileViewModel_Factory(
      Provider<LoginMobileRepository> loginMobileRepositoryProvider) {
    this.loginMobileRepositoryProvider = loginMobileRepositoryProvider;
  }

  @Override
  public LoginMobileViewModel get() {
    return newInstance(loginMobileRepositoryProvider.get());
  }

  public static LoginMobileViewModel_Factory create(
      Provider<LoginMobileRepository> loginMobileRepositoryProvider) {
    return new LoginMobileViewModel_Factory(loginMobileRepositoryProvider);
  }

  public static LoginMobileViewModel newInstance(LoginMobileRepository loginMobileRepository) {
    return new LoginMobileViewModel(loginMobileRepository);
  }
}
