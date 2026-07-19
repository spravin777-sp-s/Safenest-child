package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.capture.AudioRecordManager;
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
public final class ScheduledAmbientCommandHandler_Factory implements Factory<ScheduledAmbientCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<AudioRecordManager> audioRecordManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ScheduledAmbientCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<AudioRecordManager> audioRecordManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.audioRecordManagerProvider = audioRecordManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ScheduledAmbientCommandHandler get() {
    return newInstance(contextProvider.get(), audioRecordManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepoProvider.get());
  }

  public static ScheduledAmbientCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<AudioRecordManager> audioRecordManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ScheduledAmbientCommandHandler_Factory(contextProvider, audioRecordManagerProvider, cloudinaryManagerProvider, firebaseRepoProvider);
  }

  public static ScheduledAmbientCommandHandler newInstance(Context context,
      AudioRecordManager audioRecordManager, CloudinaryManager cloudinaryManager,
      FirebaseRepository firebaseRepo) {
    return new ScheduledAmbientCommandHandler(context, audioRecordManager, cloudinaryManager, firebaseRepo);
  }
}
