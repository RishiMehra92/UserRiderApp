package com.inride.client.core.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import retrofit2.Retrofit;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("com.inride.client.core.di.GoogleMapsRetrofit")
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
public final class NetworkModule_ProvideGoogleMapsRetrofitFactory implements Factory<Retrofit> {
  @Override
  public Retrofit get() {
    return provideGoogleMapsRetrofit();
  }

  public static NetworkModule_ProvideGoogleMapsRetrofitFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static Retrofit provideGoogleMapsRetrofit() {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideGoogleMapsRetrofit());
  }

  private static final class InstanceHolder {
    private static final NetworkModule_ProvideGoogleMapsRetrofitFactory INSTANCE = new NetworkModule_ProvideGoogleMapsRetrofitFactory();
  }
}
