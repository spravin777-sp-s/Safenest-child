package com.safenest.child.core.commands.handlers;

import com.safenest.child.core.firebase.FirebaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class ScreenRecordCommandHandler_Factory implements Factory<ScreenRecordCommandHandler> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ScreenRecordCommandHandler_Factory(Provider<FirebaseRepository> firebaseRepoProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ScreenRecordCommandHandler get() {
    return newInstance(firebaseRepoProvider.get());
  }

  public static ScreenRecordCommandHandler_Factory create(
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ScreenRecordCommandHandler_Factory(firebaseRepoProvider);
  }

  public static ScreenRecordCommandHandler newInstance(FirebaseRepository firebaseRepo) {
    return new ScreenRecordCommandHandler(firebaseRepo);
  }
}
