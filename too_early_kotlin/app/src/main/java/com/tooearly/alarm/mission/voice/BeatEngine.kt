package com.tooearly.alarm.mission.voice

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class BeatEngine(private val bpm: Int = 90) {
    fun ticks(): Flow<Int> = flow {
        var i = 0
        while (true) { emit(i++); delay(60_000L / bpm) }
    }
}
