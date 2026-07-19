package com.safenest.child.schedule;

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
public final class ScheduleSyncWorker_AssistedFactory_Impl implements ScheduleSyncWorker_AssistedFactory {
  private final ScheduleSyncWorker_Factory delegateFactory;

  ScheduleSyncWorker_AssistedFactory_Impl(ScheduleSyncWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public ScheduleSyncWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<ScheduleSyncWorker_AssistedFactory> create(
      ScheduleSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new ScheduleSyncWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<ScheduleSyncWorker_AssistedFactory> createFactoryProvider(
      ScheduleSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new ScheduleSyncWorker_AssistedFactory_Impl(delegateFactory));
  }
}
