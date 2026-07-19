package com.safenest.child.core.di;

import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.data.local.dao.ClipboardDao;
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
public final class AppModule_ProvideClipboardDaoFactory implements Factory<ClipboardDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppModule_ProvideClipboardDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public ClipboardDao get() {
    return provideClipboardDao(dbProvider.get());
  }

  public static AppModule_ProvideClipboardDaoFactory create(Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideClipboardDaoFactory(dbProvider);
  }

  public static ClipboardDao provideClipboardDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideClipboardDao(db));
  }
}
