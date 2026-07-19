package com.safenest.child.presentation.ui;

import com.safenest.child.alerts.SosManager;
import com.safenest.child.core.data.DataStoreManager;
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
public final class ChildStatusActivity_MembersInjector implements MembersInjector<ChildStatusActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<SosManager> sosManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepositoryProvider;

  public ChildStatusActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider,
      Provider<SosManager> sosManagerProvider,
      Provider<FirebaseRepository> firebaseRepositoryProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.sosManagerProvider = sosManagerProvider;
    this.firebaseRepositoryProvider = firebaseRepositoryProvider;
  }

  public static MembersInjector<ChildStatusActivity> create(
      Provider<DataStoreManager> dataStoreProvider, Provider<SosManager> sosManagerProvider,
      Provider<FirebaseRepository> firebaseRepositoryProvider) {
    return new ChildStatusActivity_MembersInjector(dataStoreProvider, sosManagerProvider, firebaseRepositoryProvider);
  }

  @Override
  public void injectMembers(ChildStatusActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
    injectSosManager(instance, sosManagerProvider.get());
    injectFirebaseRepository(instance, firebaseRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildStatusActivity.dataStore")
  public static void injectDataStore(ChildStatusActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildStatusActivity.sosManager")
  public static void injectSosManager(ChildStatusActivity instance, SosManager sosManager) {
    instance.sosManager = sosManager;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildStatusActivity.firebaseRepository")
  public static void injectFirebaseRepository(ChildStatusActivity instance,
      FirebaseRepository firebaseRepository) {
    instance.firebaseRepository = firebaseRepository;
  }
}
