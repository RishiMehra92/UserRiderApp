package com.inride.client.data.repository;

import com.inride.client.core.network.retrofit.ApiInterface;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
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
public final class SupportChatRepository_Factory implements Factory<SupportChatRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public SupportChatRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public SupportChatRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static SupportChatRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new SupportChatRepository_Factory(apiServiceNewProvider);
  }

  public static SupportChatRepository newInstance(ApiInterface apiServiceNew) {
    return new SupportChatRepository(apiServiceNew);
  }
}
