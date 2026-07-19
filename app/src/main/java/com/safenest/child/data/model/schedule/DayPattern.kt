package com.safenest.child.data.model.schedule

enum class DayPattern(val displayName: String) {
    EVERY_DAY("Every day"),
    WEEKDAYS("Monday to Friday"),
    WEEKENDS("Saturday and Sunday"),
    CUSTOM("Customize")
}
