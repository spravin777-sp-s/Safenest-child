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
public final class SendAlertCommandHandler_Factory implements Factory<SendAlertCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public SendAlertCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public SendAlertCommandHandler get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get());
  }

  public static SendAlertCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new SendAlertCommandHandler_Factory(contextProvider, firebaseRepoProvider);
  }

  public static SendAlertCommandHandler newInstance(Context context,
      FirebaseRepository firebaseRepo) {
    return new SendAlertCommandHandler(context, firebaseRepo);
  }
}
