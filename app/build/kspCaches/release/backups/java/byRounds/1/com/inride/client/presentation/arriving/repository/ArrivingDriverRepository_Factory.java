package com.inride.client.presentation.arriving.repository;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ArrivingDriverRepository_Factory implements Factory<ArrivingDriverRepository> {
  private final Provider<Context> contextProvider;

  public ArrivingDriverRepository_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ArrivingDriverRepository get() {
    return newInstance(contextProvider.get());
  }

  public static ArrivingDriverRepository_Factory create(Provider<Context> contextProvider) {
    return new ArrivingDriverRepository_Factory(contextProvider);
  }

  public static ArrivingDriverRepository newInstance(Context context) {
    return new ArrivingDriverRepository(context);
  }
}
