package com.safenest.child.alerts;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.monitoring.location.LocationMonitor;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class CheckInFeature_Factory implements Factory<CheckInFeature> {
  private final Provider<Context> contextProvider;

  private final Provider<LocationMonitor> locationMonitorProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public CheckInFeature_Factory(Provider<Context> contextProvider,
      Provider<LocationMonitor> locationMonitorProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.locationMonitorProvider = locationMonitorProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public CheckInFeature get() {
    return newInstance(contextProvider.get(), locationMonitorProvider.get(), firebaseRepoProvider.get(), dataStoreProvider.get());
  }

  public static CheckInFeature_Factory create(Provider<Context> contextProvider,
      Provider<LocationMonitor> locationMonitorProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new CheckInFeature_Factory(contextProvider, locationMonitorProvider, firebaseRepoProvider, dataStoreProvider);
  }

  public static CheckInFeature newInstance(Context context, LocationMonitor locationMonitor,
      FirebaseRepository firebaseRepo, DataStoreManager dataStore) {
    return new CheckInFeature(context, locationMonitor, firebaseRepo, dataStore);
  }
}
