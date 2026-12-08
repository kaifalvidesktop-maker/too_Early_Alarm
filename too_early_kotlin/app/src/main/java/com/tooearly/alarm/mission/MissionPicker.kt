package com.tooearly.alarm.mission

import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType

object MissionPicker {
    /** P6 adds SCAN and VOICE here when implemented. */
    private val implemented = setOf(MissionType.TYPE)

    fun buildQueue(a: AlarmModel): List<MissionType> =
        a.missions.filter { it in implemented }.shuffled().ifEmpty { listOf(MissionType.TYPE) }
}
