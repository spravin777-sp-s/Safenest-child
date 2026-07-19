package com.safenest.child.data.model.schedule

enum class MonitoringType(val displayName: String, val firestoreKey: String) {
    AMBIENT_SOUND("Ambient Sound", "ambient_sound"),
    DUAL_CAM_VIDEO("Dual Cam Video", "dual_cam_video"),
    SCREEN_RECORDING("Screen Recording", "screen_recording")
}
