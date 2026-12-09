package com.tooearly.alarm.alarm

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.tooearly.alarm.data.WakeMode

@Suppress("DEPRECATION")
class VibrationEngine(ctx: Context) {
    private val vib: Vibrator =
        if (Build.VERSION.SDK_INT >= 31) ctx.getSystemService(VibratorManager::class.java).defaultVibrator
        else ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    fun start(mode: WakeMode) {
        if (!vib.hasVibrator()) return
        val effect = when (mode) {
            WakeMode.VIBRATION_ONLY -> wave(longArrayOf(0, 800, 600), intArrayOf(0, 255, 0), 0)
            WakeMode.WHISPER, WakeMode.EARPHONE_ONLY -> wave(longArrayOf(0, 150, 1850), intArrayOf(0, 90, 0), 0)
            WakeMode.SILENT_WAVE -> wave(
                longArrayOf(0, 400, 400, 400, 400, 400, 400, 400, 400, 1000),
                intArrayOf(0, 20, 35, 50, 65, 80, 95, 110, 120, 0), 1
            )
        }
        if (Build.VERSION.SDK_INT >= 33) {
            vib.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM))
        } else {
            vib.vibrate(
                effect,
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            )
        }
    }

    fun stop() = vib.cancel()

    private fun wave(t: LongArray, a: IntArray, repeat: Int): VibrationEffect =
        if (vib.hasAmplitudeControl()) VibrationEffect.createWaveform(t, a, repeat)
        else VibrationEffect.createWaveform(t, repeat)
}
