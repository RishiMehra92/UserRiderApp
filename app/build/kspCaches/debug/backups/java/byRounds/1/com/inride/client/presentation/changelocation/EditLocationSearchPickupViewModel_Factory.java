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
public final class EditLocationSearchPickupViewModel_Factory implements Factory<EditLocationSearchPickupViewModel> {
  private final Provider<ChangeLocationRepository> repositoryProvider;

  public EditLocationSearchPickupViewModel_Factory(
      Provider<ChangeLocationRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public EditLocationSearchPickupViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static EditLocationSearchPickupViewModel_Factory create(
      Provider<ChangeLocationRepository> repositoryProvider) {
    return new EditLocationSearchPickupViewModel_Factory(repositoryProvider);
  }

  public static EditLocationSearchPickupViewModel newInstance(ChangeLocationRepository repository) {
    return new EditLocationSearchPickupViewModel(repository);
  }
}
