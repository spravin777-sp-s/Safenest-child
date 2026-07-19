package com.safenest.child.core.enforcement;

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
public final class AppBlockerOverlay_Factory implements Factory<AppBlockerOverlay> {
  private final Provider<Context> contextProvider;

  public AppBlockerOverlay_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AppBlockerOverlay get() {
    return newInstance(contextProvider.get());
  }

  public static AppBlockerOverlay_Factory create(Provider<Context> contextProvider) {
    return new AppBlockerOverlay_Factory(contextProvider);
  }

  public static AppBlockerOverlay newInstance(Context context) {
    return new AppBlockerOverlay(context);
  }
}
