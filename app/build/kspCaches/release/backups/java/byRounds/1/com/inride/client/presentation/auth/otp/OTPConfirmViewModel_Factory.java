package com.inride.client.presentation.auth.otp;

import com.inride.client.data.repository.OTPConfirmRepository;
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
public final class OTPConfirmViewModel_Factory implements Factory<OTPConfirmViewModel> {
  private final Provider<OTPConfirmRepository> otpConfirmRepositoryProvider;

  public OTPConfirmViewModel_Factory(Provider<OTPConfirmRepository> otpConfirmRepositoryProvider) {
    this.otpConfirmRepositoryProvider = otpConfirmRepositoryProvider;
  }

  @Override
  public OTPConfirmViewModel get() {
    return newInstance(otpConfirmRepositoryProvider.get());
  }

  public static OTPConfirmViewModel_Factory create(
      Provider<OTPConfirmRepository> otpConfirmRepositoryProvider) {
    return new OTPConfirmViewModel_Factory(otpConfirmRepositoryProvider);
  }

  public static OTPConfirmViewModel newInstance(OTPConfirmRepository otpConfirmRepository) {
    return new OTPConfirmViewModel(otpConfirmRepository);
  }
}
