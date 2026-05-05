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
public final class EditAccountRepository_Factory implements Factory<EditAccountRepository> {
  private final Provider<ApiInterface> apiServiceNewProvider;

  public EditAccountRepository_Factory(Provider<ApiInterface> apiServiceNewProvider) {
    this.apiServiceNewProvider = apiServiceNewProvider;
  }

  @Override
  public EditAccountRepository get() {
    return newInstance(apiServiceNewProvider.get());
  }

  public static EditAccountRepository_Factory create(Provider<ApiInterface> apiServiceNewProvider) {
    return new EditAccountRepository_Factory(apiServiceNewProvider);
  }

  public static EditAccountRepository newInstance(ApiInterface apiServiceNew) {
    return new EditAccountRepository(apiServiceNew);
  }
}
