package com.safenest.child.schedule;

import android.content.Context;
import androidx.work.WorkerParameters;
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
public final class ScheduleWorker_Factory {
  private final Provider<ScheduleRepository> scheduleRepoProvider;

  public ScheduleWorker_Factory(Provider<ScheduleRepository> scheduleRepoProvider) {
    this.scheduleRepoProvider = scheduleRepoProvider;
  }

  public ScheduleWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, scheduleRepoProvider.get());
  }

  public static ScheduleWorker_Factory create(Provider<ScheduleRepository> scheduleRepoProvider) {
    return new ScheduleWorker_Factory(scheduleRepoProvider);
  }

  public static ScheduleWorker newInstance(Context context, WorkerParameters params,
      ScheduleRepository scheduleRepo) {
    return new ScheduleWorker(context, params, scheduleRepo);
  }
}
