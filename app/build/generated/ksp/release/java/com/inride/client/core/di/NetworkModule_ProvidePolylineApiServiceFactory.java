package com.inride.client.core.di;

import com.inride.client.data.remote.PolylineApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("com.inride.client.core.di.PolylineRetrofit")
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
public final class NetworkModule_ProvidePolylineApiServiceFactory implements Factory<PolylineApiService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvidePolylineApiServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public PolylineApiService get() {
    return providePolylineApiService(retrofitProvider.get());
  }

  public static NetworkModule_ProvidePolylineApiServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvidePolylineApiServiceFactory(retrofitProvider);
  }

  public static PolylineApiService providePolylineApiService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.providePolylineApiService(retrofit));
  }
}
