package com.safenest.child.presentation.ui;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseManager;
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
public final class ConsentActivity_MembersInjector implements MembersInjector<ConsentActivity> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public ConsentActivity_MembersInjector(Provider<FirebaseManager> firebaseProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.firebaseProvider = firebaseProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<ConsentActivity> create(Provider<FirebaseManager> firebaseProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new ConsentActivity_MembersInjector(firebaseProvider, dataStoreProvider);
  }

  @Override
  public void injectMembers(ConsentActivity instance) {
    injectFirebase(instance, firebaseProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ConsentActivity.firebase")
  public static void injectFirebase(ConsentActivity instance, FirebaseManager firebase) {
    instance.firebase = firebase;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ConsentActivity.dataStore")
  public static void injectDataStore(ConsentActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
