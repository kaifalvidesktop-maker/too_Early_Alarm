package com.tooearly.alarm.mission

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringArrayResource
import com.tooearly.alarm.R
import com.tooearly.alarm.alarm.RingState
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.mission.typing.TypeMissionScreen

@Composable
fun MissionHost(state: RingState.Mission, onPassed: () -> Unit, onEmergency: () -> Unit) {
    val phrases = stringArrayResource(R.array.phrases)
    key(state.index) {
        val phrase = remember { phrases.random() }
        when (state.queue[state.index]) {
            // P6: SCAN → ScanMissionScreen, VOICE → VoiceMissionScreen
            MissionType.TYPE, MissionType.SCAN, MissionType.VOICE ->
                TypeMissionScreen(phrase, onPassed, onEmergency)
        }
    }
}
