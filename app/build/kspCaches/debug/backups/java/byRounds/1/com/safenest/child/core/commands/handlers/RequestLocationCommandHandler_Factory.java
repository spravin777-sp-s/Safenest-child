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
public final class RequestLocationCommandHandler_Factory implements Factory<RequestLocationCommandHandler> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public RequestLocationCommandHandler_Factory(Provider<FirebaseRepository> firebaseRepoProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public RequestLocationCommandHandler get() {
    return newInstance(firebaseRepoProvider.get());
  }

  public static RequestLocationCommandHandler_Factory create(
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new RequestLocationCommandHandler_Factory(firebaseRepoProvider);
  }

  public static RequestLocationCommandHandler newInstance(FirebaseRepository firebaseRepo) {
    return new RequestLocationCommandHandler(firebaseRepo);
  }
}
