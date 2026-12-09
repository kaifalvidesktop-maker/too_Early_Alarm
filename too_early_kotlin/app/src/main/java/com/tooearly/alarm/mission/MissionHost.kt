package com.tooearly.alarm.mission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringArrayResource
import com.tooearly.alarm.R
import com.tooearly.alarm.alarm.RingState
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.mission.scan.ScanMissionScreen
import com.tooearly.alarm.mission.typing.TypeMissionScreen
import com.tooearly.alarm.mission.voice.VoiceMissionScreen

@Composable
fun MissionHost(state: RingState.Mission, onPassed: () -> Unit, onEmergency: () -> Unit) {
    val phrases = stringArrayResource(R.array.phrases)
    val words = stringArrayResource(R.array.voice_words).toList()
    key(state.index) {
        when (state.queue[state.index]) {
            MissionType.TYPE -> TypeMissionScreen(remember { phrases.random() }, onPassed, onEmergency)
            MissionType.SCAN -> ScanMissionScreen(remember { ScanTarget.entries.random() }, 30, onPassed, onEmergency)
            MissionType.VOICE -> VoiceMissionScreen(words, onPassed, onEmergency)
        }
    }
}
