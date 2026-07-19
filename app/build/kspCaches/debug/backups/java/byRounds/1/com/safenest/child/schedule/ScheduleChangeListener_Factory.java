package com.safenest.child.schedule;

import com.safenest.child.data.repository.schedule.ScheduleRepository;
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
public final class ScheduleChangeListener_Factory implements Factory<ScheduleChangeListener> {
  private final Provider<ScheduleRepository> repoProvider;

  public ScheduleChangeListener_Factory(Provider<ScheduleRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public ScheduleChangeListener get() {
    return newInstance(repoProvider.get());
  }

  public static ScheduleChangeListener_Factory create(Provider<ScheduleRepository> repoProvider) {
    return new ScheduleChangeListener_Factory(repoProvider);
  }

  public static ScheduleChangeListener newInstance(ScheduleRepository repo) {
    return new ScheduleChangeListener(repo);
  }
}
