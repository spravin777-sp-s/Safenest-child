package com.safenest.child.monitoring.device;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.core.storage.FirebaseStorageManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AppInstallMonitor_Factory implements Factory<AppInstallMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<FirebaseStorageManager> storageManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public AppInstallMonitor_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<FirebaseStorageManager> storageManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.storageManagerProvider = storageManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public AppInstallMonitor get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get(), storageManagerProvider.get(), dataStoreProvider.get());
  }

  public static AppInstallMonitor_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<FirebaseStorageManager> storageManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new AppInstallMonitor_Factory(contextProvider, firebaseRepoProvider, storageManagerProvider, dataStoreProvider);
  }

  public static AppInstallMonitor newInstance(Context context, FirebaseRepository firebaseRepo,
      FirebaseStorageManager storageManager, DataStoreManager dataStore) {
    return new AppInstallMonitor(context, firebaseRepo, storageManager, dataStore);
  }
}
