# SafeNest Child Android

Single-module Android app (package `com.safenest.child`). Child-side agent for family safety monitoring.

## Build

```bash
./gradlew assembleDebug        # Build debug APK
./gradlew assembleRelease      # Build release APK (requires signing config)
./gradlew test                 # Unit tests
./gradlew connectedAndroidTest # Instrumentation tests (device/emulator required)
```

Gradle 8.5, AGP 8.2.0, Kotlin 1.9.22, compileSdk/targetSdk 34, minSdk 26.

No lint, typecheck, or formatting tools are configured. `assembleDebug` is the only build verification command. No CI/CD exists.

## Architecture

- **Hilt DI**: `@HiltAndroidApp` on `SafeNestChildApp`, `@AndroidEntryPoint` on services
- **Services-first**: Core logic lives in foreground services, not Activities
  - `MainMonitoringService` — orchestrates all monitoring engines (location, health, sync)
  - `SafeNestAccessibilityService` — accessibility event monitoring
  - `SafeNestNotificationListener` — notification interception
- **Firebase Backend**: Firestore, Realtime DB, Storage, FCM
- **Room DB**: Local buffer for offline data
- **Package layout** under `app/src/main/java/com/safenest/child/`:
  - `core/` — Application class, services, receivers
  - `core/commands/` — CommandExecutor
  - `core/data/` — DataStoreManager, Room DB, DAOs, Entities
  - `core/di/` — Hilt DI modules
  - `core/enforcement/` — RulesManager, SafeNestVpnService, KeywordDetector
  - `core/firebase/` — FirebaseManager, FirebaseRepository
  - `core/receivers/` — BootReceiver, DeviceAdminReceiver
  - `core/services/` — MainMonitoringService, SafeNestAccessibilityService, SafeNestNotificationListener, SafeNestFCMService
  - `core/storage/` — FirebaseStorageManager
  - `core/worker/` — WorkManager workers (DataUploadWorker, WatchdogWorker)
  - `core/capture/` — AudioRecordManager, CameraCaptureManager, ScreenCaptureManager
  - `monitoring/location/` — Location tracking
  - `monitoring/appusage/` — App usage tracking
  - `monitoring/sms/` — SMS monitoring
  - `monitoring/calls/` — Call log monitoring
  - `monitoring/contacts/` — ContactsSync
  - `monitoring/device/` — Device events, battery, app installs
  - `monitoring/clipboard/` — Clipboard monitoring
  - `monitoring/search/` — Search query extraction
  - `monitoring/health/` — Health monitoring
  - `alerts/` — SOS management
  - `pairing/` — Device pairing
  - `presentation/ui/` — Activities (LoginActivity is LAUNCHER entry point)
- **View Binding** enabled (no Compose)
- Empty placeholder directories: `data/remote/`, `domain/model/`, `domain/repository/`, `monitoring/usage/`, `core/chat/`, `core/workers/`, `commands/` (top-level), `sync/`

## Key Dependencies

- Firebase BOM 32.7.4 (Auth, Firestore, Realtime DB, Storage, Messaging, Crashlytics, Analytics)
- Room 2.6.1 (KSP for compiler)
- Hilt 2.50 (KSP for compiler)
- CameraX 1.3.1
- WorkManager 2.9.0
- DataStore Preferences
- Lifecycle Service 2.7.0
- Gson 2.10.1
- OkHttp 4.12.0
- Kotlinx Serialization JSON 1.6.3

## Restrictions

- `google-services.json` must be present at `app/` (already committed — treat as dev credentials)
- Restricted permissions declared: Accessibility Service, Notification Listener, Device Admin, Usage Stats — these require manual user grant in Android Settings
- Release build has `isMinifyEnabled = true` — test proguard rules if adding reflection or serialization
- No unit tests exist yet — `src/test/` and `src/androidTest/` are empty

## Gotchas

- `BootReceiver` restarts services on device boot — if you add new services, register them in `AndroidManifest.xml` and update `BootReceiver`
- `MainMonitoringService` uses `START_STICKY` — OS will restart it after memory kills, but not after explicit `stopSelf()`
- Notification channels are created in `SafeNestChildApp`: `safenest_monitoring` (low), `parent_alerts` (high), `sos_alerts` (high)
- The `app/build.gradle.kts` uses KSP (not kapt) — Room and Hilt annotation processing is KSP-based
- Firebase data structure: `children/{childId}/` collections for all data
- Realtime DB: `status/{childId}/` for live updates
