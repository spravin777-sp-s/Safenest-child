package com.safenest.child.constants

object FirebaseConstants {

  // ── COLLECTION PATHS ──
  object Collections {
    const val CHILDREN = "children"
    const val PARENTS = "parents"
    const val PAIRING_CODES = "pairingCodes"

    // Child sub-collections
    const val MESSAGES = "messages"
    const val APP_SESSIONS = "appSessions"
    const val USAGE_DAILY = "usageDaily"
    const val USAGE_STATS = "stats"
    const val CALLS = "calls"
    const val LOCATIONS = "locations"
    const val WEB_HISTORY = "webHistory"
    const val SEARCHES = "searches"
    const val CONTACTS = "contacts"
    const val INSTALLED_APPS = "installedApps"
    const val APP_EVENTS = "appEvents"
    const val GEOFENCES = "geofences"
    const val GEOFENCE_EVENTS = "geofenceEvents"
    const val ALERTS = "alerts"
    const val KEYWORD_HITS = "keywordHits"
    const val MEDIA = "media"
    const val COMMANDS = "commands"
    const val CHAT = "chat"
    const val SOS = "sos"
    const val DEVICE_EVENTS = "deviceEvents"
    const val CLIPBOARD = "clipboard"
    const val RULES = "rules"
    const val REPORTS = "reports"

    // Rules documents
    const val RULES_SCREEN_TIME = "screenTime"
    const val RULES_WEB_FILTER = "webFilter"
    const val RULES_KEYWORDS = "keywords"
  }

  // ── REALTIME DB PATHS ──
  object RealtimeDb {
    const val STATUS = "status"

    // Status fields
    object StatusFields {
      const val ONLINE = "online"
      const val LAST_SEEN = "lastSeen"
      const val BATTERY_LEVEL = "batteryLevel"
      const val BATTERY_CHARGING = "batteryCharging"
      const val NETWORK_TYPE = "networkType"
      const val WIFI_NAME = "wifiName"
      const val LATITUDE = "latitude"
      const val LONGITUDE = "longitude"
      const val ACCURACY = "accuracy"
      const val SPEED = "speed"
      const val LOCATION_UPDATED_AT = "locationUpdatedAt"
      const val CURRENT_APP = "currentApp"
      const val SCREEN_ON = "screenOn"
      const val LAST_SYNC = "lastSync"
    }
  }

  // ── STORAGE PATHS ──
  object Storage {
    const val CHILDREN = "children"
    const val SCREENSHOTS = "screenshots"
    const val CAMERA = "camera"
    const val SCREEN_RECORDINGS = "screenRecordings"
    const val AUDIO = "audio"
    const val SOS_AUDIO = "sos"
    const val APP_ICONS = "appIcons"

    fun screenshotPath(childId: String, filename: String) =
      "$CHILDREN/$childId/$SCREENSHOTS/$filename"
    fun cameraPath(childId: String, filename: String) =
      "$CHILDREN/$childId/$CAMERA/$filename"
    fun audioPath(childId: String, filename: String) =
      "$CHILDREN/$childId/$AUDIO/$filename"
    fun sosAudioPath(childId: String, filename: String) =
      "$CHILDREN/$childId/$SOS_AUDIO/$filename"
    fun appIconPath(childId: String, packageName: String) =
      "$CHILDREN/$childId/$APP_ICONS/$packageName.png"
    fun screenRecordingPath(childId: String, filename: String) =
      "$CHILDREN/$childId/$SCREEN_RECORDINGS/$filename"
  }

  // ── FIELD NAMES: MESSAGES ──
  object MessageFields {
    const val PLATFORM = "platform"
    const val DIRECTION = "direction"
    const val CONTACT_NAME = "contactName"
    const val CONTACT_ID = "contactId"
    const val IS_KNOWN_CONTACT = "isKnownContact"
    const val MESSAGE_TEXT = "messageText"
    const val MEDIA_TYPE = "mediaType"
    const val MEDIA_URL = "mediaUrl"
    const val AI_FLAGS = "aiFlags"
    const val IS_READ = "isRead"
    const val TIMESTAMP = "timestamp"
  }

  // ── FIELD NAMES: APP SESSIONS ──
  object SessionFields {
    const val PACKAGE_NAME = "packageName"
    const val APP_NAME = "appName"
    const val APP_ICON_URL = "appIconUrl"
    const val CATEGORY = "category"
    const val START_TIME = "startTime"
    const val END_TIME = "endTime"
    const val DURATION_SECONDS = "durationSeconds"
    const val LATITUDE = "latitude"
    const val LONGITUDE = "longitude"
    const val ADDRESS = "address"
    const val NETWORK_TYPE = "networkType"
  }

  // ── FIELD NAMES: LOCATIONS ──
  object LocationFields {
    const val LATITUDE = "latitude"
    const val LONGITUDE = "longitude"
    const val ACCURACY = "accuracy"
    const val SPEED = "speed"
    const val ALTITUDE = "altitude"
    const val ADDRESS = "address"
    const val PLACE_NAME = "placeName"
    const val ZONE_ID = "zoneId"
    const val ZONE_NAME = "zoneName"
    const val NETWORK_TYPE = "networkType"
    const val WIFI_NAME = "wifiName"
    const val TIMESTAMP = "timestamp"
  }

  // ── FIELD NAMES: ALERTS ──
  object AlertFields {
    const val TYPE = "type"
    const val SEVERITY = "severity"
    const val TITLE = "title"
    const val DESCRIPTION = "description"
    const val SOURCE_APP = "sourceApp"
    const val SOURCE_DATA = "sourceData"
    const val IS_READ = "isRead"
    const val IS_DISMISSED = "isDismissed"
    const val DISMISSED_AT = "dismissedAt"
    const val TIMESTAMP = "timestamp"
  }

  // ── FIELD NAMES: COMMANDS ──
  object CommandFields {
    const val TYPE = "type"
    const val PARAMS = "params"
    const val STATUS = "status"
    const val RESULT = "result"
    const val CREATED_AT = "createdAt"
    const val RECEIVED_AT = "receivedAt"
    const val COMPLETED_AT = "completedAt"

    // Statuses
    const val STATUS_PENDING = "pending"
    const val STATUS_RECEIVED = "received"
    const val STATUS_EXECUTING = "executing"
    const val STATUS_DONE = "done"
    const val STATUS_FAILED = "failed"
  }

  // ── COMMAND TYPES ──
  object CommandTypes {
    const val SCREENSHOT = "screenshot"
    const val SCREEN_RECORD = "screenRecord"
    const val CAMERA_SNAPSHOT = "cameraSnapshot"
    const val AMBIENT_RECORD = "ambientRecord"
    const val LOCK_DEVICE = "lockDevice"
    const val SET_APP_BLOCK = "setAppBlock"
    const val BLOCK_INTERNET = "blockInternet"
    const val SEND_ALERT = "sendAlert"
    const val UPDATE_RULES = "updateRules"
    const val FORCE_SYNC = "forceSync"
    const val PLAY_SOUND = "playSound"
    const val REQUEST_LOCATION = "requestLocation"
  }

  // ── COMMAND RESULT KEYS ──
  object CommandResults {
    const val STORAGE_URL = "storageUrl"
    const val DOWNLOAD_URL = "downloadUrl"
    const val TIMESTAMP = "timestamp"
    const val ERROR = "error"
    const val SUCCESS = "success"
    const val DURATION_SECONDS = "durationSeconds"
    const val LOCKED = "locked"
    const val DELIVERED = "delivered"
    const val RULES_UPDATED = "rulesUpdated"
    const val SYNC_TRIGGERED = "syncTriggered"
    const val PLAYED = "played"
  }

  // ── FCM DATA KEYS ──
  object FcmKeys {
    const val COMMAND_TYPE = "commandType"
    const val COMMAND_ID = "commandId"
    const val PARAMS = "params"
    const val ALERT_TYPE = "alertType"
    const val SEVERITY = "severity"
    const val TITLE = "title"
    const val BODY = "body"
  }

  // ── MEDIA TYPES ──
  object MediaTypes {
    const val SCREENSHOT = "screenshot"
    const val CAMERA = "camera"
    const val SCREEN_RECORDING = "screenRecording"
    const val AMBIENT = "ambient"
    const val SOS_AUDIO = "sosAudio"
  }

  // ── PLATFORM NAMES ──
  object Platforms {
    const val SMS = "sms"
    const val WHATSAPP = "whatsapp"
    const val INSTAGRAM = "instagram"
    const val TELEGRAM = "telegram"
    const val SNAPCHAT = "snapchat"
    const val TIKTOK = "tiktok"
    const val DISCORD = "discord"
    const val FACEBOOK = "facebook"
    const val TWITTER = "twitter"
    const val SHARECHAT = "sharechat"
    const val MOJ = "moj"
    const val YOUTUBE = "youtube"
  }

  // ── ALERT TYPES ──
  object AlertTypes {
    const val KEYWORD_DETECTED = "keyword_detected"
    const val UNKNOWN_CALLER = "unknown_caller"
    const val UNKNOWN_CONTACT = "unknown_contact"
    const val GROOMING_DETECTED = "grooming_detected"
    const val BULLYING_DETECTED = "bullying_detected"
    const val EXPLICIT_CONTENT = "explicit_content"
    const val APP_INSTALLED = "app_installed"
    const val VPN_DETECTED = "vpn_detected"
    const val SIM_CHANGED = "sim_changed"
    const val DEVICE_REBOOT = "device_reboot"
    const val LOW_BATTERY = "low_battery"
    const val GEOFENCE_ENTER = "geofence_enter"
    const val GEOFENCE_EXIT = "geofence_exit"
    const val SOS_ACTIVATED = "sos_activated"
    const val SCREEN_TIME_LIMIT = "screen_time_limit"
    const val AIRPLANE_MODE = "airplane_mode"
  }

  // ── SEVERITY LEVELS ──
  object Severity {
    const val CRITICAL = "critical"
    const val WARNING = "warning"
    const val INFO = "info"
  }

  // ── MESSAGE DIRECTIONS ──
  object Direction {
    const val SENT = "sent"
    const val RECEIVED = "received"
  }

  // ── CALL DIRECTIONS ──
  object CallDirection {
    const val INCOMING = "incoming"
    const val OUTGOING = "outgoing"
    const val MISSED = "missed"
  }

  // ── GEOFENCE TYPES ──
  object GeofenceType {
    const val HOME = "home"
    const val SCHOOL = "school"
    const val CUSTOM = "custom"
    const val DANGER = "danger"
  }

  // ── RULES FIELD NAMES ──
  object ScreenTimeRuleFields {
    const val DAILY_LIMIT_SECONDS = "dailyLimitSeconds"
    const val DAILY_LIMITS_PER_DAY = "dailyLimitsPerDay"
    const val APP_LIMITS = "appLimits"
    const val BEDTIME_ENABLED = "bedtimeEnabled"
    const val BEDTIME_START = "bedtimeStart"
    const val BEDTIME_END = "bedtimeEnd"
    const val BEDTIME_DAYS = "bedtimeDays"
    const val SCHOOL_MODE_ENABLED = "schoolModeEnabled"
    const val SCHOOL_START = "schoolStart"
    const val SCHOOL_END = "schoolEnd"
    const val SCHOOL_DAYS = "schoolDays"
    const val ALLOWED_DURING_SCHOOL = "allowedDuringSchool"
    const val HOMEWORK_MODE_ENABLED = "homeworkModeEnabled"
  }

  object WebFilterRuleFields {
    const val SAFESEARCH_ENABLED = "safesearchEnabled"
    const val YOUTUBE_RESTRICTED = "youtubeRestricted"
    const val BLOCKED_CATEGORIES = "blockedCategories"
    const val BLOCKED_DOMAINS = "blockedDomains"
    const val ALLOWED_DOMAINS = "allowedDomains"
    const val WHITELIST_ONLY = "whitelistOnly"
  }

  // ── SOS FIELDS ──
  object SosFields {
    const val LATITUDE = "latitude"
    const val LONGITUDE = "longitude"
    const val ADDRESS = "address"
    const val AUDIO_URL = "audioUrl"
    const val TIMESTAMP = "timestamp"
    const val RESOLVED_AT = "resolvedAt"
    const val RESOLVED_BY = "resolvedBy"
  }

  // ── CHAT FIELDS ──
  object ChatFields {
    const val SENDER_ID = "senderId"
    const val SENDER_ROLE = "senderRole"
    const val TEXT = "text"
    const val TYPE = "type"
    const val READ_AT = "readAt"
    const val TIMESTAMP = "timestamp"
    const val ROLE_PARENT = "parent"
    const val ROLE_CHILD = "child"
  }
}
