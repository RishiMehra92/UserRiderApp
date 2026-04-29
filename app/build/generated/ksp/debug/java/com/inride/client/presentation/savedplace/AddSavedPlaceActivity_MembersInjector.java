package com.inride.client.presentation.savedplace;

import com.inride.client.data.repository.SavedPlaceSearchRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class AddSavedPlaceActivity_MembersInjector implements MembersInjector<AddSavedPlaceActivity> {
  private final Provider<SavedPlaceSearchRepository> searchRepositoryProvider;

  public AddSavedPlaceActivity_MembersInjector(
      Provider<SavedPlaceSearchRepository> searchRepositoryProvider) {
    this.searchRepositoryProvider = searchRepositoryProvider;
  }

  public static MembersInjector<AddSavedPlaceActivity> create(
      Provider<SavedPlaceSearchRepository> searchRepositoryProvider) {
    return new AddSavedPlaceActivity_MembersInjector(searchRepositoryProvider);
  }

  @Override
  public void injectMembers(AddSavedPlaceActivity instance) {
    injectSearchRepository(instance, searchRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.inride.client.presentation.savedplace.AddSavedPlaceActivity.searchRepository")
  public static void injectSearchRepository(AddSavedPlaceActivity instance,
      SavedPlaceSearchRepository searchRepository) {
    instance.searchRepository = searchRepository;
  }
}
