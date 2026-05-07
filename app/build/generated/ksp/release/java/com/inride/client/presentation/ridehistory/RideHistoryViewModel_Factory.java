package com.inride.client.presentation.ridehistory;

import com.inride.client.data.repository.RideHistoryRepository;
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
public final class RideHistoryViewModel_Factory implements Factory<RideHistoryViewModel> {
  private final Provider<RideHistoryRepository> repositoryProvider;

  public RideHistoryViewModel_Factory(Provider<RideHistoryRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RideHistoryViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static RideHistoryViewModel_Factory create(
      Provider<RideHistoryRepository> repositoryProvider) {
    return new RideHistoryViewModel_Factory(repositoryProvider);
  }

  public static RideHistoryViewModel newInstance(RideHistoryRepository repository) {
    return new RideHistoryViewModel(repository);
  }
}
