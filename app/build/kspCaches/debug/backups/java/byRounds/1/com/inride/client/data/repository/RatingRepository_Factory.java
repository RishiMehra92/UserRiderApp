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
public final class RatingRepository_Factory implements Factory<RatingRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  private final Provider<Context> contextProvider;

  public RatingRepository_Factory(Provider<ApiInterface> apiServiceNewProvider,
      Provider<Context> contextProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public RatingRepository get() {
    return newInstance(apiServiceNewProvider.get(), contextProvider.get());
  }

  public static RatingRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider,
      Provider<Context> contextProvider) {
    return new RatingRepository_Factory(apiServiceNewProvider, contextProvider);
  }

  public static RatingRepository newInstance(ApiInterface apiServiceNew, Context context) {
    return new RatingRepository(apiServiceNew, context);
  }
}
