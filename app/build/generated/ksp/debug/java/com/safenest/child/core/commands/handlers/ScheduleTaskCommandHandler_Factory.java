package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.commands.CommandExecutor;
import com.safenest.child.core.firebase.FirebaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class ScheduleTaskCommandHandler_Factory implements Factory<ScheduleTaskCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<CommandExecutor> commandExecutorProvider;

  public ScheduleTaskCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<CommandExecutor> commandExecutorProvider) {
    this.contextProvider = contextProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.commandExecutorProvider = commandExecutorProvider;
  }

  @Override
  public ScheduleTaskCommandHandler get() {
    return newInstance(contextProvider.get(), firebaseRepoProvider.get(), commandExecutorProvider);
  }

  public static ScheduleTaskCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<CommandExecutor> commandExecutorProvider) {
    return new ScheduleTaskCommandHandler_Factory(contextProvider, firebaseRepoProvider, commandExecutorProvider);
  }

  public static ScheduleTaskCommandHandler newInstance(Context context,
      FirebaseRepository firebaseRepo, Provider<CommandExecutor> commandExecutorProvider) {
    return new ScheduleTaskCommandHandler(context, firebaseRepo, commandExecutorProvider);
  }
}
