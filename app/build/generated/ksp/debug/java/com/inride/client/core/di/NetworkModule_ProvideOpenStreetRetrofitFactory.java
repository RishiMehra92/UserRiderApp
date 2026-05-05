package com.inride.client.core.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import retrofit2.Retrofit;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("com.inride.client.core.di.OpenStreetRetrofit")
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
public final class NetworkModule_ProvideOpenStreetRetrofitFactory implements Factory<Retrofit> {
  @Override
  public Retrofit get() {
    return provideOpenStreetRetrofit();
  }

  public static NetworkModule_ProvideOpenStreetRetrofitFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static Retrofit provideOpenStreetRetrofit() {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideOpenStreetRetrofit());
  }

  private static final class InstanceHolder {
    private static final NetworkModule_ProvideOpenStreetRetrofitFactory INSTANCE = new NetworkModule_ProvideOpenStreetRetrofitFactory();
  }
}
