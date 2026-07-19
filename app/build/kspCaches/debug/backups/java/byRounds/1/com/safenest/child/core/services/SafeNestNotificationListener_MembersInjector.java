package com.safenest.child.core.services;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.enforcement.KeywordDetector;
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
public final class SafeNestNotificationListener_MembersInjector implements MembersInjector<SafeNestNotificationListener> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<KeywordDetector> keywordDetectorProvider;

  public SafeNestNotificationListener_MembersInjector(
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<KeywordDetector> keywordDetectorProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.keywordDetectorProvider = keywordDetectorProvider;
  }

  public static MembersInjector<SafeNestNotificationListener> create(
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<KeywordDetector> keywordDetectorProvider) {
    return new SafeNestNotificationListener_MembersInjector(firebaseRepoProvider, dbProvider, dataStoreProvider, keywordDetectorProvider);
  }

  @Override
  public void injectMembers(SafeNestNotificationListener instance) {
    injectFirebaseRepo(instance, firebaseRepoProvider.get());
    injectDb(instance, dbProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
    injectKeywordDetector(instance, keywordDetectorProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestNotificationListener.firebaseRepo")
  public static void injectFirebaseRepo(SafeNestNotificationListener instance,
      FirebaseRepository firebaseRepo) {
    instance.firebaseRepo = firebaseRepo;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestNotificationListener.db")
  public static void injectDb(SafeNestNotificationListener instance, SafeNestDatabase db) {
    instance.db = db;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestNotificationListener.dataStore")
  public static void injectDataStore(SafeNestNotificationListener instance,
      DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestNotificationListener.keywordDetector")
  public static void injectKeywordDetector(SafeNestNotificationListener instance,
      KeywordDetector keywordDetector) {
    instance.keywordDetector = keywordDetector;
  }
}
