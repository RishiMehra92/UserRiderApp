package com.inride.client.core.di;

import android.content.Context;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.data.repository.RatingRepository;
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
public final class RepositoryModule_ProvideRatingRepositoryFactory implements Factory<RatingRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<Context> appContextProvider;

  public RepositoryModule_ProvideRatingRepositoryFactory(
      Provider<ApiInterface> apiServiceNewProvider, Provider<Context> appContextProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.appContextProvider = appContextProvider;
  }

  @Override
  public RatingRepository get() {
    return provideRatingRepository(apiServiceNewProvider.get(), appContextProvider.get());
  }

  public static RepositoryModule_ProvideRatingRepositoryFactory create(
      Provider<ApiInterface> apiServiceNewProvider, Provider<Context> appContextProvider) {
    return new RepositoryModule_ProvideRatingRepositoryFactory(apiServiceNewProvider, appContextProvider);
  }

  public static RatingRepository provideRatingRepository(ApiInterface apiServiceNew,
      Context appContext) {
    return Preconditions.checkNotNullFromProvides(RepositoryModule.INSTANCE.provideRatingRepository(apiServiceNew, appContext));
  }
}
