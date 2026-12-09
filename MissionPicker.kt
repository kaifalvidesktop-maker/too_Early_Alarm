package com.tooearly.alarm.mission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import com.tooearly.alarm.TooEarlyApp
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.mission.scan.ObjectScanner

object MissionPicker {
    private fun granted(c: Context, p: String) =
        ContextCompat.checkSelfPermission(c, p) == PackageManager.PERMISSION_GRANTED

    /** Only missions that can actually run on this phone right now; TYPE is the safe fallback. */
    fun buildQueue(a: AlarmModel): List<MissionType> {
        val c = TooEarlyApp.instance
        return a.missions.filter {
            when (it) {
                MissionType.TYPE -> true
                MissionType.SCAN -> granted(c, Manifest.permission.CAMERA) && ObjectScanner.available(c)
                MissionType.VOICE -> granted(c, Manifest.permission.RECORD_AUDIO) && SpeechRecognizer.isRecognitionAvailable(c)
            }
        }.shuffled().ifEmpty { listOf(MissionType.TYPE) }
    }
}
