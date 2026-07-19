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
public final class PermissionsWizardActivity_MembersInjector implements MembersInjector<PermissionsWizardActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  public PermissionsWizardActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<PermissionsWizardActivity> create(
      Provider<DataStoreManager> dataStoreProvider) {
    return new PermissionsWizardActivity_MembersInjector(dataStoreProvider);
  }

  @Override
  public void injectMembers(PermissionsWizardActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.PermissionsWizardActivity.dataStore")
  public static void injectDataStore(PermissionsWizardActivity instance,
      DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
