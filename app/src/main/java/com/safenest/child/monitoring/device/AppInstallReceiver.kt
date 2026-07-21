package com.safenest.child.monitoring.device

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.data.DataStoreManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AppInstallReceiver : BroadcastReceiver() {

    @Inject lateinit var appInstallMonitor: AppInstallMonitor
    @Inject lateinit var db: SafeNestDatabase
    @Inject lateinit var dataStore: DataStoreManager

    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.data?.schemeSpecificPart ?: return
        val isInstall = intent.action == Intent.ACTION_PACKAGE_ADDED

        Log.d(TAG, "Package ${if (isInstall) "installed" else "removed"}: $packageName")

        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        scope.launch {
            try {
                val childId = dataStore.getChildIdSync()
                if (childId != null) {
                    db.eventDao().insert(
                        DeviceEventEntity(
                            childId = childId,
                            type = if (isInstall) "app_installed" else "app_uninstalled",
                            detail = packageName,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }

                if (isInstall) {
                    // appInstallMonitor.handlePackageAdded(packageName, this)
                } else {
                    // appInstallMonitor.handlePackageRemoved(packageName, this)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error handling install/uninstall receiver event", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "AppInstallReceiver"
    }
}
