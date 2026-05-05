package com.inride.client.presentation.auth.login;

import com.inride.client.data.repository.ChooseLoginRepository;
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
public final class ChooseLoginViewModel_Factory implements Factory<ChooseLoginViewModel> {
  private final Provider<ChooseLoginRepository> chooseLoginRepositoryProvider;

  public ChooseLoginViewModel_Factory(
      Provider<ChooseLoginRepository> chooseLoginRepositoryProvider) {
    this.chooseLoginRepositoryProvider = chooseLoginRepositoryProvider;
  }

  @Override
  public ChooseLoginViewModel get() {
    return newInstance(chooseLoginRepositoryProvider.get());
  }

  public static ChooseLoginViewModel_Factory create(
      Provider<ChooseLoginRepository> chooseLoginRepositoryProvider) {
    return new ChooseLoginViewModel_Factory(chooseLoginRepositoryProvider);
  }

  public static ChooseLoginViewModel newInstance(ChooseLoginRepository chooseLoginRepository) {
    return new ChooseLoginViewModel(chooseLoginRepository);
  }
}
