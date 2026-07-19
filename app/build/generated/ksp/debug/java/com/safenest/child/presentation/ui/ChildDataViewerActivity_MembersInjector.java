package com.safenest.child.presentation.ui;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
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
public final class ChildDataViewerActivity_MembersInjector implements MembersInjector<ChildDataViewerActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  public ChildDataViewerActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider,
      Provider<SafeNestDatabase> dbProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.dbProvider = dbProvider;
  }

  public static MembersInjector<ChildDataViewerActivity> create(
      Provider<DataStoreManager> dataStoreProvider, Provider<SafeNestDatabase> dbProvider) {
    return new ChildDataViewerActivity_MembersInjector(dataStoreProvider, dbProvider);
  }

  @Override
  public void injectMembers(ChildDataViewerActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
    injectDb(instance, dbProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildDataViewerActivity.dataStore")
  public static void injectDataStore(ChildDataViewerActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildDataViewerActivity.db")
  public static void injectDb(ChildDataViewerActivity instance, SafeNestDatabase db) {
    instance.db = db;
  }
}
