package com.safenest.child.schedule

import com.safenest.child.data.model.schedule.DayPattern
import com.safenest.child.data.model.schedule.MonitoringSchedule
import java.util.Calendar

object ScheduleChecker {

    fun shouldRunNow(schedule: MonitoringSchedule): Boolean {
        if (!schedule.enabled) return false
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val androidDay = cal.get(Calendar.DAY_OF_WEEK)
        val isoDay = androidDayToIso(androidDay)
        if (!schedule.isActiveDay(isoDay)) return false
        return schedule.isActiveAt(hour, minute)
    }

    fun nextRunTime(schedule: MonitoringSchedule): Long? {
        if (!schedule.enabled) return null
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val nowMins = hour * 60 + minute
        val startMins = schedule.startHour * 60 + schedule.startMinute

        val isoDay = androidDayToIso(cal.get(Calendar.DAY_OF_WEEK))

        return if (schedule.isActiveAt(hour, minute) && schedule.isActiveDay(isoDay)) {
            cal.add(Calendar.MINUTE, schedule.intervalMinutes)
            cal.timeInMillis
        } else if (nowMins < startMins && schedule.isActiveDay(isoDay)) {
            cal.set(Calendar.HOUR_OF_DAY, schedule.startHour)
            cal.set(Calendar.MINUTE, schedule.startMinute)
            cal.set(Calendar.SECOND, 0)
            cal.timeInMillis
        } else {
            cal.add(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, schedule.startHour)
            cal.set(Calendar.MINUTE, schedule.startMinute)
            cal.set(Calendar.SECOND, 0)
            cal.timeInMillis
        }
    }

    private fun androidDayToIso(androidDay: Int): Int = when (androidDay) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }
}
