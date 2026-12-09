package com.tooearly.alarm.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmModelTest {
    @Test fun jsonRoundTrip() {
        val a = AlarmModel(
            id = 3, hour = 5, minute = 0, days = setOf(1, 3), mode = WakeMode.SILENT_WAVE,
            missions = setOf(MissionType.SCAN, MissionType.VOICE), boyName = "A", girlName = "B",
            soundUri = "content://x/y", maxVolumePercent = 12, escalate = true
        )
        val s = AlarmJson.encodeToString(AlarmModel.serializer(), a)
        assertEquals(a, AlarmJson.decodeFromString(AlarmModel.serializer(), s))
    }

    @Test fun unknownKeysIgnored() {
        val s = """{"id":1,"hour":6,"minute":30,"future":true}"""
        assertEquals(6, AlarmJson.decodeFromString(AlarmModel.serializer(), s).hour)
    }
}
