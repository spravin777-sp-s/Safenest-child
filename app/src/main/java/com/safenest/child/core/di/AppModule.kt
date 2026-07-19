package com.safenest.child.core.di

import android.content.Context
import androidx.room.Room
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.dao.CallDao
import com.safenest.child.core.data.local.dao.ClipboardDao
import com.safenest.child.core.data.local.dao.DeviceEventDao
import com.safenest.child.core.data.local.dao.LocationDao
import com.safenest.child.core.data.local.dao.MessageDao
import com.safenest.child.core.data.local.dao.SearchDao
import com.safenest.child.core.data.local.dao.SessionDao
import com.safenest.child.core.data.local.dao.WebHistoryDao
    import com.safenest.child.core.supabase.SupabaseManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SafeNestDatabase {
        return Room.databaseBuilder(
            context,
            SafeNestDatabase::class.java,
            "safenest_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideMessageDao(db: SafeNestDatabase): MessageDao = db.messageDao()

    @Provides
    fun provideSessionDao(db: SafeNestDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideLocationDao(db: SafeNestDatabase): LocationDao = db.locationDao()

    @Provides
    fun provideCallDao(db: SafeNestDatabase): CallDao = db.callDao()

    @Provides
    fun provideWebHistoryDao(db: SafeNestDatabase): WebHistoryDao = db.webHistoryDao()

    @Provides
    fun provideSearchDao(db: SafeNestDatabase): SearchDao = db.searchDao()

    @Provides
    fun provideDeviceEventDao(db: SafeNestDatabase): DeviceEventDao = db.eventDao()

    @Provides
    fun provideClipboardDao(db: SafeNestDatabase): ClipboardDao = db.clipboardDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
