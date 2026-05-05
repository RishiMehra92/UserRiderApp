package com.inride.client.presentation.supportchat;

import com.inride.client.data.repository.SupportChatRepository;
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
public final class SupportChatViewModel_Factory implements Factory<SupportChatViewModel> {
  private final Provider<SupportChatRepository> repositoryProvider;

  public SupportChatViewModel_Factory(Provider<SupportChatRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public SupportChatViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static SupportChatViewModel_Factory create(
      Provider<SupportChatRepository> repositoryProvider) {
    return new SupportChatViewModel_Factory(repositoryProvider);
  }

  public static SupportChatViewModel newInstance(SupportChatRepository repository) {
    return new SupportChatViewModel(repository);
  }
}
