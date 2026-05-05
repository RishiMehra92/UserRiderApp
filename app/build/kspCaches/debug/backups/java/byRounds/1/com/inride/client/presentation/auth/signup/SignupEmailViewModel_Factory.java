package com.inride.client.presentation.auth.signup;

import com.inride.client.data.repository.SignupRepository;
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
public final class SignupEmailViewModel_Factory implements Factory<SignupEmailViewModel> {
  private final Provider<SignupRepository> signupRepositoryProvider;

  public SignupEmailViewModel_Factory(Provider<SignupRepository> signupRepositoryProvider) {
    this.signupRepositoryProvider = signupRepositoryProvider;
  }

  @Override
  public SignupEmailViewModel get() {
    return newInstance(signupRepositoryProvider.get());
  }

  public static SignupEmailViewModel_Factory create(
      Provider<SignupRepository> signupRepositoryProvider) {
    return new SignupEmailViewModel_Factory(signupRepositoryProvider);
  }

  public static SignupEmailViewModel newInstance(SignupRepository signupRepository) {
    return new SignupEmailViewModel(signupRepository);
  }
}
