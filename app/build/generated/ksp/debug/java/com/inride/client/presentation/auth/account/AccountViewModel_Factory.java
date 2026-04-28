package com.inride.client.presentation.auth.account;

import com.inride.client.data.repository.AccountRepository;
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
public final class AccountViewModel_Factory implements Factory<AccountViewModel> {
  private final Provider<AccountRepository> repositoryProvider;

  public AccountViewModel_Factory(Provider<AccountRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AccountViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static AccountViewModel_Factory create(Provider<AccountRepository> repositoryProvider) {
    return new AccountViewModel_Factory(repositoryProvider);
  }

  public static AccountViewModel newInstance(AccountRepository repository) {
    return new AccountViewModel(repository);
  }
}
