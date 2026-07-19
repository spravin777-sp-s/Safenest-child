package com.safenest.child.core.services;

import com.safenest.child.core.commands.CommandExecutor;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.enforcement.RulesManager;
import com.safenest.child.core.firebase.FirebaseManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.monitoring.appusage.AppUsageMonitor;
import com.safenest.child.monitoring.calls.CallLogMonitor;
import com.safenest.child.monitoring.clipboard.ClipboardMonitor;
import com.safenest.child.monitoring.contacts.ContactsSync;
import com.safenest.child.monitoring.device.AppInstallMonitor;
import com.safenest.child.monitoring.device.BatteryMonitor;
import com.safenest.child.monitoring.device.BrowserHistoryMonitor;
import com.safenest.child.monitoring.device.DeviceEventMonitor;
import com.safenest.child.monitoring.device.NetworkMonitor;
import com.safenest.child.monitoring.location.LocationMonitor;
import com.safenest.child.monitoring.search.SearchMonitor;
import com.safenest.child.monitoring.sms.SmsMonitor;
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
public final class MainMonitoringService_MembersInjector implements MembersInjector<MainMonitoringService> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<LocationMonitor> locationMonitorProvider;

  private final Provider<AppUsageMonitor> appUsageMonitorProvider;

  private final Provider<SmsMonitor> smsMonitorProvider;

  private final Provider<CallLogMonitor> callLogMonitorProvider;

  private final Provider<DeviceEventMonitor> deviceEventMonitorProvider;

  private final Provider<ClipboardMonitor> clipboardMonitorProvider;

  private final Provider<SearchMonitor> searchMonitorProvider;

  private final Provider<RulesManager> rulesManagerProvider;

  private final Provider<CommandExecutor> commandExecutorProvider;

  private final Provider<ContactsSync> contactsSyncProvider;

  private final Provider<BatteryMonitor> batteryMonitorProvider;

  private final Provider<AppInstallMonitor> appInstallMonitorProvider;

  private final Provider<BrowserHistoryMonitor> browserHistoryMonitorProvider;

  private final Provider<NetworkMonitor> networkMonitorProvider;

  public MainMonitoringService_MembersInjector(Provider<FirebaseManager> firebaseProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<LocationMonitor> locationMonitorProvider,
      Provider<AppUsageMonitor> appUsageMonitorProvider, Provider<SmsMonitor> smsMonitorProvider,
      Provider<CallLogMonitor> callLogMonitorProvider,
      Provider<DeviceEventMonitor> deviceEventMonitorProvider,
      Provider<ClipboardMonitor> clipboardMonitorProvider,
      Provider<SearchMonitor> searchMonitorProvider, Provider<RulesManager> rulesManagerProvider,
      Provider<CommandExecutor> commandExecutorProvider,
      Provider<ContactsSync> contactsSyncProvider, Provider<BatteryMonitor> batteryMonitorProvider,
      Provider<AppInstallMonitor> appInstallMonitorProvider,
      Provider<BrowserHistoryMonitor> browserHistoryMonitorProvider,
      Provider<NetworkMonitor> networkMonitorProvider) {
    this.firebaseProvider = firebaseProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.locationMonitorProvider = locationMonitorProvider;
    this.appUsageMonitorProvider = appUsageMonitorProvider;
    this.smsMonitorProvider = smsMonitorProvider;
    this.callLogMonitorProvider = callLogMonitorProvider;
    this.deviceEventMonitorProvider = deviceEventMonitorProvider;
    this.clipboardMonitorProvider = clipboardMonitorProvider;
    this.searchMonitorProvider = searchMonitorProvider;
    this.rulesManagerProvider = rulesManagerProvider;
    this.commandExecutorProvider = commandExecutorProvider;
    this.contactsSyncProvider = contactsSyncProvider;
    this.batteryMonitorProvider = batteryMonitorProvider;
    this.appInstallMonitorProvider = appInstallMonitorProvider;
    this.browserHistoryMonitorProvider = browserHistoryMonitorProvider;
    this.networkMonitorProvider = networkMonitorProvider;
  }

  public static MembersInjector<MainMonitoringService> create(
      Provider<FirebaseManager> firebaseProvider, Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<LocationMonitor> locationMonitorProvider,
      Provider<AppUsageMonitor> appUsageMonitorProvider, Provider<SmsMonitor> smsMonitorProvider,
      Provider<CallLogMonitor> callLogMonitorProvider,
      Provider<DeviceEventMonitor> deviceEventMonitorProvider,
      Provider<ClipboardMonitor> clipboardMonitorProvider,
      Provider<SearchMonitor> searchMonitorProvider, Provider<RulesManager> rulesManagerProvider,
      Provider<CommandExecutor> commandExecutorProvider,
      Provider<ContactsSync> contactsSyncProvider, Provider<BatteryMonitor> batteryMonitorProvider,
      Provider<AppInstallMonitor> appInstallMonitorProvider,
      Provider<BrowserHistoryMonitor> browserHistoryMonitorProvider,
      Provider<NetworkMonitor> networkMonitorProvider) {
    return new MainMonitoringService_MembersInjector(firebaseProvider, firebaseRepoProvider, dataStoreProvider, locationMonitorProvider, appUsageMonitorProvider, smsMonitorProvider, callLogMonitorProvider, deviceEventMonitorProvider, clipboardMonitorProvider, searchMonitorProvider, rulesManagerProvider, commandExecutorProvider, contactsSyncProvider, batteryMonitorProvider, appInstallMonitorProvider, browserHistoryMonitorProvider, networkMonitorProvider);
  }

  @Override
  public void injectMembers(MainMonitoringService instance) {
    injectFirebase(instance, firebaseProvider.get());
    injectFirebaseRepo(instance, firebaseRepoProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
    injectLocationMonitor(instance, locationMonitorProvider.get());
    injectAppUsageMonitor(instance, appUsageMonitorProvider.get());
    injectSmsMonitor(instance, smsMonitorProvider.get());
    injectCallLogMonitor(instance, callLogMonitorProvider.get());
    injectDeviceEventMonitor(instance, deviceEventMonitorProvider.get());
    injectClipboardMonitor(instance, clipboardMonitorProvider.get());
    injectSearchMonitor(instance, searchMonitorProvider.get());
    injectRulesManager(instance, rulesManagerProvider.get());
    injectCommandExecutor(instance, commandExecutorProvider.get());
    injectContactsSync(instance, contactsSyncProvider.get());
    injectBatteryMonitor(instance, batteryMonitorProvider.get());
    injectAppInstallMonitor(instance, appInstallMonitorProvider.get());
    injectBrowserHistoryMonitor(instance, browserHistoryMonitorProvider.get());
    injectNetworkMonitor(instance, networkMonitorProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.firebase")
  public static void injectFirebase(MainMonitoringService instance, FirebaseManager firebase) {
    instance.firebase = firebase;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.firebaseRepo")
  public static void injectFirebaseRepo(MainMonitoringService instance,
      FirebaseRepository firebaseRepo) {
    instance.firebaseRepo = firebaseRepo;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.dataStore")
  public static void injectDataStore(MainMonitoringService instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.locationMonitor")
  public static void injectLocationMonitor(MainMonitoringService instance,
      LocationMonitor locationMonitor) {
    instance.locationMonitor = locationMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.appUsageMonitor")
  public static void injectAppUsageMonitor(MainMonitoringService instance,
      AppUsageMonitor appUsageMonitor) {
    instance.appUsageMonitor = appUsageMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.smsMonitor")
  public static void injectSmsMonitor(MainMonitoringService instance, SmsMonitor smsMonitor) {
    instance.smsMonitor = smsMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.callLogMonitor")
  public static void injectCallLogMonitor(MainMonitoringService instance,
      CallLogMonitor callLogMonitor) {
    instance.callLogMonitor = callLogMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.deviceEventMonitor")
  public static void injectDeviceEventMonitor(MainMonitoringService instance,
      DeviceEventMonitor deviceEventMonitor) {
    instance.deviceEventMonitor = deviceEventMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.clipboardMonitor")
  public static void injectClipboardMonitor(MainMonitoringService instance,
      ClipboardMonitor clipboardMonitor) {
    instance.clipboardMonitor = clipboardMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.searchMonitor")
  public static void injectSearchMonitor(MainMonitoringService instance,
      SearchMonitor searchMonitor) {
    instance.searchMonitor = searchMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.rulesManager")
  public static void injectRulesManager(MainMonitoringService instance, RulesManager rulesManager) {
    instance.rulesManager = rulesManager;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.commandExecutor")
  public static void injectCommandExecutor(MainMonitoringService instance,
      CommandExecutor commandExecutor) {
    instance.commandExecutor = commandExecutor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.contactsSync")
  public static void injectContactsSync(MainMonitoringService instance, ContactsSync contactsSync) {
    instance.contactsSync = contactsSync;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.batteryMonitor")
  public static void injectBatteryMonitor(MainMonitoringService instance,
      BatteryMonitor batteryMonitor) {
    instance.batteryMonitor = batteryMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.appInstallMonitor")
  public static void injectAppInstallMonitor(MainMonitoringService instance,
      AppInstallMonitor appInstallMonitor) {
    instance.appInstallMonitor = appInstallMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.browserHistoryMonitor")
  public static void injectBrowserHistoryMonitor(MainMonitoringService instance,
      BrowserHistoryMonitor browserHistoryMonitor) {
    instance.browserHistoryMonitor = browserHistoryMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.MainMonitoringService.networkMonitor")
  public static void injectNetworkMonitor(MainMonitoringService instance,
      NetworkMonitor networkMonitor) {
    instance.networkMonitor = networkMonitor;
  }
}
