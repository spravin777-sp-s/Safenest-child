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
public final class PlaySoundCommandHandler_Factory implements Factory<PlaySoundCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public PlaySoundCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public PlaySoundCommandHandler get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get());
  }

  public static PlaySoundCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new PlaySoundCommandHandler_Factory(contextProvider, firebaseRepoProvider);
  }

  public static PlaySoundCommandHandler newInstance(Context context,
      FirebaseRepository firebaseRepo) {
    return new PlaySoundCommandHandler(context, firebaseRepo);
  }
}
