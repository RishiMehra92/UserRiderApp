package com.inride.client.presentation.auth.account.changelanguage;

import com.inride.client.data.repository.ChangeLanguageRepository;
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
public final class ChangeLanguageViewModel_Factory implements Factory<ChangeLanguageViewModel> {
  private final Provider<ChangeLanguageRepository> repositoryProvider;

  public ChangeLanguageViewModel_Factory(Provider<ChangeLanguageRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ChangeLanguageViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ChangeLanguageViewModel_Factory create(
      Provider<ChangeLanguageRepository> repositoryProvider) {
    return new ChangeLanguageViewModel_Factory(repositoryProvider);
  }

  public static ChangeLanguageViewModel newInstance(ChangeLanguageRepository repository) {
    return new ChangeLanguageViewModel(repository);
  }
}
