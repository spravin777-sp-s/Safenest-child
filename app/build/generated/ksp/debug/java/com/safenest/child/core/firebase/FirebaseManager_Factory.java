package com.safenest.child.core.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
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
public final class FirebaseManager_Factory implements Factory<FirebaseManager> {
  private final Provider<FirebaseAuth> authProvider;

  private final Provider<FirebaseFirestore> firestoreProvider;

  private final Provider<FirebaseDatabase> realtimeDbProvider;

  private final Provider<FirebaseStorage> storageProvider;

  private final Provider<FirebaseMessaging> messagingProvider;

  public FirebaseManager_Factory(Provider<FirebaseAuth> authProvider,
      Provider<FirebaseFirestore> firestoreProvider, Provider<FirebaseDatabase> realtimeDbProvider,
      Provider<FirebaseStorage> storageProvider, Provider<FirebaseMessaging> messagingProvider) {
    this.authProvider = authProvider;
    this.firestoreProvider = firestoreProvider;
    this.realtimeDbProvider = realtimeDbProvider;
    this.storageProvider = storageProvider;
    this.messagingProvider = messagingProvider;
  }

  @Override
  public FirebaseManager get() {
    return newInstance(authProvider.get(), firestoreProvider.get(), realtimeDbProvider.get(), storageProvider.get(), messagingProvider.get());
  }

  public static FirebaseManager_Factory create(Provider<FirebaseAuth> authProvider,
      Provider<FirebaseFirestore> firestoreProvider, Provider<FirebaseDatabase> realtimeDbProvider,
      Provider<FirebaseStorage> storageProvider, Provider<FirebaseMessaging> messagingProvider) {
    return new FirebaseManager_Factory(authProvider, firestoreProvider, realtimeDbProvider, storageProvider, messagingProvider);
  }

  public static FirebaseManager newInstance(FirebaseAuth auth, FirebaseFirestore firestore,
      FirebaseDatabase realtimeDb, FirebaseStorage storage, FirebaseMessaging messaging) {
    return new FirebaseManager(auth, firestore, realtimeDb, storage, messaging);
  }
}
