package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BlockInternetCommandHandler_Factory implements Factory<BlockInternetCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public BlockInternetCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public BlockInternetCommandHandler get() {
    return newInstance(contextProvider.get(), dataStoreProvider.get(), firebaseRepoProvider.get());
  }

  public static BlockInternetCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new BlockInternetCommandHandler_Factory(contextProvider, dataStoreProvider, firebaseRepoProvider);
  }

  public static BlockInternetCommandHandler newInstance(Context context, DataStoreManager dataStore,
      FirebaseRepository firebaseRepo) {
    return new BlockInternetCommandHandler(context, dataStore, firebaseRepo);
  }
}
