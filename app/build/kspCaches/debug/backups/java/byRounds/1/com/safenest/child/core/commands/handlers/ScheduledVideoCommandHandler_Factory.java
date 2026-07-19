package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.data.remote.CloudinaryManager;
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
public final class ScheduledVideoCommandHandler_Factory implements Factory<ScheduledVideoCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ScheduledVideoCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ScheduledVideoCommandHandler get() {
    return newInstance(contextProvider.get(), cloudinaryManagerProvider.get(), firebaseRepoProvider.get());
  }

  public static ScheduledVideoCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ScheduledVideoCommandHandler_Factory(contextProvider, cloudinaryManagerProvider, firebaseRepoProvider);
  }

  public static ScheduledVideoCommandHandler newInstance(Context context,
      CloudinaryManager cloudinaryManager, FirebaseRepository firebaseRepo) {
    return new ScheduledVideoCommandHandler(context, cloudinaryManager, firebaseRepo);
  }
}
