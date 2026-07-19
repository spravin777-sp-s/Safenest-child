package com.safenest.child.schedule;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.data.repository.schedule.ScheduleRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class ScheduleSyncWorker_Factory {
  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<ScheduleRepository> scheduleRepoProvider;

  public ScheduleSyncWorker_Factory(Provider<DataStoreManager> dataStoreProvider,
      Provider<ScheduleRepository> scheduleRepoProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.scheduleRepoProvider = scheduleRepoProvider;
  }

  public ScheduleSyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dataStoreProvider.get(), scheduleRepoProvider.get());
  }

  public static ScheduleSyncWorker_Factory create(Provider<DataStoreManager> dataStoreProvider,
      Provider<ScheduleRepository> scheduleRepoProvider) {
    return new ScheduleSyncWorker_Factory(dataStoreProvider, scheduleRepoProvider);
  }

  public static ScheduleSyncWorker newInstance(Context context, WorkerParameters params,
      DataStoreManager dataStore, ScheduleRepository scheduleRepo) {
    return new ScheduleSyncWorker(context, params, dataStore, scheduleRepo);
  }
}
