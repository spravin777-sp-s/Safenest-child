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
public final class ForceSyncCommandHandler_Factory implements Factory<ForceSyncCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ForceSyncCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ForceSyncCommandHandler get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get());
  }

  public static ForceSyncCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ForceSyncCommandHandler_Factory(contextProvider, firebaseRepoProvider);
  }

  public static ForceSyncCommandHandler newInstance(Context context,
      FirebaseRepository firebaseRepo) {
    return new ForceSyncCommandHandler(context, firebaseRepo);
  }
}
