package com.tooearly.alarm.alarm

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.tooearly.alarm.TooEarlyApp
import com.tooearly.alarm.data.AlarmJson
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.mission.MissionPicker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface RingState {
    data object Idle : RingState
    data class Ringing(val alarm: AlarmModel, val startedAt: Long, val isTest: Boolean = false) : RingState
    data class Mission(val alarm: AlarmModel, val queue: List<MissionType>, val index: Int) : RingState
    data class Done(val alarm: AlarmModel) : RingState
}

object AlarmController {
    private val _state = MutableStateFlow<RingState>(RingState.Idle)
    val state: StateFlow<RingState> = _state.asStateFlow()

    fun onFired(ctx: Context, alarm: AlarmModel, isTest: Boolean = false) {
        _state.value = RingState.Ringing(alarm, System.currentTimeMillis(), isTest)
        val i = Intent(ctx, AlarmService::class.java)
            .putExtra(AlarmService.EXTRA_ALARM_JSON, AlarmJson.encodeToString(AlarmModel.serializer(), alarm))
            .putExtra(AlarmService.EXTRA_TEST, isTest)
        ContextCompat.startForegroundService(ctx, i)
    }

    /** Process was recreated while the service kept ringing. */
    fun restoreIfIdle(alarm: AlarmModel, isTest: Boolean) {
        if (_state.value is RingState.Idle) _state.value = RingState.Ringing(alarm, System.currentTimeMillis(), isTest)
    }

    fun startMissions(ctx: Context) {
        val s = _state.value as? RingState.Ringing ?: return
        _state.value = RingState.Mission(s.alarm, MissionPicker.buildQueue(s.alarm), 0)
    }

    fun missionPassed() {
        val s = _state.value as? RingState.Mission ?: return
        val n = s.index + 1
        if (n >= s.queue.size) dismiss(TooEarlyApp.instance) else _state.value = s.copy(index = n)
    }

    fun dismiss(ctx: Context) {
        val a = when (val s = _state.value) {
            is RingState.Ringing -> s.alarm
            is RingState.Mission -> s.alarm
            else -> return
        }
        ctx.stopService(Intent(ctx, AlarmService::class.java))
        _state.value = RingState.Done(a)
    }

    fun emergencyDismiss(ctx: Context) = dismiss(ctx)

    fun reset() { _state.value = RingState.Idle }
}
