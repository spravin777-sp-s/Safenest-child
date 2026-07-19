package com.safenest.child.core.services;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.enforcement.KeywordDetector;
import com.safenest.child.core.enforcement.RulesManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.monitoring.search.SearchMonitor;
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
public final class SafeNestAccessibilityService_MembersInjector implements MembersInjector<SafeNestAccessibilityService> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<KeywordDetector> keywordDetectorProvider;

  private final Provider<RulesManager> rulesManagerProvider;

  private final Provider<SearchMonitor> searchMonitorProvider;

  public SafeNestAccessibilityService_MembersInjector(
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<KeywordDetector> keywordDetectorProvider,
      Provider<RulesManager> rulesManagerProvider, Provider<SearchMonitor> searchMonitorProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.keywordDetectorProvider = keywordDetectorProvider;
    this.rulesManagerProvider = rulesManagerProvider;
    this.searchMonitorProvider = searchMonitorProvider;
  }

  public static MembersInjector<SafeNestAccessibilityService> create(
      Provider<FirebaseRepository> firebaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<KeywordDetector> keywordDetectorProvider,
      Provider<RulesManager> rulesManagerProvider, Provider<SearchMonitor> searchMonitorProvider) {
    return new SafeNestAccessibilityService_MembersInjector(firebaseRepoProvider, dbProvider, dataStoreProvider, keywordDetectorProvider, rulesManagerProvider, searchMonitorProvider);
  }

  @Override
  public void injectMembers(SafeNestAccessibilityService instance) {
    injectFirebaseRepo(instance, firebaseRepoProvider.get());
    injectDb(instance, dbProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
    injectKeywordDetector(instance, keywordDetectorProvider.get());
    injectRulesManager(instance, rulesManagerProvider.get());
    injectSearchMonitor(instance, searchMonitorProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestAccessibilityService.firebaseRepo")
  public static void injectFirebaseRepo(SafeNestAccessibilityService instance,
      FirebaseRepository firebaseRepo) {
    instance.firebaseRepo = firebaseRepo;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestAccessibilityService.db")
  public static void injectDb(SafeNestAccessibilityService instance, SafeNestDatabase db) {
    instance.db = db;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestAccessibilityService.dataStore")
  public static void injectDataStore(SafeNestAccessibilityService instance,
      DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestAccessibilityService.keywordDetector")
  public static void injectKeywordDetector(SafeNestAccessibilityService instance,
      KeywordDetector keywordDetector) {
    instance.keywordDetector = keywordDetector;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestAccessibilityService.rulesManager")
  public static void injectRulesManager(SafeNestAccessibilityService instance,
      RulesManager rulesManager) {
    instance.rulesManager = rulesManager;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestAccessibilityService.searchMonitor")
  public static void injectSearchMonitor(SafeNestAccessibilityService instance,
      SearchMonitor searchMonitor) {
    instance.searchMonitor = searchMonitor;
  }
}
