package com.safenest.child.data.model.schedule

enum class FrequencyOption(val displayName: String, val minutes: Int) {
    EVERY_5_MIN("Every 5 minutes", 5),
    EVERY_10_MIN("Every 10 minutes", 10),
    EVERY_15_MIN("Every 15 minutes", 15),
    EVERY_30_MIN("Every 30 minutes", 30),
    EVERY_1_HOUR("Every 1 hour", 60),
    EVERY_2_HOURS("Every 2 hours", 120),
    EVERY_4_HOURS("Every 4 hours", 240),
    CUSTOM("Custom interval", -1)
}
