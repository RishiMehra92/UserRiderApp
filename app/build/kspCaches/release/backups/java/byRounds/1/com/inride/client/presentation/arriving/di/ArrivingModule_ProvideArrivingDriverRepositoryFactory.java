package com.inride.client.presentation.arriving.di;

import android.content.Context;
import com.inride.client.presentation.arriving.repository.ArrivingDriverRepository;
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
public final class ArrivingModule_ProvideArrivingDriverRepositoryFactory implements Factory<ArrivingDriverRepository> {
  private final Provider<Context> contextProvider;

  public ArrivingModule_ProvideArrivingDriverRepositoryFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ArrivingDriverRepository get() {
    return provideArrivingDriverRepository(contextProvider.get());
  }

  public static ArrivingModule_ProvideArrivingDriverRepositoryFactory create(
      Provider<Context> contextProvider) {
    return new ArrivingModule_ProvideArrivingDriverRepositoryFactory(contextProvider);
  }

  public static ArrivingDriverRepository provideArrivingDriverRepository(Context context) {
    return Preconditions.checkNotNullFromProvides(ArrivingModule.INSTANCE.provideArrivingDriverRepository(context));
  }
}
