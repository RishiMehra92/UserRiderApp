package com.inride.client.presentation.auth.verifyemail;

import com.inride.client.data.repository.VerifyEmailRepository;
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
public final class VerifyEmailViewModel_Factory implements Factory<VerifyEmailViewModel> {
  private final Provider<VerifyEmailRepository> repositoryProvider;

  public VerifyEmailViewModel_Factory(Provider<VerifyEmailRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public VerifyEmailViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static VerifyEmailViewModel_Factory create(
      Provider<VerifyEmailRepository> repositoryProvider) {
    return new VerifyEmailViewModel_Factory(repositoryProvider);
  }

  public static VerifyEmailViewModel newInstance(VerifyEmailRepository repository) {
    return new VerifyEmailViewModel(repository);
  }
}
