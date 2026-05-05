package com.inride.client.data.repository;

import android.content.Context;
import com.inride.client.core.network.retrofit.ApiInterface;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class SavedLocationRepository_Factory implements Factory<SavedLocationRepository> {
  private final Provider<Context> appContextProvider;

  private final Provider<ApiInterface> apiServiceNewProvider;

  public SavedLocationRepository_Factory(Provider<Context> appContextProvider,
      Provider<ApiInterface> apiServiceNewProvider) {
    this.appContextProvider = appContextProvider;
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public SavedLocationRepository get() {
    return newInstance(appContextProvider.get(), apiServiceNewProvider.get());
  }

  public static SavedLocationRepository_Factory create(Provider<Context> appContextProvider,
      Provider<ApiInterface> apiServiceNewProvider) {
    return new SavedLocationRepository_Factory(appContextProvider, apiServiceNewProvider);
  }

  public static SavedLocationRepository newInstance(Context appContext,
      ApiInterface apiServiceNew) {
    return new SavedLocationRepository(appContext, apiServiceNew);
  }
}
