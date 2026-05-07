package com.inride.client.presentation.promocode;

import com.inride.client.data.repository.EnterPromocodeRepository;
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
public final class EnterPromocodeViewModel_Factory implements Factory<EnterPromocodeViewModel> {
  private final Provider<EnterPromocodeRepository> repositoryProvider;

  public EnterPromocodeViewModel_Factory(Provider<EnterPromocodeRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public EnterPromocodeViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static EnterPromocodeViewModel_Factory create(
      Provider<EnterPromocodeRepository> repositoryProvider) {
    return new EnterPromocodeViewModel_Factory(repositoryProvider);
  }

  public static EnterPromocodeViewModel newInstance(EnterPromocodeRepository repository) {
    return new EnterPromocodeViewModel(repository);
  }
}
