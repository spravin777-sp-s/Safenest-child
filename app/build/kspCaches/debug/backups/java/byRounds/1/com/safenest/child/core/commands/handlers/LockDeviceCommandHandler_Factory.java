package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.firebase.FirebaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class LockDeviceCommandHandler_Factory implements Factory<LockDeviceCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public LockDeviceCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public LockDeviceCommandHandler get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get());
  }

  public static LockDeviceCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new LockDeviceCommandHandler_Factory(contextProvider, firebaseRepoProvider);
  }

  public static LockDeviceCommandHandler newInstance(Context context,
      FirebaseRepository firebaseRepo) {
    return new LockDeviceCommandHandler(context, firebaseRepo);
  }
}
