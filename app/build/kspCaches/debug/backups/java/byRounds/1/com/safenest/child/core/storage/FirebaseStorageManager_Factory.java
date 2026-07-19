package com.safenest.child.core.storage;

import android.content.Context;
import com.safenest.child.data.remote.CloudinaryManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class FirebaseStorageManager_Factory implements Factory<FirebaseStorageManager> {
  private final Provider<Context> contextProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  public FirebaseStorageManager_Factory(Provider<Context> contextProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    this.contextProvider = contextProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
  }

  @Override
  public FirebaseStorageManager get() {
    return newInstance(contextProvider.get(), cloudinaryManagerProvider.get());
  }

  public static FirebaseStorageManager_Factory create(Provider<Context> contextProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    return new FirebaseStorageManager_Factory(contextProvider, cloudinaryManagerProvider);
  }

  public static FirebaseStorageManager newInstance(Context context,
      CloudinaryManager cloudinaryManager) {
    return new FirebaseStorageManager(context, cloudinaryManager);
  }
}
