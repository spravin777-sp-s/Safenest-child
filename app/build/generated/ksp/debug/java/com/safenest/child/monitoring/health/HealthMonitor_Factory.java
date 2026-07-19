package com.safenest.child.monitoring.health;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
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
public final class HealthMonitor_Factory implements Factory<HealthMonitor> {
  private final Provider<Context> contextProvider;

  public HealthMonitor_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public HealthMonitor get() {
    return newInstance(contextProvider.get());
  }

  public static HealthMonitor_Factory create(Provider<Context> contextProvider) {
    return new HealthMonitor_Factory(contextProvider);
  }

  public static HealthMonitor newInstance(Context context) {
    return new HealthMonitor(context);
  }
}
