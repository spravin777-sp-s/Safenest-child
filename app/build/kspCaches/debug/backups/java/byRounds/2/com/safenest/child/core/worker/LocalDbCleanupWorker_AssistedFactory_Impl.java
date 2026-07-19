package com.safenest.child.core.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class LocalDbCleanupWorker_AssistedFactory_Impl implements LocalDbCleanupWorker_AssistedFactory {
  private final LocalDbCleanupWorker_Factory delegateFactory;

  LocalDbCleanupWorker_AssistedFactory_Impl(LocalDbCleanupWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public LocalDbCleanupWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<LocalDbCleanupWorker_AssistedFactory> create(
      LocalDbCleanupWorker_Factory delegateFactory) {
    return InstanceFactory.create(new LocalDbCleanupWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<LocalDbCleanupWorker_AssistedFactory> createFactoryProvider(
      LocalDbCleanupWorker_Factory delegateFactory) {
    return InstanceFactory.create(new LocalDbCleanupWorker_AssistedFactory_Impl(delegateFactory));
  }
}
