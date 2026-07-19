package com.safenest.child.core.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.data.remote.CloudinaryManager;
import dagger.internal.DaggerGenerated;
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
public final class DataUploadWorker_Factory {
  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  public DataUploadWorker_Factory(Provider<SafeNestDatabase> dbProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    this.dbProvider = dbProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
  }

  public DataUploadWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dbProvider.get(), firebaseRepoProvider.get(), dataStoreProvider.get(), cloudinaryManagerProvider.get());
  }

  public static DataUploadWorker_Factory create(Provider<SafeNestDatabase> dbProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    return new DataUploadWorker_Factory(dbProvider, firebaseRepoProvider, dataStoreProvider, cloudinaryManagerProvider);
  }

  public static DataUploadWorker newInstance(Context context, WorkerParameters params,
      SafeNestDatabase db, FirebaseRepository firebaseRepo, DataStoreManager dataStore,
      CloudinaryManager cloudinaryManager) {
    return new DataUploadWorker(context, params, db, firebaseRepo, dataStore, cloudinaryManager);
  }
}
