package com.safenest.child.monitoring.contacts;

import android.content.Context;
import com.safenest.child.core.firebase.FirebaseRepository;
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
public final class ContactsSync_Factory implements Factory<ContactsSync> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ContactsSync_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ContactsSync get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get());
  }

  public static ContactsSync_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ContactsSync_Factory(contextProvider, firebaseRepoProvider);
  }

  public static ContactsSync newInstance(Context context, FirebaseRepository firebaseRepo) {
    return new ContactsSync(context, firebaseRepo);
  }
}
