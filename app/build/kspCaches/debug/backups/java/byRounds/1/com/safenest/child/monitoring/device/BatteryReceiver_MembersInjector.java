package com.safenest.child.monitoring.device;

import com.safenest.child.core.firebase.FirebaseRepository;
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
public final class BatteryReceiver_MembersInjector implements MembersInjector<BatteryReceiver> {
  private final Provider<FirebaseRepository> firebaseRepoProvider;

  public BatteryReceiver_MembersInjector(Provider<FirebaseRepository> firebaseRepoProvider) {
    this.firebaseRepoProvider = firebaseRepoProvider;
  }

  public static MembersInjector<BatteryReceiver> create(
      Provider<FirebaseRepository> firebaseRepoProvider) {
    return new BatteryReceiver_MembersInjector(firebaseRepoProvider);
  }

  @Override
  public void injectMembers(BatteryReceiver instance) {
    injectFirebaseRepo(instance, firebaseRepoProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.BatteryReceiver.firebaseRepo")
  public static void injectFirebaseRepo(BatteryReceiver instance, FirebaseRepository firebaseRepo) {
    instance.firebaseRepo = firebaseRepo;
  }
}
