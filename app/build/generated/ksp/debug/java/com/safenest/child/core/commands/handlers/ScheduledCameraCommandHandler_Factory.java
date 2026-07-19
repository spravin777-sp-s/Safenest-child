package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.capture.CameraCaptureManager;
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
public final class ScheduledCameraCommandHandler_Factory implements Factory<ScheduledCameraCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<CameraCaptureManager> cameraCaptureManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ScheduledCameraCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.cameraCaptureManagerProvider = cameraCaptureManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ScheduledCameraCommandHandler get() {
    return newInstance(contextProvider.get(), cameraCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepoProvider.get());
  }

  public static ScheduledCameraCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ScheduledCameraCommandHandler_Factory(contextProvider, cameraCaptureManagerProvider, cloudinaryManagerProvider, firebaseRepoProvider);
  }

  public static ScheduledCameraCommandHandler newInstance(Context context,
      CameraCaptureManager cameraCaptureManager, CloudinaryManager cloudinaryManager,
      FirebaseRepository firebaseRepo) {
    return new ScheduledCameraCommandHandler(context, cameraCaptureManager, cloudinaryManager, firebaseRepo);
  }
}
