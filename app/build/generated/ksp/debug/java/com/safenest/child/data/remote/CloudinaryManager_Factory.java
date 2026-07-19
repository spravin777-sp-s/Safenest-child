package com.safenest.child.data.remote;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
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
public final class CloudinaryManager_Factory implements Factory<CloudinaryManager> {
  private final Provider<Context> contextProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  public CloudinaryManager_Factory(Provider<Context> contextProvider,
      Provider<DataStoreManager> dataStoreProvider, Provider<SafeNestDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public CloudinaryManager get() {
    return newInstance(contextProvider.get(), dataStoreProvider.get(), dbProvider.get());
  }

  public static CloudinaryManager_Factory create(Provider<Context> contextProvider,
      Provider<DataStoreManager> dataStoreProvider, Provider<SafeNestDatabase> dbProvider) {
    return new CloudinaryManager_Factory(contextProvider, dataStoreProvider, dbProvider);
  }

  public static CloudinaryManager newInstance(Context context, DataStoreManager dataStore,
      SafeNestDatabase db) {
    return new CloudinaryManager(context, dataStore, db);
  }
}
