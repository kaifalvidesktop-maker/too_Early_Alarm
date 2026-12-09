package com.tooearly.alarm.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val AlarmJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

@Serializable enum class WakeMode { VIBRATION_ONLY, WHISPER, SILENT_WAVE, EARPHONE_ONLY }
@Serializable enum class MissionType { SCAN, TYPE, VOICE }

@Serializable
data class AlarmModel(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val days: Set<Int> = emptySet(),
    val mode: WakeMode = WakeMode.WHISPER,
    val missions: Set<MissionType> = setOf(MissionType.SCAN),
    val boyName: String = "",
    val girlName: String = "",
    val soundUri: String? = null,
    val maxVolumePercent: Int = 25,
    val escalate: Boolean = false
)
