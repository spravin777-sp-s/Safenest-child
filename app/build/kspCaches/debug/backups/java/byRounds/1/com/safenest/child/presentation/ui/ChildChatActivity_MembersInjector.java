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
public final class ChildChatActivity_MembersInjector implements MembersInjector<ChildChatActivity> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public ChildChatActivity_MembersInjector(Provider<FirebaseManager> firebaseProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.firebaseProvider = firebaseProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<ChildChatActivity> create(
      Provider<FirebaseManager> firebaseProvider, Provider<DataStoreManager> dataStoreProvider) {
    return new ChildChatActivity_MembersInjector(firebaseProvider, dataStoreProvider);
  }

  @Override
  public void injectMembers(ChildChatActivity instance) {
    injectFirebase(instance, firebaseProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildChatActivity.firebase")
  public static void injectFirebase(ChildChatActivity instance, FirebaseManager firebase) {
    instance.firebase = firebase;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildChatActivity.dataStore")
  public static void injectDataStore(ChildChatActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
