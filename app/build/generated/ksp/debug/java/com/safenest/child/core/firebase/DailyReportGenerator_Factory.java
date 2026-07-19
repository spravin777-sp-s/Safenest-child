package com.safenest.child.core.firebase;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class DailyReportGenerator_Factory implements Factory<DailyReportGenerator> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public DailyReportGenerator_Factory(Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<SafeNestDatabase> dbProvider, Provider<DataStoreManager> dataStoreProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public DailyReportGenerator get() {
    return newInstance(firebaseRepoProvider.get(), dbProvider.get(), dataStoreProvider.get());
  }

  public static DailyReportGenerator_Factory create(
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new DailyReportGenerator_Factory(firebaseRepoProvider, dbProvider, dataStoreProvider);
  }

  public static DailyReportGenerator newInstance(FirebaseRepository firebaseRepo,
      SafeNestDatabase db, DataStoreManager dataStore) {
    return new DailyReportGenerator(firebaseRepo, db, dataStore);
  }
}
