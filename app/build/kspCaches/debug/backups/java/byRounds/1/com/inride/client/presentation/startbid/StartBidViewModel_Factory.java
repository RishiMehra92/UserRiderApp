package com.inride.client.presentation.startbid;

import com.inride.client.data.repository.StartBidRepository;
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
public final class StartBidViewModel_Factory implements Factory<StartBidViewModel> {
  private final Provider<StartBidRepository> repositoryProvider;

  public StartBidViewModel_Factory(Provider<StartBidRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public StartBidViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static StartBidViewModel_Factory create(Provider<StartBidRepository> repositoryProvider) {
    return new StartBidViewModel_Factory(repositoryProvider);
  }

  public static StartBidViewModel newInstance(StartBidRepository repository) {
    return new StartBidViewModel(repository);
  }
}
