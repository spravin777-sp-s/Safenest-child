package com.safenest.child.core.di;

import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.data.local.dao.LocationDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class AppModule_ProvideLocationDaoFactory implements Factory<LocationDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppModule_ProvideLocationDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public LocationDao get() {
    return provideLocationDao(dbProvider.get());
  }

  public static AppModule_ProvideLocationDaoFactory create(Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideLocationDaoFactory(dbProvider);
  }

  public static LocationDao provideLocationDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideLocationDao(db));
  }
}
