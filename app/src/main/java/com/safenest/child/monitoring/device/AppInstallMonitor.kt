package com.safenest.child.monitoring.device

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.storage.FirebaseStorageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppInstallMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository,
    private val storageManager: FirebaseStorageManager,
    private val dataStore: DataStoreManager
) {
    fun syncInstalledApps(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            try {
                Log.d(TAG, "Scanning installed applications...")
                val pm = context.packageManager
                val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
                
                for (pkg in packages) {
                    val appInfo = pkg.applicationInfo ?: continue
                    
                    // Only scan non-system applications, or custom user applications
                    val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    if (isSystemApp) continue
                    
                    val packageName = pkg.packageName
                    val appName = pm.getApplicationLabel(appInfo).toString()
                    val version = pkg.versionName ?: "1.0"
                    val permissions = pkg.requestedPermissions?.toList() ?: emptyList()

                    // Sync single app info
                    syncAppInfo(packageName, appName, version, permissions)
                }
                Log.d(TAG, "Application scan and synchronization complete.")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing installed apps list", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    fun handlePackageAdded(packageName: String, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            try {
                val pm = context.packageManager
                val pkgInfo = pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
                val appInfo = pkgInfo.applicationInfo ?: return@launch
                val appName = pm.getApplicationLabel(appInfo).toString()
                val version = pkgInfo.versionName ?: "1.0"
                val permissions = pkgInfo.requestedPermissions?.toList() ?: emptyList()

                syncAppInfo(packageName, appName, version, permissions)

                firebaseRepo.createAlert(
                    type = "app_installed",
                    severity = "warning",
                    title = "New App Installed",
                    description = "$appName has been installed",
                    sourceApp = "system",
                    sourceData = mapOf("packageName" to packageName, "appName" to appName)
                )
                firebaseRepo.saveDeviceEvent(
                    "app_installed",
                    mapOf("packageName" to packageName, "appName" to appName)
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle package added: $packageName", e)
            }
        }
    }

    fun handlePackageRemoved(packageName: String, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            try {
                firebaseRepo.markAppUninstalled(packageName)
                firebaseRepo.saveDeviceEvent(
                    "app_uninstalled",
                    mapOf("packageName" to packageName)
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle package removed: $packageName", e)
            }
        }
    }

    private suspend fun syncAppInfo(
        packageName: String,
        appName: String,
        version: String,
        permissions: List<String>
    ) {
        try {
            var iconUrl = ""
            val bitmap = getAppIconBitmap(packageName)
            if (bitmap != null) {
                iconUrl = try {
                    storageManager.uploadAppIcon(packageName, bitmap)
                } catch (e: Exception) {
                    ""
                }
            }

            firebaseRepo.saveInstalledApp(
                packageName = packageName,
                appName = appName,
                iconUrl = iconUrl,
                version = version,
                permissions = permissions
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing single app: $packageName", e)
        }
    }

    private fun getAppIconBitmap(packageName: String): Bitmap? {
        return try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bitmap = Bitmap.createBitmap(
                drawable.intrinsicWidth.coerceAtLeast(1),
                drawable.intrinsicHeight.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private const val TAG = "AppInstallMonitor"
    }
}
