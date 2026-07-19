package com.safenest.child.core.commands.handlers;

import com.safenest.child.core.enforcement.RulesManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class UpdateRulesCommandHandler_Factory implements Factory<UpdateRulesCommandHandler> {
  private final Provider<RulesManager> rulesManagerProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public UpdateRulesCommandHandler_Factory(Provider<RulesManager> rulesManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    this.rulesManagerProvider = rulesManagerProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  @Override
  public UpdateRulesCommandHandler get() {
    return newInstance(rulesManagerProvider.get(), firebaseRepoProvider.get());
  }

  public static UpdateRulesCommandHandler_Factory create(
      Provider<RulesManager> rulesManagerProvider,
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new UpdateRulesCommandHandler_Factory(rulesManagerProvider, firebaseRepoProvider);
  }

  public static UpdateRulesCommandHandler newInstance(RulesManager rulesManager,
      FirebaseRepository firebaseRepo) {
    return new UpdateRulesCommandHandler(rulesManager, firebaseRepo);
  }
}
