package com.inride.client.presentation.placepicker;

import com.inride.client.data.repository.PlacePickerRepository;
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
public final class PlacePickerViewModel_Factory implements Factory<PlacePickerViewModel> {
  private final Provider<PlacePickerRepository> repositoryProvider;

  public PlacePickerViewModel_Factory(Provider<PlacePickerRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public PlacePickerViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static PlacePickerViewModel_Factory create(
      Provider<PlacePickerRepository> repositoryProvider) {
    return new PlacePickerViewModel_Factory(repositoryProvider);
  }

  public static PlacePickerViewModel newInstance(PlacePickerRepository repository) {
    return new PlacePickerViewModel(repository);
  }
}
