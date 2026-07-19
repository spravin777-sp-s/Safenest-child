package com.safenest.child.core.capture;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class AudioRecordManager_Factory implements Factory<AudioRecordManager> {
  @Override
  public AudioRecordManager get() {
    return newInstance();
  }

  public static AudioRecordManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AudioRecordManager newInstance() {
    return new AudioRecordManager();
  }

  private static final class InstanceHolder {
    private static final AudioRecordManager_Factory INSTANCE = new AudioRecordManager_Factory();
  }
}
