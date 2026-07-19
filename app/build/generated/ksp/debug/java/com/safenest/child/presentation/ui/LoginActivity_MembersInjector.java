package com.safenest.child.presentation.ui;

import com.safenest.child.core.data.DataStoreManager;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class LoginActivity_MembersInjector implements MembersInjector<LoginActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  public LoginActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<LoginActivity> create(
      Provider<DataStoreManager> dataStoreProvider) {
    return new LoginActivity_MembersInjector(dataStoreProvider);
  }

  @Override
  public void injectMembers(LoginActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.LoginActivity.dataStore")
  public static void injectDataStore(LoginActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
