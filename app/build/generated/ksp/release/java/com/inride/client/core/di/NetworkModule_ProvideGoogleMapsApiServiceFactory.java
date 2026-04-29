package com.inride.client.core.di;

import com.inride.client.data.remote.GoogleMapsApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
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
public final class NetworkModule_ProvideGoogleMapsApiServiceFactory implements Factory<GoogleMapsApiService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideGoogleMapsApiServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public GoogleMapsApiService get() {
    return provideGoogleMapsApiService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideGoogleMapsApiServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideGoogleMapsApiServiceFactory(retrofitProvider);
  }

  public static GoogleMapsApiService provideGoogleMapsApiService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideGoogleMapsApiService(retrofit));
  }
}
