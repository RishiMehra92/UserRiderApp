package com.inride.client.presentation.rideissuesupport;

import com.inride.client.data.repository.RideIssueSupportRepository;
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
public final class RideIssueSupportViewModel_Factory implements Factory<RideIssueSupportViewModel> {
  private final Provider<RideIssueSupportRepository> repositoryProvider;

  public RideIssueSupportViewModel_Factory(
      Provider<RideIssueSupportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RideIssueSupportViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static RideIssueSupportViewModel_Factory create(
      Provider<RideIssueSupportRepository> repositoryProvider) {
    return new RideIssueSupportViewModel_Factory(repositoryProvider);
  }

  public static RideIssueSupportViewModel newInstance(RideIssueSupportRepository repository) {
    return new RideIssueSupportViewModel(repository);
  }
}
