package com.safenest.child.core.enforcement;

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
public final class SafeNestVpnService_MembersInjector implements MembersInjector<SafeNestVpnService> {
  private final Provider<RulesManager> rulesManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public SafeNestVpnService_MembersInjector(Provider<RulesManager> rulesManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.rulesManagerProvider = rulesManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<SafeNestVpnService> create(
      Provider<RulesManager> rulesManagerProvider, Provider<DataStoreManager> dataStoreProvider) {
    return new SafeNestVpnService_MembersInjector(rulesManagerProvider, dataStoreProvider);
  }

  @Override
  public void injectMembers(SafeNestVpnService instance) {
    injectRulesManager(instance, rulesManagerProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.enforcement.SafeNestVpnService.rulesManager")
  public static void injectRulesManager(SafeNestVpnService instance, RulesManager rulesManager) {
    instance.rulesManager = rulesManager;
  }

  @InjectedFieldSignature("com.safenest.child.core.enforcement.SafeNestVpnService.dataStore")
  public static void injectDataStore(SafeNestVpnService instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
