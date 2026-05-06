package com.inride.client.core.di;

import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.AddPlaceRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class RepositoryModule_ProvideAddPlaceRepositoryFactory implements Factory<AddPlaceRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public RepositoryModule_ProvideAddPlaceRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public AddPlaceRepository get() {
    return provideAddPlaceRepository(apiServiceNewProvider.get());
  }

  public static RepositoryModule_ProvideAddPlaceRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider) {
    return new RepositoryModule_ProvideAddPlaceRepositoryFactory(apiServiceNewProvider);
  }

  public static AddPlaceRepository provideAddPlaceRepository(ApiInterface apiServiceNew) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideAddPlaceRepository(apiServiceNew));
  }
}
