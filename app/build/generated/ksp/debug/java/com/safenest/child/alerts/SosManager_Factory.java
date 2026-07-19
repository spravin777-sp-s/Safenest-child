package com.safenest.child.alerts;

import com.google.firebase.firestore.FirebaseFirestore;
import com.safenest.child.monitoring.location.LocationMonitor;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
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
public final class SosManager_Factory implements Factory<SosManager> {
  private final Provider<FirebaseFirestore> firestoreProvider;

  private final Provider<LocationMonitor> locationMonitorProvider;

  public SosManager_Factory(Provider<FirebaseFirestore> firestoreProvider,
      Provider<LocationMonitor> locationMonitorProvider) {
    this.firestoreProvider = firestoreProvider;
    this.locationMonitorProvider = locationMonitorProvider;
  }

  @Override
  public SosManager get() {
    return newInstance(firestoreProvider.get(), locationMonitorProvider.get());
  }

  public static SosManager_Factory create(Provider<FirebaseFirestore> firestoreProvider,
      Provider<LocationMonitor> locationMonitorProvider) {
    return new SosManager_Factory(firestoreProvider, locationMonitorProvider);
  }

  public static SosManager newInstance(FirebaseFirestore firestore,
      LocationMonitor locationMonitor) {
    return new SosManager(firestore, locationMonitor);
  }
}
