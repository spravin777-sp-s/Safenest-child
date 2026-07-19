package com.safenest.child.core.firebase;

import com.safenest.child.core.data.DataStoreManager;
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
public final class FirebaseRepository_Factory implements Factory<FirebaseRepository> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public FirebaseRepository_Factory(Provider<FirebaseManager> firebaseProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.firebaseProvider = firebaseProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public FirebaseRepository get() {
    return newInstance(firebaseProvider.get(), dataStoreProvider.get());
  }

  public static FirebaseRepository_Factory create(Provider<FirebaseManager> firebaseProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new FirebaseRepository_Factory(firebaseProvider, dataStoreProvider);
  }

  public static FirebaseRepository newInstance(FirebaseManager firebase,
      DataStoreManager dataStore) {
    return new FirebaseRepository(firebase, dataStore);
  }
}
