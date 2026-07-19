package com.safenest.child.monitoring.device;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.firebase.FirebaseRepository;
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
public final class NetworkMonitor_Factory implements Factory<NetworkMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public NetworkMonitor_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public NetworkMonitor get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get(), dbProvider.get(), dataStoreProvider.get());
  }

  public static NetworkMonitor_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new NetworkMonitor_Factory(contextProvider, firebaseRepoProvider, dbProvider, dataStoreProvider);
  }

  public static NetworkMonitor newInstance(Context context, FirebaseRepository firebaseRepo,
      SafeNestDatabase db, DataStoreManager dataStore) {
    return new NetworkMonitor(context, firebaseRepo, db, dataStore);
  }
}
