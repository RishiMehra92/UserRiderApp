package com.inride.client.core.di;

import android.content.Context;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.SavedLocationRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class RepositoryModule_ProvideSavedLocationRepositoryFactory implements Factory<SavedLocationRepository> {
  private final Provider<Context> appContextProvider;

  private final Provider<ApiInterface> apiServiceNewProvider;

  public RepositoryModule_ProvideSavedLocationRepositoryFactory(
      Provider<Context> appContextProvider, Provider<ApiInterface> apiServiceNewProvider) {
    this.appContextProvider = appContextProvider;
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public SavedLocationRepository get() {
    return provideSavedLocationRepository(appContextProvider.get(), apiServiceNewProvider.get());
  }

  public static RepositoryModule_ProvideSavedLocationRepositoryFactory create(
      Provider<Context> appContextProvider, Provider<ApiInterface> apiServiceNewProvider) {
    return new RepositoryModule_ProvideSavedLocationRepositoryFactory(appContextProvider, apiServiceNewProvider);
  }

  public static SavedLocationRepository provideSavedLocationRepository(Context appContext,
      ApiInterface apiServiceNew) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideSavedLocationRepository(appContext, apiServiceNew));
  }
}
