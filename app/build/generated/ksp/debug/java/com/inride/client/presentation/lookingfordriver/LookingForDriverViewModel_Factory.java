package com.inride.client.presentation.lookingfordriver;

import android.content.Context;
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
public final class LookingForDriverViewModel_Factory implements Factory<LookingForDriverViewModel> {
  private final Provider<Context> contextProvider;

  public LookingForDriverViewModel_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public LookingForDriverViewModel get() {
    return newInstance(contextProvider.get());
  }

  public static LookingForDriverViewModel_Factory create(Provider<Context> contextProvider) {
    return new LookingForDriverViewModel_Factory(contextProvider);
  }

  public static LookingForDriverViewModel newInstance(Context context) {
    return new LookingForDriverViewModel(context);
  }
}
