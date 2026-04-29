package com.inride.client.core.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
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
public final class NetworkModule_ProvidePolylineRetrofitFactory implements Factory<Retrofit> {
  @Override
  public Retrofit get() {
    return providePolylineRetrofit();
  }

  public static NetworkModule_ProvidePolylineRetrofitFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static Retrofit providePolylineRetrofit() {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.providePolylineRetrofit());
  }

  private static final class InstanceHolder {
    private static final NetworkModule_ProvidePolylineRetrofitFactory INSTANCE = new NetworkModule_ProvidePolylineRetrofitFactory();
  }
}
