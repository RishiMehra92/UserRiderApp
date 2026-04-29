package com.inride.client.presentation.rating;

import com.inride.client.data.repository.RatingRepository;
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
public final class RatingViewModel_Factory implements Factory<RatingViewModel> {
  private final Provider<RatingRepository> repositoryProvider;

  public RatingViewModel_Factory(Provider<RatingRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RatingViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static RatingViewModel_Factory create(Provider<RatingRepository> repositoryProvider) {
    return new RatingViewModel_Factory(repositoryProvider);
  }

  public static RatingViewModel newInstance(RatingRepository repository) {
    return new RatingViewModel(repository);
  }
}
