package com.tooearly.alarm.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.WakeMode
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Whisper ramp: 3% → +3% / 8 s → cap (maxVolumePercent). If escalate: then +5% / 15 s → 100%. */
class SoundPlayer(private val ctx: Context) {
    private val am = ctx.getSystemService(AudioManager::class.java)
    private val h = Handler(Looper.getMainLooper())
    private var mp: MediaPlayer? = null
    private var track: AudioTrack? = null
    private var prevVol = -1
    private var vol = 0f
    private var cap = 0.25f
    private var escalate = false

    private val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val ramp = object : Runnable {
        override fun run() {
            vol = when {
                vol < cap -> minOf(cap, vol + 0.03f)
                escalate && vol < 1f -> minOf(1f, vol + 0.05f)
                else -> return
            }
            applyVol()
            h.postDelayed(this, if (vol <= cap) 8_000L else 15_000L)
        }
    }

    /** @return true if sound actually started. */
    fun start(a: AlarmModel): Boolean {
        stop()
        if (a.mode == WakeMode.VIBRATION_ONLY || a.mode == WakeMode.SILENT_WAVE) return false
        val dev = if (a.mode == WakeMode.EARPHONE_ONLY) (findHeadset() ?: return false) else null
        cap = a.maxVolumePercent.coerceIn(1, 100) / 100f
        escalate = a.escalate
        vol = minOf(0.03f, cap)

        runCatching {
            prevVol = am.getStreamVolume(AudioManager.STREAM_ALARM)
            am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        }

        val m = MediaPlayer()
        try {
            m.setAudioAttributes(attrs)
            if (a.soundUri != null) {
                m.setDataSource(ctx, Uri.parse(a.soundUri))
            } else {
                val id = ctx.resources.getIdentifier("alarm_music", "raw", ctx.packageName)
                check(id != 0) { "no alarm_music" }
                ctx.resources.openRawResourceFd(id).use { m.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            }
            m.isLooping = true
            m.setVolume(vol, vol)
            dev?.let { m.setPreferredDevice(it) }
            m.prepare()
            m.start()
            mp = m
        } catch (e: Exception) {
            m.release()
            startBell(dev)
        }
        h.postDelayed(ramp, 8_000L)
        return true
    }

    fun setVolumeScalar(v: Float) { vol = v.coerceIn(0f, 1f); applyVol() }

    fun stop() {
        h.removeCallbacks(ramp)
        runCatching { mp?.stop() }; mp?.release(); mp = null
        runCatching { track?.stop() }; track?.release(); track = null
        if (prevVol >= 0) {
            runCatching { am.setStreamVolume(AudioManager.STREAM_ALARM, prevVol, 0) }
            prevVol = -1
        }
    }

    private fun applyVol() { mp?.setVolume(vol, vol); track?.setVolume(vol) }

    private fun findHeadset(): AudioDeviceInfo? =
        am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.type in HEADSET_TYPES }

    /** Fallback soft bell when no alarm_music file exists. */
    private fun startBell(dev: AudioDeviceInfo?) {
        val sr = 22050
        val n = sr * 2
        val buf = ShortArray(n) { i ->
            val t = i / sr.toFloat()
            val env = exp(-3f * (t % 1f))
            ((sin(2 * PI * 660 * t) + 0.5 * sin(2 * PI * 990 * t)) * env * 9000).toInt().toShort()
        }
        val t = AudioTrack.Builder()
            .setAudioAttributes(attrs)
            .setAudioFormat(
                AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sr).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
            )
            .setBufferSizeInBytes(n * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        t.write(buf, 0, n)
        t.setLoopPoints(0, n, -1)
        dev?.let { t.preferredDevice = it }
        t.setVolume(vol)
        t.play()
        track = t
    }

    private companion object {
        val HEADSET_TYPES = setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            AudioDeviceInfo.TYPE_USB_HEADSET
        )
    }
}
