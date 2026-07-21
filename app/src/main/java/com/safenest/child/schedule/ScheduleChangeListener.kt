package com.safenest.child.schedule

import android.content.Context
import com.safenest.child.data.model.schedule.MonitoringType
import com.safenest.child.data.repository.schedule.ScheduleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleChangeListener @Inject constructor(
    private val repo: ScheduleRepository
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun startListening(childId: String, context: Context) {
        MonitoringType.values().forEach { type ->
            scope.launch {
//                 repo.observeSchedule(childId, type).collect { schedule ->
                    if (schedule != null) {
                        ScheduleManager.syncSchedules(context, childId, listOf(schedule))
                    }
                }
            }
        }
    }

    fun stopListening() {
        scope.cancel()
    }
}
