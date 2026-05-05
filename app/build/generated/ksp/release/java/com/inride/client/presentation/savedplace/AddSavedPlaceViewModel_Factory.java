package com.inride.client.presentation.savedplace;

import com.inride.client.data.repository.AddPlaceRepository;
import com.inride.client.data.repository.SavedPlaceSearchRepository;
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
public final class AddSavedPlaceViewModel_Factory implements Factory<AddSavedPlaceViewModel> {
  private final Provider<SavedPlaceSearchRepository> repositoryProvider;

  private final Provider<AddPlaceRepository> addPlaceRepositoryProvider;

  public AddSavedPlaceViewModel_Factory(Provider<SavedPlaceSearchRepository> repositoryProvider,
      Provider<AddPlaceRepository> addPlaceRepositoryProvider) {
    this.repositoryProvider = repositoryProvider;
    this.addPlaceRepositoryProvider = addPlaceRepositoryProvider;
  }

  @Override
  public AddSavedPlaceViewModel get() {
    return newInstance(repositoryProvider.get(), addPlaceRepositoryProvider.get());
  }

  public static AddSavedPlaceViewModel_Factory create(
      Provider<SavedPlaceSearchRepository> repositoryProvider,
      Provider<AddPlaceRepository> addPlaceRepositoryProvider) {
    return new AddSavedPlaceViewModel_Factory(repositoryProvider, addPlaceRepositoryProvider);
  }

  public static AddSavedPlaceViewModel newInstance(SavedPlaceSearchRepository repository,
      AddPlaceRepository addPlaceRepository) {
    return new AddSavedPlaceViewModel(repository, addPlaceRepository);
  }
}
