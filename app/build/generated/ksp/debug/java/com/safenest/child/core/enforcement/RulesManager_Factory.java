package com.safenest.child.core.enforcement;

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
public final class RulesManager_Factory implements Factory<RulesManager> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<AppBlockerOverlay> appBlockerOverlayProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  public RulesManager_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<AppBlockerOverlay> appBlockerOverlayProvider,
      Provider<SafeNestDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.appBlockerOverlayProvider = appBlockerOverlayProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public RulesManager get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get(), dataStoreProvider.get(), appBlockerOverlayProvider.get(), dbProvider.get());
  }

  public static RulesManager_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<AppBlockerOverlay> appBlockerOverlayProvider,
      Provider<SafeNestDatabase> dbProvider) {
    return new RulesManager_Factory(contextProvider, firebaseRepoProvider, dataStoreProvider, appBlockerOverlayProvider, dbProvider);
  }

  public static RulesManager newInstance(Context context, FirebaseRepository firebaseRepo,
      DataStoreManager dataStore, AppBlockerOverlay appBlockerOverlay, SafeNestDatabase db) {
    return new RulesManager(context, firebaseRepo, dataStore, appBlockerOverlay, db);
  }
}
