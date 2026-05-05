package com.inride.client.core.di;

import com.inride.client.data.remote.OpenStreetApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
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
public final class NetworkModule_ProvideOpenStreetApiServiceFactory implements Factory<OpenStreetApiService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideOpenStreetApiServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public OpenStreetApiService get() {
    return provideOpenStreetApiService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideOpenStreetApiServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideOpenStreetApiServiceFactory(retrofitProvider);
  }

  public static OpenStreetApiService provideOpenStreetApiService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideOpenStreetApiService(retrofit));
  }
}
