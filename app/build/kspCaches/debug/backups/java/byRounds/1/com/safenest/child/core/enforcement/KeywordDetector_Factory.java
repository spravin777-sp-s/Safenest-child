package com.safenest.child.core.enforcement;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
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
public final class KeywordDetector_Factory implements Factory<KeywordDetector> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public KeywordDetector_Factory(Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public KeywordDetector get() {
    return newInstance(firebaseRepoProvider.get(), dataStoreProvider.get());
  }

  public static KeywordDetector_Factory create(Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new KeywordDetector_Factory(firebaseRepoProvider, dataStoreProvider);
  }

  public static KeywordDetector newInstance(FirebaseRepository firebaseRepo,
      DataStoreManager dataStore) {
    return new KeywordDetector(firebaseRepo, dataStore);
  }
}
