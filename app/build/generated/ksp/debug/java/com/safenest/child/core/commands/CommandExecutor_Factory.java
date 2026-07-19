package com.safenest.child.core.commands;

import com.safenest.child.core.firebase.FirebaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Map;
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
public final class CommandExecutor_Factory implements Factory<CommandExecutor> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<Map<String, CommandHandler>> commandHandlersProvider;

  public CommandExecutor_Factory(Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<Map<String, CommandHandler>> commandHandlersProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.commandHandlersProvider = commandHandlersProvider;
  }

  @Override
  public CommandExecutor get() {
    return newInstance(firebaseRepoProvider.get(), commandHandlersProvider.get());
  }

  public static CommandExecutor_Factory create(Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<Map<String, CommandHandler>> commandHandlersProvider) {
    return new CommandExecutor_Factory(firebaseRepoProvider, commandHandlersProvider);
  }

  public static CommandExecutor newInstance(FirebaseRepository firebaseRepo,
      Map<String, CommandHandler> commandHandlers) {
    return new CommandExecutor(firebaseRepo, commandHandlers);
  }
}
