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
public final class ConfirmPickupViewModel_Factory implements Factory<ConfirmPickupViewModel> {
  private final Provider<PlacePickerRepository> repositoryProvider;

  public ConfirmPickupViewModel_Factory(Provider<PlacePickerRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ConfirmPickupViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ConfirmPickupViewModel_Factory create(
      Provider<PlacePickerRepository> repositoryProvider) {
    return new ConfirmPickupViewModel_Factory(repositoryProvider);
  }

  public static ConfirmPickupViewModel newInstance(PlacePickerRepository repository) {
    return new ConfirmPickupViewModel(repository);
  }
}
