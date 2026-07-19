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
public final class ScreenCaptureManager_Factory implements Factory<ScreenCaptureManager> {
  private final Provider<Context> contextProvider;

  public ScreenCaptureManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ScreenCaptureManager get() {
    return newInstance(contextProvider.get());
  }

  public static ScreenCaptureManager_Factory create(Provider<Context> contextProvider) {
    return new ScreenCaptureManager_Factory(contextProvider);
  }

  public static ScreenCaptureManager newInstance(Context context) {
    return new ScreenCaptureManager(context);
  }
}
