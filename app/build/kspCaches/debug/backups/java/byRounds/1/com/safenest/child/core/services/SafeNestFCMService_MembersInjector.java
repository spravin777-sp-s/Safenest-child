package com.safenest.child.core.services;

import com.safenest.child.core.commands.CommandExecutor;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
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
public final class SafeNestFCMService_MembersInjector implements MembersInjector<SafeNestFCMService> {
  private final Provider<CommandExecutor> commandExecutorProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public SafeNestFCMService_MembersInjector(Provider<CommandExecutor> commandExecutorProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.commandExecutorProvider = commandExecutorProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<SafeNestFCMService> create(
      Provider<CommandExecutor> commandExecutorProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new SafeNestFCMService_MembersInjector(commandExecutorProvider, firebaseRepoProvider, dataStoreProvider);
  }

  @Override
  public void injectMembers(SafeNestFCMService instance) {
    injectCommandExecutor(instance, commandExecutorProvider.get());
    injectFirebaseRepo(instance, firebaseRepoProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestFCMService.commandExecutor")
  public static void injectCommandExecutor(SafeNestFCMService instance,
      CommandExecutor commandExecutor) {
    instance.commandExecutor = commandExecutor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestFCMService.firebaseRepo")
  public static void injectFirebaseRepo(SafeNestFCMService instance,
      FirebaseRepository firebaseRepo) {
    instance.firebaseRepo = firebaseRepo;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestFCMService.dataStore")
  public static void injectDataStore(SafeNestFCMService instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
