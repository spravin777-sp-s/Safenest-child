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
public final class DataUploadWorker_AssistedFactory_Impl implements DataUploadWorker_AssistedFactory {
  private final DataUploadWorker_Factory delegateFactory;

  DataUploadWorker_AssistedFactory_Impl(DataUploadWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public DataUploadWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<DataUploadWorker_AssistedFactory> create(
      DataUploadWorker_Factory delegateFactory) {
    return InstanceFactory.create(new DataUploadWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<DataUploadWorker_AssistedFactory> createFactoryProvider(
      DataUploadWorker_Factory delegateFactory) {
    return InstanceFactory.create(new DataUploadWorker_AssistedFactory_Impl(delegateFactory));
  }
}
