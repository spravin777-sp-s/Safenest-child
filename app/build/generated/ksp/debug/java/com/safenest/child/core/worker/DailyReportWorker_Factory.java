package com.safenest.child.core.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.firebase.DailyReportGenerator;
import dagger.internal.DaggerGenerated;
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
public final class DailyReportWorker_Factory {
  private final Provider<DailyReportGenerator> reportGeneratorProvider;

  public DailyReportWorker_Factory(Provider<DailyReportGenerator> reportGeneratorProvider) {
    this.reportGeneratorProvider = reportGeneratorProvider;
  }

  public DailyReportWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, reportGeneratorProvider.get());
  }

  public static DailyReportWorker_Factory create(
      Provider<DailyReportGenerator> reportGeneratorProvider) {
    return new DailyReportWorker_Factory(reportGeneratorProvider);
  }

  public static DailyReportWorker newInstance(Context context, WorkerParameters params,
      DailyReportGenerator reportGenerator) {
    return new DailyReportWorker(context, params, reportGenerator);
  }
}
