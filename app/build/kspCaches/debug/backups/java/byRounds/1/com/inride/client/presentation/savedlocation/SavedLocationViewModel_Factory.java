package com.inride.client.presentation.savedlocation;

import com.inride.client.data.repository.SavedLocationRepository;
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
public final class SavedLocationViewModel_Factory implements Factory<SavedLocationViewModel> {
  private final Provider<SavedLocationRepository> repositoryProvider;

  public SavedLocationViewModel_Factory(Provider<SavedLocationRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public SavedLocationViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static SavedLocationViewModel_Factory create(
      Provider<SavedLocationRepository> repositoryProvider) {
    return new SavedLocationViewModel_Factory(repositoryProvider);
  }

  public static SavedLocationViewModel newInstance(SavedLocationRepository repository) {
    return new SavedLocationViewModel(repository);
  }
}
