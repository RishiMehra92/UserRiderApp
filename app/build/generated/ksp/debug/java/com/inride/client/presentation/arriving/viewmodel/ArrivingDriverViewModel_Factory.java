package com.inride.client.presentation.arriving.viewmodel;

import com.inride.client.presentation.arriving.repository.ArrivingDriverRepository;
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
public final class ArrivingDriverViewModel_Factory implements Factory<ArrivingDriverViewModel> {
  private final Provider<ArrivingDriverRepository> repositoryProvider;

  public ArrivingDriverViewModel_Factory(Provider<ArrivingDriverRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ArrivingDriverViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ArrivingDriverViewModel_Factory create(
      Provider<ArrivingDriverRepository> repositoryProvider) {
    return new ArrivingDriverViewModel_Factory(repositoryProvider);
  }

  public static ArrivingDriverViewModel newInstance(ArrivingDriverRepository repository) {
    return new ArrivingDriverViewModel(repository);
  }
}
