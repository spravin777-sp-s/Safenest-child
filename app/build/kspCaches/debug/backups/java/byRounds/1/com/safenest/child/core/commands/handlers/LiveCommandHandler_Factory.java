package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.capture.AudioRecordManager;
import com.safenest.child.core.capture.CameraCaptureManager;
import com.safenest.child.core.capture.ScreenCaptureManager;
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
public final class LiveCommandHandler_Factory implements Factory<LiveCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<CameraCaptureManager> cameraCaptureManagerProvider;

  private final Provider<ScreenCaptureManager> screenCaptureManagerProvider;

  private final Provider<AudioRecordManager> audioRecordManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public LiveCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      Provider<AudioRecordManager> audioRecordManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.cameraCaptureManagerProvider = cameraCaptureManagerProvider;
    this.screenCaptureManagerProvider = screenCaptureManagerProvider;
    this.audioRecordManagerProvider = audioRecordManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public LiveCommandHandler get() {
    return newInstance(contextProvider.get(), cameraCaptureManagerProvider.get(), screenCaptureManagerProvider.get(), audioRecordManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepoProvider.get());
  }

  public static LiveCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      Provider<AudioRecordManager> audioRecordManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new LiveCommandHandler_Factory(contextProvider, cameraCaptureManagerProvider, screenCaptureManagerProvider, audioRecordManagerProvider, cloudinaryManagerProvider, firebaseRepoProvider);
  }

  public static LiveCommandHandler newInstance(Context context,
      CameraCaptureManager cameraCaptureManager, ScreenCaptureManager screenCaptureManager,
      AudioRecordManager audioRecordManager, CloudinaryManager cloudinaryManager,
      FirebaseRepository firebaseRepo) {
    return new LiveCommandHandler(context, cameraCaptureManager, screenCaptureManager, audioRecordManager, cloudinaryManager, firebaseRepo);
  }
}
