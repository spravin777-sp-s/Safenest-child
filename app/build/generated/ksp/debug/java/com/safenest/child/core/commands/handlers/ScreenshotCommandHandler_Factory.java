package com.safenest.child.core.commands.handlers;

import android.content.Context;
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
public final class ScreenshotCommandHandler_Factory implements Factory<ScreenshotCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<ScreenCaptureManager> screenCaptureManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public ScreenshotCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.screenCaptureManagerProvider = screenCaptureManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public ScreenshotCommandHandler get() {
    return newInstance(contextProvider.get(), screenCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepoProvider.get());
  }

  public static ScreenshotCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new ScreenshotCommandHandler_Factory(contextProvider, screenCaptureManagerProvider, cloudinaryManagerProvider, firebaseRepoProvider);
  }

  public static ScreenshotCommandHandler newInstance(Context context,
      ScreenCaptureManager screenCaptureManager, CloudinaryManager cloudinaryManager,
      FirebaseRepository firebaseRepo) {
    return new ScreenshotCommandHandler(context, screenCaptureManager, cloudinaryManager, firebaseRepo);
  }
}
