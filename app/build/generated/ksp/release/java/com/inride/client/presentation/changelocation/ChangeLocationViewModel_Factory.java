package com.inride.client.presentation.changelocation;

import com.inride.client.data.repository.ChangeLocationRepository;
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
public final class ChangeLocationViewModel_Factory implements Factory<ChangeLocationViewModel> {
  private final Provider<ChangeLocationRepository> repositoryProvider;

  public ChangeLocationViewModel_Factory(Provider<ChangeLocationRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ChangeLocationViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ChangeLocationViewModel_Factory create(
      Provider<ChangeLocationRepository> repositoryProvider) {
    return new ChangeLocationViewModel_Factory(repositoryProvider);
  }

  public static ChangeLocationViewModel newInstance(ChangeLocationRepository repository) {
    return new ChangeLocationViewModel(repository);
  }
}
