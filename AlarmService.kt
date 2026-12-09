package com.tooearly.alarm.alarm

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import com.tooearly.alarm.data.AlarmJson
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.WakeMode

class AlarmService : Service() {
    private lateinit var sound: SoundPlayer
    private lateinit var vib: VibrationEngine
    private var wl: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        sound = SoundPlayer(this)
        vib = VibrationEngine(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val json = intent?.getStringExtra(EXTRA_ALARM_JSON)
        if (json == null) { stopSelf(); return START_NOT_STICKY }
        val alarm = AlarmJson.decodeFromString(AlarmModel.serializer(), json)

        ServiceCompat.startForeground(
            this, NOTIF_ID, NotificationFactory.build(this, alarm),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        )
        AlarmController.restoreIfIdle(alarm, (intent?.getBooleanExtra(EXTRA_TEST, false) ?: false))

        vib.stop()
        val soundOn = sound.start(alarm)
        vib.start(
            if (alarm.mode == WakeMode.EARPHONE_ONLY) (if (soundOn) WakeMode.WHISPER else WakeMode.VIBRATION_ONLY)
            else alarm.mode
        )
        if (wl == null) {
            wl = getSystemService(PowerManager::class.java)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tooearly:ring")
                .apply { acquire(15 * 60 * 1000L) }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        sound.stop()
        vib.stop()
        wl?.takeIf { it.isHeld }?.release()
        wl = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_ALARM_JSON = "alarm_json"
        const val EXTRA_TEST = "is_test"
        private const val NOTIF_ID = 1001
    }
}
