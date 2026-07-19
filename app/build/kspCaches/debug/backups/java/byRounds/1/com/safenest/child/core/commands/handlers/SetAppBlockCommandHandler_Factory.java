package com.safenest.child.core.commands.handlers;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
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
public final class SetAppBlockCommandHandler_Factory implements Factory<SetAppBlockCommandHandler> {
  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public SetAppBlockCommandHandler_Factory(Provider<DataStoreManager> dataStoreProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public SetAppBlockCommandHandler get() {
    return newInstance(dataStoreProvider.get(), firebaseRepoProvider.get());
  }

  public static SetAppBlockCommandHandler_Factory create(
      Provider<DataStoreManager> dataStoreProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new SetAppBlockCommandHandler_Factory(dataStoreProvider, firebaseRepoProvider);
  }

  public static SetAppBlockCommandHandler newInstance(DataStoreManager dataStore,
      FirebaseRepository firebaseRepo) {
    return new SetAppBlockCommandHandler(dataStore, firebaseRepo);
  }
}
