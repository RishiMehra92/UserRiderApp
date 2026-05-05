package com.inride.client.presentation.addplace;

import com.inride.client.data.repository.AddPlaceRepository;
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
public final class AddPlaceViewModel_Factory implements Factory<AddPlaceViewModel> {
  private final Provider<AddPlaceRepository> repositoryProvider;

  public AddPlaceViewModel_Factory(Provider<AddPlaceRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AddPlaceViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static AddPlaceViewModel_Factory create(Provider<AddPlaceRepository> repositoryProvider) {
    return new AddPlaceViewModel_Factory(repositoryProvider);
  }

  public static AddPlaceViewModel newInstance(AddPlaceRepository repository) {
    return new AddPlaceViewModel(repository);
  }
}
