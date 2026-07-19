package com.safenest.child.core.capture;

import android.content.Context;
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
public final class CameraCaptureManager_Factory implements Factory<CameraCaptureManager> {
  private final Provider<Context> contextProvider;

  public CameraCaptureManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public CameraCaptureManager get() {
    return newInstance(contextProvider.get());
  }

  public static CameraCaptureManager_Factory create(Provider<Context> contextProvider) {
    return new CameraCaptureManager_Factory(contextProvider);
  }

  public static CameraCaptureManager newInstance(Context context) {
    return new CameraCaptureManager(context);
  }
}
