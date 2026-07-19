package com.safenest.child.alerts;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.firebase.FirebaseRepository;
import com.safenest.child.data.remote.CloudinaryManager;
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
public final class SosFeature_Factory implements Factory<SosFeature> {
  private final Provider<Context> contextProvider;

  private final Provider<LocationMonitor> locationMonitorProvider;

  private final Provider<FirebaseRepository> firebaseRepoProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public SosFeature_Factory(Provider<Context> contextProvider,
      Provider<LocationMonitor> locationMonitorProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.locationMonitorProvider = locationMonitorProvider;
    this.firebaseRepoProvider = firebaseRepoProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public SosFeature get() {
    return newInstance(contextProvider.get(), locationMonitorProvider.get(), firebaseRepoProvider.get(), cloudinaryManagerProvider.get(), dataStoreProvider.get());
  }

  public static SosFeature_Factory create(Provider<Context> contextProvider,
      Provider<LocationMonitor> locationMonitorProvider,
      Provider<FirebaseRepository> firebaseRepoProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new SosFeature_Factory(contextProvider, locationMonitorProvider, firebaseRepoProvider, cloudinaryManagerProvider, dataStoreProvider);
  }

  public static SosFeature newInstance(Context context, LocationMonitor locationMonitor,
      FirebaseRepository firebaseRepo, CloudinaryManager cloudinaryManager,
      DataStoreManager dataStore) {
    return new SosFeature(context, locationMonitor, firebaseRepo, cloudinaryManager, dataStore);
  }
}
