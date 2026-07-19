package com.safenest.child.core.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.messaging.FirebaseMessaging
import com.safenest.child.R
import com.safenest.child.core.SafeNestChildApp
import com.safenest.child.core.commands.CommandExecutor
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.enforcement.RulesManager
import com.safenest.child.core.firebase.FirebaseManager
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.core.worker.DataUploadWorker
import com.safenest.child.core.worker.DailyReportWorker
import com.safenest.child.core.worker.LocalDbCleanupWorker
import com.safenest.child.core.worker.WatchdogWorker
import com.safenest.child.monitoring.appusage.AppUsageMonitor
import com.safenest.child.monitoring.calls.CallLogMonitor
import com.safenest.child.monitoring.clipboard.ClipboardMonitor
import com.safenest.child.monitoring.contacts.ContactsSync
import com.safenest.child.monitoring.device.DeviceEventMonitor
import com.safenest.child.monitoring.device.BatteryMonitor
import com.safenest.child.monitoring.device.AppInstallMonitor
import com.safenest.child.monitoring.device.BrowserHistoryMonitor
import com.safenest.child.monitoring.device.NetworkMonitor
import com.safenest.child.monitoring.location.LocationMonitor
import com.safenest.child.monitoring.search.SearchMonitor
import com.safenest.child.monitoring.sms.SmsMonitor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import com.safenest.child.constants.FirebaseConstants
import android.os.Build
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import androidx.core.content.ContextCompat

@AndroidEntryPoint
class MainMonitoringService : LifecycleService() {

    @Inject lateinit var firebase: FirebaseManager
    @Inject lateinit var supabaseRepo: SupabaseRepository
    @Inject lateinit var dataStore: DataStoreManager
    @Inject lateinit var locationMonitor: LocationMonitor
    @Inject lateinit var appUsageMonitor: AppUsageMonitor
    @Inject lateinit var smsMonitor: SmsMonitor
    @Inject lateinit var callLogMonitor: CallLogMonitor
    @Inject lateinit var deviceEventMonitor: DeviceEventMonitor
    @Inject lateinit var clipboardMonitor: ClipboardMonitor
    @Inject lateinit var searchMonitor: SearchMonitor
    @Inject lateinit var rulesManager: RulesManager
    @Inject lateinit var commandExecutor: CommandExecutor
    @Inject lateinit var contactsSync: ContactsSync
    @Inject lateinit var batteryMonitor: BatteryMonitor
    @Inject lateinit var appInstallMonitor: AppInstallMonitor
    @Inject lateinit var browserHistoryMonitor: BrowserHistoryMonitor
    @Inject lateinit var networkMonitor: NetworkMonitor

    private var commandListener: ListenerRegistration? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundCompat()
    }

    private fun startForegroundCompat(promoteMicrophone: Boolean = false, promoteCamera: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            var type = 0
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            }
            if (promoteCamera && ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            }
            if (promoteMicrophone && ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            }

            try {
                startForeground(NOTIF_ID, buildNotification(), type)
                Log.d(TAG, "Foreground service started/updated with type: $type")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start foreground service with type: $type, trying default", e)
                try {
                    startForeground(NOTIF_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
                } catch (ex: Exception) {
                    startForeground(NOTIF_ID, buildNotification())
                }
            }
        } else {
            startForeground(NOTIF_ID, buildNotification())
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        val action = intent?.action
        if (action == ACTION_PROMOTE_MICROPHONE || action == ACTION_PROMOTE_CAMERA || action == ACTION_REVERT_DEFAULT) {
            val promoteMicrophone = action == ACTION_PROMOTE_MICROPHONE
            val promoteCamera = action == ACTION_PROMOTE_CAMERA
            startForegroundCompat(promoteMicrophone, promoteCamera)
            return START_STICKY
        }

        lifecycleScope.launch {
            try {
                val childId = dataStore.getChildIdSync() ?: return@launch

                supabaseRepo.setOnline(true)

                val token = FirebaseMessaging.getInstance().token.await()
                dataStore.saveFcmToken(token)
                supabaseRepo.updateChildProfile(mapOf("fcmToken" to token))

                setupCommandListener(childId)
                startMonitors()
                scheduleWorkers()
                registerNetworkCallback()
                rulesManager.refreshFromFirebase()
                rulesManager.listenForChanges(lifecycleScope)

                contactsSync.syncOnce()

            } catch (e: Exception) {
                Log.e(TAG, "Error starting service", e)
            }
        }

        return START_STICKY
    }

    private fun setupCommandListener(childId: String) {
        commandListener = firebase.firestore
            .collection(FirebaseConstants.Collections.CHILDREN).document(childId)
            .collection(FirebaseConstants.Collections.COMMANDS)
            .whereEqualTo(FirebaseConstants.CommandFields.STATUS, FirebaseConstants.CommandFields.STATUS_PENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        val commandId = change.document.id
                        val type = change.document.getString("type") ?: return@forEach
                        @Suppress("UNCHECKED_CAST")
                        val params = change.document.get("params") as? Map<String, Any> ?: emptyMap()
                        lifecycleScope.launch {
                            supabaseRepo.updateCommandStatus(commandId, "received")
                            commandExecutor.execute(commandId, type, params)
                        }
                    }
                }
            }
    }

    private fun startMonitors() {
        locationMonitor.startTracking(lifecycleScope)
        appUsageMonitor.startTracking(lifecycleScope)
        smsMonitor.start()
        callLogMonitor.start()
        deviceEventMonitor.start()
        clipboardMonitor.start()
        searchMonitor.start()
        batteryMonitor.start(lifecycleScope)
        appInstallMonitor.syncInstalledApps(lifecycleScope)
        browserHistoryMonitor.start(lifecycleScope)
        networkMonitor.start(lifecycleScope)
    }

    private fun scheduleWorkers() {
        val uploadWork = PeriodicWorkRequestBuilder<DataUploadWorker>(1, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(androidx.work.BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        val watchdogWork = PeriodicWorkRequestBuilder<WatchdogWorker>(5, TimeUnit.MINUTES)
            .build()

        val reportWork = PeriodicWorkRequestBuilder<DailyReportWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        val cleanupWork = PeriodicWorkRequestBuilder<LocalDbCleanupWorker>(1, TimeUnit.DAYS)
            .build()

        WorkManager.getInstance(this).apply {
            enqueueUniquePeriodicWork("data_upload", ExistingPeriodicWorkPolicy.KEEP, uploadWork)
            enqueueUniquePeriodicWork("watchdog", ExistingPeriodicWorkPolicy.KEEP, watchdogWork)
            enqueueUniquePeriodicWork("daily_report", ExistingPeriodicWorkPolicy.KEEP, reportWork)
            enqueueUniquePeriodicWork("local_db_cleanup", ExistingPeriodicWorkPolicy.KEEP, cleanupWork)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            SafeNestChildApp.CHANNEL_MONITORING,
            "SafeNest Monitoring",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows active monitoring status"
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun registerNetworkCallback() {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                Log.d(TAG, "Network available - triggering immediate sync")
                triggerImmediateSync()
            }
        }

        cm.registerNetworkCallback(request, networkCallback!!)
    }

    private fun triggerImmediateSync() {
        val request = OneTimeWorkRequestBuilder<DataUploadWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(this).enqueue(request)
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, SafeNestChildApp.CHANNEL_MONITORING)
            .setContentTitle("SafeNest Active")
            .setContentText("Family safety monitoring is running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        commandListener?.remove()
        locationMonitor.stopTracking()
        appUsageMonitor.stopTracking()
        smsMonitor.stop()
        callLogMonitor.stop()
        deviceEventMonitor.stop()
        clipboardMonitor.stop()
        searchMonitor.stop()
        batteryMonitor.stop()
        networkMonitor.stop()
        networkCallback?.let {
            val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.unregisterNetworkCallback(it)
        }
        lifecycleScope.launch {
            supabaseRepo.setOnline(false)
        }
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    companion object {
        private const val TAG = "MainMonitoringService"
        const val NOTIF_ID = 1001
        const val ACTION_PROMOTE_MICROPHONE = "com.safenest.child.action.PROMOTE_MICROPHONE"
        const val ACTION_PROMOTE_CAMERA = "com.safenest.child.action.PROMOTE_CAMERA"
        const val ACTION_REVERT_DEFAULT = "com.safenest.child.action.REVERT_DEFAULT"
    }
}
