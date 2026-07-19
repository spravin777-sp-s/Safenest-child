package com.safenest.child.core;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.safenest.child.alerts.SosManager;
import com.safenest.child.core.capture.AudioRecordManager;
import com.safenest.child.core.capture.CameraCaptureManager;
import com.safenest.child.core.capture.ScreenCaptureManager;
import com.safenest.child.core.commands.CommandExecutor;
import com.safenest.child.core.commands.CommandHandler;
import com.safenest.child.core.commands.handlers.AmbientRecordCommandHandler;
import com.safenest.child.core.commands.handlers.BlockInternetCommandHandler;
import com.safenest.child.core.commands.handlers.CameraSnapshotCommandHandler;
import com.safenest.child.core.commands.handlers.ForceSyncCommandHandler;
import com.safenest.child.core.commands.handlers.LiveCommandHandler;
import com.safenest.child.core.commands.handlers.LockDeviceCommandHandler;
import com.safenest.child.core.commands.handlers.PlaySoundCommandHandler;
import com.safenest.child.core.commands.handlers.RequestLocationCommandHandler;
import com.safenest.child.core.commands.handlers.ScheduleTaskCommandHandler;
import com.safenest.child.core.commands.handlers.ScheduledAmbientCommandHandler;
import com.safenest.child.core.commands.handlers.ScheduledCameraCommandHandler;
import com.safenest.child.core.commands.handlers.ScheduledVideoCommandHandler;
import com.safenest.child.core.commands.handlers.ScreenRecordCommandHandler;
import com.safenest.child.core.commands.handlers.ScreenshotCommandHandler;
import com.safenest.child.core.commands.handlers.SendAlertCommandHandler;
import com.safenest.child.core.commands.handlers.SetAppBlockCommandHandler;
import com.safenest.child.core.commands.handlers.UpdateRulesCommandHandler;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.di.AppModule_ProvideDatabaseFactory;
import com.safenest.child.core.di.AppModule_ProvideFirebaseAuthFactory;
import com.safenest.child.core.di.AppModule_ProvideFirebaseDatabaseFactory;
import com.safenest.child.core.di.AppModule_ProvideFirebaseFirestoreFactory;
import com.safenest.child.core.di.AppModule_ProvideFirebaseMessagingFactory;
import com.safenest.child.core.di.AppModule_ProvideFirebaseStorageFactory;
import com.safenest.child.core.enforcement.AppBlockerOverlay;
import com.safenest.child.core.enforcement.KeywordDetector;
import com.safenest.child.core.enforcement.RulesManager;
import com.safenest.child.core.enforcement.SafeNestVpnService;
import com.safenest.child.core.enforcement.SafeNestVpnService_MembersInjector;
import com.safenest.child.core.firebase.FirebaseManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.core.services.MainMonitoringService;
import com.safenest.child.core.services.MainMonitoringService_MembersInjector;
import com.safenest.child.core.services.SafeNestAccessibilityService;
import com.safenest.child.core.services.SafeNestAccessibilityService_MembersInjector;
import com.safenest.child.core.services.SafeNestFCMService;
import com.safenest.child.core.services.SafeNestFCMService_MembersInjector;
import com.safenest.child.core.services.SafeNestNotificationListener;
import com.safenest.child.core.services.SafeNestNotificationListener_MembersInjector;
import com.safenest.child.core.storage.FirebaseStorageManager;
import com.safenest.child.data.remote.CloudinaryManager;
import com.safenest.child.monitoring.appusage.AppUsageMonitor;
import com.safenest.child.monitoring.calls.CallLogMonitor;
import com.safenest.child.monitoring.clipboard.ClipboardMonitor;
import com.safenest.child.monitoring.contacts.ContactsSync;
import com.safenest.child.monitoring.device.AppInstallMonitor;
import com.safenest.child.monitoring.device.AppInstallReceiver;
import com.safenest.child.monitoring.device.AppInstallReceiver_MembersInjector;
import com.safenest.child.monitoring.device.BatteryMonitor;
import com.safenest.child.monitoring.device.BatteryReceiver;
import com.safenest.child.monitoring.device.BatteryReceiver_MembersInjector;
import com.safenest.child.monitoring.device.BrowserHistoryMonitor;
import com.safenest.child.monitoring.device.DeviceEventMonitor;
import com.safenest.child.monitoring.device.NetworkMonitor;
import com.safenest.child.monitoring.location.LocationMonitor;
import com.safenest.child.monitoring.search.SearchMonitor;
import com.safenest.child.monitoring.sms.SmsMonitor;
import com.safenest.child.pairing.PairingManager;
import com.safenest.child.presentation.ui.ChildChatActivity;
import com.safenest.child.presentation.ui.ChildChatActivity_MembersInjector;
import com.safenest.child.presentation.ui.ChildDataViewerActivity;
import com.safenest.child.presentation.ui.ChildDataViewerActivity_MembersInjector;
import com.safenest.child.presentation.ui.ChildStatusActivity;
import com.safenest.child.presentation.ui.ChildStatusActivity_MembersInjector;
import com.safenest.child.presentation.ui.ConsentActivity;
import com.safenest.child.presentation.ui.ConsentActivity_MembersInjector;
import com.safenest.child.presentation.ui.LoginActivity;
import com.safenest.child.presentation.ui.LoginActivity_MembersInjector;
import com.safenest.child.presentation.ui.MainActivity;
import com.safenest.child.presentation.ui.MainActivity_MembersInjector;
import com.safenest.child.presentation.ui.PairingActivity;
import com.safenest.child.presentation.ui.PairingActivity_MembersInjector;
import com.safenest.child.presentation.ui.PermissionsWizardActivity;
import com.safenest.child.presentation.ui.PermissionsWizardActivity_MembersInjector;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DelegateFactory;
import dagger.internal.DoubleCheck;
import dagger.internal.Preconditions;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class DaggerSafeNestChildApp_HiltComponents_SingletonC {
  private DaggerSafeNestChildApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public SafeNestChildApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements SafeNestChildApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements SafeNestChildApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements SafeNestChildApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements SafeNestChildApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements SafeNestChildApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements SafeNestChildApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements SafeNestChildApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public SafeNestChildApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends SafeNestChildApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends SafeNestChildApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends SafeNestChildApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends SafeNestChildApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectChildChatActivity(ChildChatActivity childChatActivity) {
      injectChildChatActivity2(childChatActivity);
    }

    @Override
    public void injectChildDataViewerActivity(ChildDataViewerActivity childDataViewerActivity) {
      injectChildDataViewerActivity2(childDataViewerActivity);
    }

    @Override
    public void injectChildStatusActivity(ChildStatusActivity childStatusActivity) {
      injectChildStatusActivity2(childStatusActivity);
    }

    @Override
    public void injectConsentActivity(ConsentActivity consentActivity) {
      injectConsentActivity2(consentActivity);
    }

    @Override
    public void injectLoginActivity(LoginActivity loginActivity) {
      injectLoginActivity2(loginActivity);
    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public void injectPairingActivity(PairingActivity pairingActivity) {
      injectPairingActivity2(pairingActivity);
    }

    @Override
    public void injectPermissionsWizardActivity(
        PermissionsWizardActivity permissionsWizardActivity) {
      injectPermissionsWizardActivity2(permissionsWizardActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(ImmutableSet.<String>of(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Set<String> getViewModelKeys() {
      return ImmutableSet.<String>of();
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @CanIgnoreReturnValue
    private ChildChatActivity injectChildChatActivity2(ChildChatActivity instance) {
      ChildChatActivity_MembersInjector.injectFirebase(instance, singletonCImpl.firebaseManagerProvider.get());
      ChildChatActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private ChildDataViewerActivity injectChildDataViewerActivity2(
        ChildDataViewerActivity instance) {
      ChildDataViewerActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      ChildDataViewerActivity_MembersInjector.injectDb(instance, singletonCImpl.provideDatabaseProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private ChildStatusActivity injectChildStatusActivity2(ChildStatusActivity instance) {
      ChildStatusActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      ChildStatusActivity_MembersInjector.injectSosManager(instance, singletonCImpl.sosManagerProvider.get());
      ChildStatusActivity_MembersInjector.injectFirebaseRepository(instance, singletonCImpl.firebaseRepositoryProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private ConsentActivity injectConsentActivity2(ConsentActivity instance) {
      ConsentActivity_MembersInjector.injectFirebase(instance, singletonCImpl.firebaseManagerProvider.get());
      ConsentActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private LoginActivity injectLoginActivity2(LoginActivity instance) {
      LoginActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private PairingActivity injectPairingActivity2(PairingActivity instance) {
      PairingActivity_MembersInjector.injectPairingManager(instance, singletonCImpl.pairingManagerProvider.get());
      PairingActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private PermissionsWizardActivity injectPermissionsWizardActivity2(
        PermissionsWizardActivity instance) {
      PermissionsWizardActivity_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends SafeNestChildApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public Map<String, Provider<ViewModel>> getHiltViewModelMap() {
      return ImmutableMap.<String, Provider<ViewModel>>of();
    }

    @Override
    public Map<String, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<String, Object>of();
    }
  }

  private static final class ActivityRetainedCImpl extends SafeNestChildApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private dagger.internal.Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements dagger.internal.Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends SafeNestChildApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectSafeNestVpnService(SafeNestVpnService safeNestVpnService) {
      injectSafeNestVpnService2(safeNestVpnService);
    }

    @Override
    public void injectMainMonitoringService(MainMonitoringService mainMonitoringService) {
      injectMainMonitoringService2(mainMonitoringService);
    }

    @Override
    public void injectSafeNestAccessibilityService(
        SafeNestAccessibilityService safeNestAccessibilityService) {
      injectSafeNestAccessibilityService2(safeNestAccessibilityService);
    }

    @Override
    public void injectSafeNestFCMService(SafeNestFCMService safeNestFCMService) {
      injectSafeNestFCMService2(safeNestFCMService);
    }

    @Override
    public void injectSafeNestNotificationListener(
        SafeNestNotificationListener safeNestNotificationListener) {
      injectSafeNestNotificationListener2(safeNestNotificationListener);
    }

    @CanIgnoreReturnValue
    private SafeNestVpnService injectSafeNestVpnService2(SafeNestVpnService instance) {
      SafeNestVpnService_MembersInjector.injectRulesManager(instance, singletonCImpl.rulesManagerProvider.get());
      SafeNestVpnService_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private MainMonitoringService injectMainMonitoringService2(MainMonitoringService instance) {
      MainMonitoringService_MembersInjector.injectFirebase(instance, singletonCImpl.firebaseManagerProvider.get());
      MainMonitoringService_MembersInjector.injectFirebaseRepo(instance, singletonCImpl.firebaseRepositoryProvider.get());
      MainMonitoringService_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      MainMonitoringService_MembersInjector.injectLocationMonitor(instance, singletonCImpl.locationMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectAppUsageMonitor(instance, singletonCImpl.appUsageMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectSmsMonitor(instance, singletonCImpl.smsMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectCallLogMonitor(instance, singletonCImpl.callLogMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectDeviceEventMonitor(instance, singletonCImpl.deviceEventMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectClipboardMonitor(instance, singletonCImpl.clipboardMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectSearchMonitor(instance, singletonCImpl.searchMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectRulesManager(instance, singletonCImpl.rulesManagerProvider.get());
      MainMonitoringService_MembersInjector.injectCommandExecutor(instance, singletonCImpl.commandExecutorProvider.get());
      MainMonitoringService_MembersInjector.injectContactsSync(instance, singletonCImpl.contactsSyncProvider.get());
      MainMonitoringService_MembersInjector.injectBatteryMonitor(instance, singletonCImpl.batteryMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectAppInstallMonitor(instance, singletonCImpl.appInstallMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectBrowserHistoryMonitor(instance, singletonCImpl.browserHistoryMonitorProvider.get());
      MainMonitoringService_MembersInjector.injectNetworkMonitor(instance, singletonCImpl.networkMonitorProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private SafeNestAccessibilityService injectSafeNestAccessibilityService2(
        SafeNestAccessibilityService instance) {
      SafeNestAccessibilityService_MembersInjector.injectFirebaseRepo(instance, singletonCImpl.firebaseRepositoryProvider.get());
      SafeNestAccessibilityService_MembersInjector.injectDb(instance, singletonCImpl.provideDatabaseProvider.get());
      SafeNestAccessibilityService_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      SafeNestAccessibilityService_MembersInjector.injectKeywordDetector(instance, singletonCImpl.keywordDetectorProvider.get());
      SafeNestAccessibilityService_MembersInjector.injectRulesManager(instance, singletonCImpl.rulesManagerProvider.get());
      SafeNestAccessibilityService_MembersInjector.injectSearchMonitor(instance, singletonCImpl.searchMonitorProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private SafeNestFCMService injectSafeNestFCMService2(SafeNestFCMService instance) {
      SafeNestFCMService_MembersInjector.injectCommandExecutor(instance, singletonCImpl.commandExecutorProvider.get());
      SafeNestFCMService_MembersInjector.injectFirebaseRepo(instance, singletonCImpl.firebaseRepositoryProvider.get());
      SafeNestFCMService_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private SafeNestNotificationListener injectSafeNestNotificationListener2(
        SafeNestNotificationListener instance) {
      SafeNestNotificationListener_MembersInjector.injectFirebaseRepo(instance, singletonCImpl.firebaseRepositoryProvider.get());
      SafeNestNotificationListener_MembersInjector.injectDb(instance, singletonCImpl.provideDatabaseProvider.get());
      SafeNestNotificationListener_MembersInjector.injectDataStore(instance, singletonCImpl.dataStoreManagerProvider.get());
      SafeNestNotificationListener_MembersInjector.injectKeywordDetector(instance, singletonCImpl.keywordDetectorProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends SafeNestChildApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private dagger.internal.Provider<FirebaseAuth> provideFirebaseAuthProvider;

    private dagger.internal.Provider<FirebaseFirestore> provideFirebaseFirestoreProvider;

    private dagger.internal.Provider<FirebaseDatabase> provideFirebaseDatabaseProvider;

    private dagger.internal.Provider<FirebaseStorage> provideFirebaseStorageProvider;

    private dagger.internal.Provider<FirebaseMessaging> provideFirebaseMessagingProvider;

    private dagger.internal.Provider<FirebaseManager> firebaseManagerProvider;

    private dagger.internal.Provider<DataStoreManager> dataStoreManagerProvider;

    private dagger.internal.Provider<FirebaseRepository> firebaseRepositoryProvider;

    private dagger.internal.Provider<SafeNestDatabase> provideDatabaseProvider;

    private dagger.internal.Provider<CloudinaryManager> cloudinaryManagerProvider;

    private dagger.internal.Provider<FirebaseStorageManager> firebaseStorageManagerProvider;

    private dagger.internal.Provider<AppInstallMonitor> appInstallMonitorProvider;

    private dagger.internal.Provider<LocationMonitor> locationMonitorProvider;

    private dagger.internal.Provider<SosManager> sosManagerProvider;

    private dagger.internal.Provider<PairingManager> pairingManagerProvider;

    private dagger.internal.Provider<AppBlockerOverlay> appBlockerOverlayProvider;

    private dagger.internal.Provider<RulesManager> rulesManagerProvider;

    private dagger.internal.Provider<AppUsageMonitor> appUsageMonitorProvider;

    private dagger.internal.Provider<KeywordDetector> keywordDetectorProvider;

    private dagger.internal.Provider<SmsMonitor> smsMonitorProvider;

    private dagger.internal.Provider<CallLogMonitor> callLogMonitorProvider;

    private dagger.internal.Provider<DeviceEventMonitor> deviceEventMonitorProvider;

    private dagger.internal.Provider<ClipboardMonitor> clipboardMonitorProvider;

    private dagger.internal.Provider<SearchMonitor> searchMonitorProvider;

    private dagger.internal.Provider<ScreenCaptureManager> screenCaptureManagerProvider;

    private dagger.internal.Provider<CameraCaptureManager> cameraCaptureManagerProvider;

    private dagger.internal.Provider<AudioRecordManager> audioRecordManagerProvider;

    private dagger.internal.Provider<CommandExecutor> commandExecutorProvider;

    private dagger.internal.Provider<ContactsSync> contactsSyncProvider;

    private dagger.internal.Provider<BatteryMonitor> batteryMonitorProvider;

    private dagger.internal.Provider<BrowserHistoryMonitor> browserHistoryMonitorProvider;

    private dagger.internal.Provider<NetworkMonitor> networkMonitorProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private ScreenshotCommandHandler screenshotCommandHandler() {
      return new ScreenshotCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), screenCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private ScreenRecordCommandHandler screenRecordCommandHandler() {
      return new ScreenRecordCommandHandler(firebaseRepositoryProvider.get());
    }

    private CameraSnapshotCommandHandler cameraSnapshotCommandHandler() {
      return new CameraSnapshotCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), cameraCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private AmbientRecordCommandHandler ambientRecordCommandHandler() {
      return new AmbientRecordCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), audioRecordManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private LockDeviceCommandHandler lockDeviceCommandHandler() {
      return new LockDeviceCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), firebaseRepositoryProvider.get());
    }

    private SetAppBlockCommandHandler setAppBlockCommandHandler() {
      return new SetAppBlockCommandHandler(dataStoreManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private BlockInternetCommandHandler blockInternetCommandHandler() {
      return new BlockInternetCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), dataStoreManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private SendAlertCommandHandler sendAlertCommandHandler() {
      return new SendAlertCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), firebaseRepositoryProvider.get());
    }

    private UpdateRulesCommandHandler updateRulesCommandHandler() {
      return new UpdateRulesCommandHandler(rulesManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private ForceSyncCommandHandler forceSyncCommandHandler() {
      return new ForceSyncCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), firebaseRepositoryProvider.get());
    }

    private PlaySoundCommandHandler playSoundCommandHandler() {
      return new PlaySoundCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), firebaseRepositoryProvider.get());
    }

    private RequestLocationCommandHandler requestLocationCommandHandler() {
      return new RequestLocationCommandHandler(firebaseRepositoryProvider.get());
    }

    private ScheduledCameraCommandHandler scheduledCameraCommandHandler() {
      return new ScheduledCameraCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), cameraCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private ScheduledVideoCommandHandler scheduledVideoCommandHandler() {
      return new ScheduledVideoCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private ScheduledAmbientCommandHandler scheduledAmbientCommandHandler() {
      return new ScheduledAmbientCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), audioRecordManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private LiveCommandHandler liveCommandHandler() {
      return new LiveCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), cameraCaptureManagerProvider.get(), screenCaptureManagerProvider.get(), audioRecordManagerProvider.get(), cloudinaryManagerProvider.get(), firebaseRepositoryProvider.get());
    }

    private ScheduleTaskCommandHandler scheduleTaskCommandHandler() {
      return new ScheduleTaskCommandHandler(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule), firebaseRepositoryProvider.get(), commandExecutorProvider);
    }

    private Map<String, CommandHandler> mapOfStringAndCommandHandler() {
      return ImmutableMap.<String, CommandHandler>builderWithExpectedSize(17).put("screenshot", screenshotCommandHandler()).put("screenRecord", screenRecordCommandHandler()).put("cameraSnapshot", cameraSnapshotCommandHandler()).put("ambientRecord", ambientRecordCommandHandler()).put("lockDevice", lockDeviceCommandHandler()).put("setAppBlock", setAppBlockCommandHandler()).put("blockInternet", blockInternetCommandHandler()).put("sendAlert", sendAlertCommandHandler()).put("updateRules", updateRulesCommandHandler()).put("forceSync", forceSyncCommandHandler()).put("playSound", playSoundCommandHandler()).put("requestLocation", requestLocationCommandHandler()).put("scheduledCamera", scheduledCameraCommandHandler()).put("scheduledVideo", scheduledVideoCommandHandler()).put("scheduledAmbient", scheduledAmbientCommandHandler()).put("liveActivity", liveCommandHandler()).put("schedule_task", scheduleTaskCommandHandler()).build();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideFirebaseAuthProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseAuth>(singletonCImpl, 3));
      this.provideFirebaseFirestoreProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseFirestore>(singletonCImpl, 4));
      this.provideFirebaseDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseDatabase>(singletonCImpl, 5));
      this.provideFirebaseStorageProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseStorage>(singletonCImpl, 6));
      this.provideFirebaseMessagingProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseMessaging>(singletonCImpl, 7));
      this.firebaseManagerProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseManager>(singletonCImpl, 2));
      this.dataStoreManagerProvider = DoubleCheck.provider(new SwitchingProvider<DataStoreManager>(singletonCImpl, 8));
      this.firebaseRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseRepository>(singletonCImpl, 1));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<SafeNestDatabase>(singletonCImpl, 11));
      this.cloudinaryManagerProvider = DoubleCheck.provider(new SwitchingProvider<CloudinaryManager>(singletonCImpl, 10));
      this.firebaseStorageManagerProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseStorageManager>(singletonCImpl, 9));
      this.appInstallMonitorProvider = DoubleCheck.provider(new SwitchingProvider<AppInstallMonitor>(singletonCImpl, 0));
      this.locationMonitorProvider = DoubleCheck.provider(new SwitchingProvider<LocationMonitor>(singletonCImpl, 13));
      this.sosManagerProvider = DoubleCheck.provider(new SwitchingProvider<SosManager>(singletonCImpl, 12));
      this.pairingManagerProvider = DoubleCheck.provider(new SwitchingProvider<PairingManager>(singletonCImpl, 14));
      this.appBlockerOverlayProvider = DoubleCheck.provider(new SwitchingProvider<AppBlockerOverlay>(singletonCImpl, 16));
      this.rulesManagerProvider = DoubleCheck.provider(new SwitchingProvider<RulesManager>(singletonCImpl, 15));
      this.appUsageMonitorProvider = DoubleCheck.provider(new SwitchingProvider<AppUsageMonitor>(singletonCImpl, 17));
      this.keywordDetectorProvider = DoubleCheck.provider(new SwitchingProvider<KeywordDetector>(singletonCImpl, 19));
      this.smsMonitorProvider = DoubleCheck.provider(new SwitchingProvider<SmsMonitor>(singletonCImpl, 18));
      this.callLogMonitorProvider = DoubleCheck.provider(new SwitchingProvider<CallLogMonitor>(singletonCImpl, 20));
      this.deviceEventMonitorProvider = DoubleCheck.provider(new SwitchingProvider<DeviceEventMonitor>(singletonCImpl, 21));
      this.clipboardMonitorProvider = DoubleCheck.provider(new SwitchingProvider<ClipboardMonitor>(singletonCImpl, 22));
      this.searchMonitorProvider = DoubleCheck.provider(new SwitchingProvider<SearchMonitor>(singletonCImpl, 23));
      this.screenCaptureManagerProvider = DoubleCheck.provider(new SwitchingProvider<ScreenCaptureManager>(singletonCImpl, 25));
      this.cameraCaptureManagerProvider = DoubleCheck.provider(new SwitchingProvider<CameraCaptureManager>(singletonCImpl, 26));
      this.audioRecordManagerProvider = DoubleCheck.provider(new SwitchingProvider<AudioRecordManager>(singletonCImpl, 27));
      this.commandExecutorProvider = new DelegateFactory<>();
      DelegateFactory.setDelegate(commandExecutorProvider, DoubleCheck.provider(new SwitchingProvider<CommandExecutor>(singletonCImpl, 24)));
      this.contactsSyncProvider = DoubleCheck.provider(new SwitchingProvider<ContactsSync>(singletonCImpl, 28));
      this.batteryMonitorProvider = DoubleCheck.provider(new SwitchingProvider<BatteryMonitor>(singletonCImpl, 29));
      this.browserHistoryMonitorProvider = DoubleCheck.provider(new SwitchingProvider<BrowserHistoryMonitor>(singletonCImpl, 30));
      this.networkMonitorProvider = DoubleCheck.provider(new SwitchingProvider<NetworkMonitor>(singletonCImpl, 31));
    }

    @Override
    public void injectSafeNestChildApp(SafeNestChildApp safeNestChildApp) {
    }

    @Override
    public void injectAppInstallReceiver(AppInstallReceiver appInstallReceiver) {
      injectAppInstallReceiver2(appInstallReceiver);
    }

    @Override
    public void injectBatteryReceiver(BatteryReceiver batteryReceiver) {
      injectBatteryReceiver2(batteryReceiver);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private AppInstallReceiver injectAppInstallReceiver2(AppInstallReceiver instance) {
      AppInstallReceiver_MembersInjector.injectAppInstallMonitor(instance, appInstallMonitorProvider.get());
      AppInstallReceiver_MembersInjector.injectDb(instance, provideDatabaseProvider.get());
      AppInstallReceiver_MembersInjector.injectDataStore(instance, dataStoreManagerProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private BatteryReceiver injectBatteryReceiver2(BatteryReceiver instance) {
      BatteryReceiver_MembersInjector.injectFirebaseRepo(instance, firebaseRepositoryProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements dagger.internal.Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.safenest.child.monitoring.device.AppInstallMonitor 
          return (T) new AppInstallMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.firebaseStorageManagerProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 1: // com.safenest.child.core.firebase.FirebaseRepository 
          return (T) new FirebaseRepository(singletonCImpl.firebaseManagerProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 2: // com.safenest.child.core.firebase.FirebaseManager 
          return (T) new FirebaseManager(singletonCImpl.provideFirebaseAuthProvider.get(), singletonCImpl.provideFirebaseFirestoreProvider.get(), singletonCImpl.provideFirebaseDatabaseProvider.get(), singletonCImpl.provideFirebaseStorageProvider.get(), singletonCImpl.provideFirebaseMessagingProvider.get());

          case 3: // com.google.firebase.auth.FirebaseAuth 
          return (T) AppModule_ProvideFirebaseAuthFactory.provideFirebaseAuth();

          case 4: // com.google.firebase.firestore.FirebaseFirestore 
          return (T) AppModule_ProvideFirebaseFirestoreFactory.provideFirebaseFirestore();

          case 5: // com.google.firebase.database.FirebaseDatabase 
          return (T) AppModule_ProvideFirebaseDatabaseFactory.provideFirebaseDatabase();

          case 6: // com.google.firebase.storage.FirebaseStorage 
          return (T) AppModule_ProvideFirebaseStorageFactory.provideFirebaseStorage();

          case 7: // com.google.firebase.messaging.FirebaseMessaging 
          return (T) AppModule_ProvideFirebaseMessagingFactory.provideFirebaseMessaging();

          case 8: // com.safenest.child.core.data.DataStoreManager 
          return (T) new DataStoreManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 9: // com.safenest.child.core.storage.FirebaseStorageManager 
          return (T) new FirebaseStorageManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.cloudinaryManagerProvider.get());

          case 10: // com.safenest.child.data.remote.CloudinaryManager 
          return (T) new CloudinaryManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.dataStoreManagerProvider.get(), singletonCImpl.provideDatabaseProvider.get());

          case 11: // com.safenest.child.core.data.local.SafeNestDatabase 
          return (T) AppModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 12: // com.safenest.child.alerts.SosManager 
          return (T) new SosManager(singletonCImpl.provideFirebaseFirestoreProvider.get(), singletonCImpl.locationMonitorProvider.get());

          case 13: // com.safenest.child.monitoring.location.LocationMonitor 
          return (T) new LocationMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 14: // com.safenest.child.pairing.PairingManager 
          return (T) new PairingManager(singletonCImpl.provideFirebaseFirestoreProvider.get(), singletonCImpl.provideFirebaseAuthProvider.get());

          case 15: // com.safenest.child.core.enforcement.RulesManager 
          return (T) new RulesManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.dataStoreManagerProvider.get(), singletonCImpl.appBlockerOverlayProvider.get(), singletonCImpl.provideDatabaseProvider.get());

          case 16: // com.safenest.child.core.enforcement.AppBlockerOverlay 
          return (T) new AppBlockerOverlay(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 17: // com.safenest.child.monitoring.appusage.AppUsageMonitor 
          return (T) new AppUsageMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 18: // com.safenest.child.monitoring.sms.SmsMonitor 
          return (T) new SmsMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get(), singletonCImpl.keywordDetectorProvider.get());

          case 19: // com.safenest.child.core.enforcement.KeywordDetector 
          return (T) new KeywordDetector(singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 20: // com.safenest.child.monitoring.calls.CallLogMonitor 
          return (T) new CallLogMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 21: // com.safenest.child.monitoring.device.DeviceEventMonitor 
          return (T) new DeviceEventMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 22: // com.safenest.child.monitoring.clipboard.ClipboardMonitor 
          return (T) new ClipboardMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get(), singletonCImpl.keywordDetectorProvider.get());

          case 23: // com.safenest.child.monitoring.search.SearchMonitor 
          return (T) new SearchMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get(), singletonCImpl.keywordDetectorProvider.get());

          case 24: // com.safenest.child.core.commands.CommandExecutor 
          return (T) new CommandExecutor(singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.mapOfStringAndCommandHandler());

          case 25: // com.safenest.child.core.capture.ScreenCaptureManager 
          return (T) new ScreenCaptureManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 26: // com.safenest.child.core.capture.CameraCaptureManager 
          return (T) new CameraCaptureManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 27: // com.safenest.child.core.capture.AudioRecordManager 
          return (T) new AudioRecordManager();

          case 28: // com.safenest.child.monitoring.contacts.ContactsSync 
          return (T) new ContactsSync(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get());

          case 29: // com.safenest.child.monitoring.device.BatteryMonitor 
          return (T) new BatteryMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 30: // com.safenest.child.monitoring.device.BrowserHistoryMonitor 
          return (T) new BrowserHistoryMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          case 31: // com.safenest.child.monitoring.device.NetworkMonitor 
          return (T) new NetworkMonitor(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.firebaseRepositoryProvider.get(), singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.dataStoreManagerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
