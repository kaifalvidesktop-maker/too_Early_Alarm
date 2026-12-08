# PATCH5 — P1 Data + P2 Alarm core + P3 Theme/Common UI + P4 Ring flow

## চালাও
1. Android Studio → Sync → Run।
2. DevScreen-এ: নোটিফিকেশন অনুমতি দাও → (Android 14+) ফুল-স্ক্রিন অনুমতি ঠিক করো।
3. মোড বেছে "১০ সেকেন্ড পরে টেস্ট" চাপো → ফোন লক করো → অ্যালার্ম লক স্ক্রিনে আসবে → Start Mission → বাক্য টাইপ → হ্যাপি এন্ডিং।
4. (ঐচ্ছিক) `res/raw/alarm_music.mp3`, `assets/cat.gif` রাখো; না থাকলে নরম ঘণ্টা + 🐱 ইমোজি চলবে।
5. ব্যাটারি সেভার/অটো-স্টার্ট বন্ধ থাকলে আসল অ্যালার্ম ঠিকমতো বাজে কি না ১ মিনিটের বাটনে যাচাই করো।

## DECISIONS
- `RingState.Ringing` এ `isTest`, `AlarmController.onFired(…, isTest=false)`, `restoreIfIdle`, `reset()` যোগ (README §18)।
- `dismiss()` রিশিডিউল করে না — `AlarmReceiver` ফায়ারের সময়ই পরেরটা শিডিউল করে।
- `BootReceiver`: শুধু BOOT_COMPLETED + MY_PACKAGE_REPLACED (DataStore লকড-বুটে পড়া যায় না)।
- SCAN/VOICE মিশন P6 পর্যন্ত TYPE-এ ফলব্যাক (`MissionPicker.implemented`)।
- `MainActivity` এখন অস্থায়ী DevScreen; P5-এ NavGraph/HomeScreen বসবে।
- ফুল-স্ক্রিন ইন্টেন্ট: ফোন আনলকড অবস্থায় হেডসআপ নোটিফিকেশন আসে; ট্যাপ করলে RingActivity খোলে।
- হুইস্পার র‍্যাম্প: ৩% → +৩%/৮ সেকেন্ড → ক্যাপ (ডিফল্ট ২৫%); `escalate` চালু হলে পরে +৫%/১৫ সেকেন্ড।
- শব্দ ফাইল না থাকলে `AudioTrack` দিয়ে সিন্থেটিক ঘণ্টা।

## BREAKING
- নেই।

## নতুন/পরিবর্তিত ফাইল ও কোড

### app/src/main/AndroidManifest.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />

    <uses-feature android:name="android.hardware.camera" android:required="false" />
    <uses-feature android:name="android.hardware.microphone" android:required="false" />

    <application
        android:name=".TooEarlyApp"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.TooEarly">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.TooEarly">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".ui.ring.RingActivity"
            android:exported="false"
            android:excludeFromRecents="true"
            android:launchMode="singleTask"
            android:showWhenLocked="true"
            android:turnScreenOn="true"
            android:theme="@style/Theme.TooEarly" />

        <service
            android:name=".alarm.AlarmService"
            android:exported="false"
            android:foregroundServiceType="mediaPlayback" />

        <receiver android:name=".alarm.AlarmReceiver" android:exported="false" />

        <receiver android:name=".alarm.BootReceiver" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
    </application>
</manifest>
```

### app/src/main/res/values/strings.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Too Early Alarm</string>
    <string name="tagline">একজনকে জাগাও, অন্যজনকে নয়</string>
    <string name="default_boy">ছেলে</string>
    <string name="default_girl">মেয়ে</string>
    <string name="p0_ok">✅ P0 প্রস্তুত — স্ক্যাফোল্ড ঠিক আছে</string>

    <string name="mode_vib">শুধু কম্পন</string>
    <string name="mode_vib_d">ফোন তার দিকের বালিশে কাঁপবে</string>
    <string name="mode_whisper">ফিসফিস অ্যালার্ম</string>
    <string name="mode_whisper_d">খুব আস্তে নরম সুর, ধীরে বাড়বে</string>
    <string name="mode_silent">নীরব ঢেউ</string>
    <string name="mode_silent_d">শব্দ নেই, শুধু আলতো কম্পন</string>
    <string name="mode_ear">ইয়ারফোন মোড</string>
    <string name="mode_ear_d">শব্দ শুধু ইয়ারফোনে</string>

    <string name="start_mission">মিশন শুরু করো</string>
    <string name="emergency">জরুরি</string>
    <string name="good_morning">সুপ্রভাত!</string>

    <string name="t_glass">গ্লাস</string>
    <string name="h_glass">একটা গ্লাস বা কাপ খুঁজে ক্যামেরায় দেখাও</string>
    <string name="t_brush">ব্রাশ</string>
    <string name="h_brush">টুথব্রাশ খুঁজে ক্যামেরায় দেখাও</string>

    <string name="notif_channel">অ্যালার্ম</string>
    <string name="ringing_text">%1$s, ওঠো — চুপিচুপি! 🤫</string>
    <string name="wakes_chip">জাগবে: %1$s</string>
    <string name="alarm_tune">🎵 অ্যালার্ম সুর</string>
    <string name="type_hint">নিচের লাইনটা হুবহু লেখো</string>
    <string name="type_done">হয়েছে ✔</string>
    <string name="emergency_cancel">বাতিল</string>
    <string name="happy_line">%1$s শান্তিতে ঘুমাচ্ছে… Zzz 💤\nকোনো ঝগড়া নেই! ❤️</string>
    <string name="happy_close">ঠিক আছে</string>
    <string name="dev_title">টেস্ট প্যানেল (P5-এ হোম স্ক্রিন আসবে)</string>
    <string name="dev_perm">নোটিফিকেশন অনুমতি দাও</string>
    <string name="dev_fs">ফুল-স্ক্রিন অনুমতি ঠিক করো</string>
    <string name="dev_test">১০ সেকেন্ড পরে টেস্ট অ্যালার্ম</string>
    <string name="dev_set1">১ মিনিট পরের আসল অ্যালার্ম সেট করো</string>
    <string name="dev_done">শিডিউল হয়েছে — ফোন লক করে অপেক্ষা করো</string>
</resources>
```

### app/src/main/res/values-en/strings.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Too Early Alarm</string>
    <string name="tagline">Wake up one person, without disturbing the other</string>
    <string name="default_boy">Boy</string>
    <string name="default_girl">Girl</string>
    <string name="p0_ok">✅ P0 ready — scaffold works</string>

    <string name="mode_vib">Vibration only</string>
    <string name="mode_vib_d">Phone buzzes on his side of the pillow</string>
    <string name="mode_whisper">Whisper alarm</string>
    <string name="mode_whisper_d">Very soft tune, slowly rising</string>
    <string name="mode_silent">Silent wave</string>
    <string name="mode_silent_d">No sound, gentle vibration only</string>
    <string name="mode_ear">Earphone mode</string>
    <string name="mode_ear_d">Sound only in earphones</string>

    <string name="start_mission">Start Mission</string>
    <string name="emergency">Emergency</string>
    <string name="good_morning">Good morning!</string>

    <string name="t_glass">Glass</string>
    <string name="h_glass">Find a glass or cup and show it to the camera</string>
    <string name="t_brush">Brush</string>
    <string name="h_brush">Find a toothbrush and show it to the camera</string>

    <string name="notif_channel">Alarm</string>
    <string name="ringing_text">%1$s, wake up — quietly! 🤫</string>
    <string name="wakes_chip">Wakes: %1$s</string>
    <string name="alarm_tune">🎵 Alarm tune</string>
    <string name="type_hint">Type this line exactly</string>
    <string name="type_done">Done ✔</string>
    <string name="emergency_cancel">Cancel</string>
    <string name="happy_line">%1$s is sleeping peacefully… Zzz 💤\nNo fight today! ❤️</string>
    <string name="happy_close">OK</string>
    <string name="dev_title">Test panel (home screen arrives in P5)</string>
    <string name="dev_perm">Allow notifications</string>
    <string name="dev_fs">Fix full-screen permission</string>
    <string name="dev_test">Test alarm in 10 seconds</string>
    <string name="dev_set1">Set a real alarm 1 minute from now</string>
    <string name="dev_done">Scheduled — lock the phone and wait</string>
</resources>
```

### app/src/main/res/values/arrays.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string-array name="phrases" translatable="false">
        <item>You got this</item>
        <item>Rise and shine</item>
        <item>Good morning</item>
        <item>Stay awake now</item>
        <item>Wake up legend</item>
    </string-array>
</resources>
```

### app/src/main/java/com/tooearly/alarm/MainActivity.kt
```kotlin
package com.tooearly.alarm

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.alarm.AlarmScheduler
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.AlarmRepository
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.data.WakeMode
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.TooEarlyTheme
import com.tooearly.alarm.util.Permissions
import kotlinx.coroutines.launch
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TooEarlyTheme { DevScreen() } }   // replaced by NavGraph/HomeScreen in P5
    }
}

@Composable
private fun modeLabel(m: WakeMode) = stringResource(
    when (m) {
        WakeMode.VIBRATION_ONLY -> R.string.mode_vib
        WakeMode.WHISPER -> R.string.mode_whisper
        WakeMode.SILENT_WAVE -> R.string.mode_silent
        WakeMode.EARPHONE_ONLY -> R.string.mode_ear
    }
)

@Composable
private fun DevScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ask = rememberAskPermissions()
    var mode by remember { mutableStateOf(WakeMode.WHISPER) }
    val done = stringResource(R.string.dev_done)

    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("😴 " + stringResource(R.string.app_name), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(stringResource(R.string.dev_title))
            WakeMode.entries.forEach { m ->
                Row(Modifier.fillMaxWidth().clickable { mode = m }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = mode == m, onClick = { mode = m })
                    Text(modeLabel(m))
                }
            }
            Button(onClick = { ask(Permissions.needed(ctx).filter { it == Manifest.permission.POST_NOTIFICATIONS }) },
                modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_perm)) }
            Button(onClick = { Permissions.fullScreenSettings(ctx)?.takeIf { !Permissions.canFullScreen(ctx) }?.let(ctx::startActivity) },
                modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_fs)) }
            Button(onClick = {
                AlarmScheduler.scheduleTest(ctx, AlarmModel(0, 0, 0, mode = mode, missions = setOf(MissionType.TYPE)))
                Toast.makeText(ctx, done, Toast.LENGTH_LONG).show()
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_test)) }
            Button(onClick = {
                scope.launch {
                    val repo = AlarmRepository(ctx)
                    val t = LocalTime.now().plusMinutes(1)
                    val a = AlarmModel(repo.nextId(), t.hour, t.minute, mode = mode, missions = setOf(MissionType.TYPE))
                    repo.upsert(a)
                    AlarmScheduler.schedule(ctx, a)
                    Toast.makeText(ctx, done, Toast.LENGTH_LONG).show()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_set1)) }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/TooEarlyApp.kt
```kotlin
package com.tooearly.alarm

import android.app.Application

class TooEarlyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: TooEarlyApp
            private set
    }
}
```

### app/src/main/java/com/tooearly/alarm/alarm/AlarmController.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/alarm/AlarmReceiver.kt
```kotlin
package com.tooearly.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tooearly.alarm.data.AlarmJson
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val app = ctx.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val testJson = intent.getStringExtra(AlarmScheduler.EXTRA_TEST_JSON)
                if (testJson != null) {
                    AlarmController.onFired(app, AlarmJson.decodeFromString(AlarmModel.serializer(), testJson), isTest = true)
                } else {
                    val repo = AlarmRepository(app)
                    val a = repo.get(intent.getIntExtra(AlarmScheduler.EXTRA_ID, -1)) ?: return@launch
                    if (!a.enabled) return@launch
                    AlarmController.onFired(app, a)
                    if (a.days.isEmpty()) repo.upsert(a.copy(enabled = false)) else AlarmScheduler.schedule(app, a)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/alarm/AlarmScheduler.kt
```kotlin
package com.tooearly.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.tooearly.alarm.MainActivity
import com.tooearly.alarm.data.AlarmJson
import com.tooearly.alarm.data.AlarmModel
import java.time.Instant
import java.time.ZoneId

object AlarmScheduler {
    const val ACTION = "com.tooearly.alarm.FIRE"
    const val EXTRA_ID = "alarm_id"
    const val EXTRA_TEST_JSON = "test_json"
    private const val TEST_ID = 0   // real alarm ids start at 1

    private fun am(ctx: Context) = ctx.getSystemService(AlarmManager::class.java)

    private fun fireIntent(ctx: Context, id: Int, testJson: String? = null): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java).setAction(ACTION).putExtra(EXTRA_ID, id)
        if (testJson != null) i.putExtra(EXTRA_TEST_JSON, testJson)
        return PendingIntent.getBroadcast(ctx, id, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun showIntent(ctx: Context) = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun schedule(ctx: Context, a: AlarmModel) {
        if (!a.enabled) { cancel(ctx, a.id); return }
        am(ctx).setAlarmClock(AlarmManager.AlarmClockInfo(nextTriggerMillis(a), showIntent(ctx)), fireIntent(ctx, a.id))
    }

    fun scheduleTest(ctx: Context, a: AlarmModel, delayMs: Long = 10_000L) {
        val json = AlarmJson.encodeToString(AlarmModel.serializer(), a)
        am(ctx).setAlarmClock(
            AlarmManager.AlarmClockInfo(System.currentTimeMillis() + delayMs, showIntent(ctx)),
            fireIntent(ctx, TEST_ID, json)
        )
    }

    fun cancel(ctx: Context, id: Int) = am(ctx).cancel(fireIntent(ctx, id))

    fun rescheduleAll(ctx: Context, list: List<AlarmModel>) =
        list.filter { it.enabled }.forEach { schedule(ctx, it) }

    fun nextTriggerMillis(a: AlarmModel, now: Long = System.currentTimeMillis()): Long {
        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        for (i in 0L..7L) {
            val d = today.plusDays(i)
            val t = d.atTime(a.hour, a.minute).atZone(zone).toInstant().toEpochMilli()
            if (t > now && (a.days.isEmpty() || d.dayOfWeek.value in a.days)) return t
        }
        return now + 24L * 60 * 60 * 1000
    }
}
```

### app/src/main/java/com/tooearly/alarm/alarm/AlarmService.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/alarm/BootReceiver.kt
```kotlin
package com.tooearly.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tooearly.alarm.data.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val app = ctx.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                AlarmScheduler.rescheduleAll(app, AlarmRepository(app).alarms.first())
            } finally {
                pending.finish()
            }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/alarm/NotificationFactory.kt
```kotlin
package com.tooearly.alarm.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.ui.ring.RingActivity
import com.tooearly.alarm.util.ampm
import com.tooearly.alarm.util.clock12

object NotificationFactory {
    const val CHANNEL = "alarm_ring"

    fun ensureChannel(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) != null) return
        val ch = NotificationChannel(CHANNEL, ctx.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)          // sound handled by SoundPlayer
            enableVibration(false)        // vibration handled by VibrationEngine
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(ch)
    }

    fun build(ctx: Context, a: AlarmModel): Notification {
        ensureChannel(ctx)
        val open = PendingIntent.getActivity(
            ctx, 1,
            Intent(ctx, RingActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val name = a.boyName.ifBlank { ctx.getString(R.string.default_boy) }
        return NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle("⏰ ${clock12(a.hour, a.minute)} ${ampm(a.hour)}")
            .setContentText(ctx.getString(R.string.ringing_text, name))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(open)
            .setFullScreenIntent(open, true)
            .build()
    }
}
```

### app/src/main/java/com/tooearly/alarm/alarm/SoundPlayer.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/alarm/VibrationEngine.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/data/AlarmModel.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/data/AlarmRepository.kt
```kotlin
package com.tooearly.alarm.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer

class AlarmRepository(context: Context) {
    private val ds = context.applicationContext.appDataStore
    private val key = stringPreferencesKey("alarms_json")
    private val ser = ListSerializer(AlarmModel.serializer())

    private fun decode(s: String?): List<AlarmModel> =
        s?.let { runCatching { AlarmJson.decodeFromString(ser, it) }.getOrNull() } ?: emptyList()

    val alarms: Flow<List<AlarmModel>> = ds.data.map { decode(it[key]) }

    suspend fun get(id: Int): AlarmModel? = alarms.first().firstOrNull { it.id == id }
    suspend fun upsert(alarm: AlarmModel) = write { l -> l.filterNot { it.id == alarm.id } + alarm }
    suspend fun delete(id: Int) = write { l -> l.filterNot { it.id == id } }
    suspend fun nextId(): Int = (alarms.first().maxOfOrNull { it.id } ?: 0) + 1

    private suspend fun write(f: (List<AlarmModel>) -> List<AlarmModel>) {
        ds.edit { p ->
            val out = f(decode(p[key])).sortedBy { it.hour * 60 + it.minute }
            p[key] = AlarmJson.encodeToString(ser, out)
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/data/SettingsStore.kt
```kotlin
package com.tooearly.alarm.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "tooearly")

object SettingsStore {
    private val STORY = booleanPreferencesKey("story_seen")
    private val ACTIVE = intPreferencesKey("active_alarm_id")

    fun storySeen(ctx: Context): Flow<Boolean> = ctx.appDataStore.data.map { it[STORY] ?: false }
    suspend fun setStorySeen(ctx: Context, v: Boolean = true) { ctx.appDataStore.edit { it[STORY] = v } }
    suspend fun activeAlarmId(ctx: Context): Int? = ctx.appDataStore.data.first()[ACTIVE]
    suspend fun setActiveAlarmId(ctx: Context, id: Int?) {
        ctx.appDataStore.edit { if (id == null) it.remove(ACTIVE) else it[ACTIVE] = id }
    }
}
```

### app/src/main/java/com/tooearly/alarm/mission/Mission.kt
```kotlin
package com.tooearly.alarm.mission

const val EMERGENCY_WAIT_SECONDS = 30
```

### app/src/main/java/com/tooearly/alarm/mission/MissionHost.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/mission/MissionPicker.kt
```kotlin
package com.tooearly.alarm.mission

import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType

object MissionPicker {
    /** P6 adds SCAN and VOICE here when implemented. */
    private val implemented = setOf(MissionType.TYPE)

    fun buildQueue(a: AlarmModel): List<MissionType> =
        a.missions.filter { it in implemented }.shuffled().ifEmpty { listOf(MissionType.TYPE) }
}
```

### app/src/main/java/com/tooearly/alarm/mission/MissionTargets.kt
```kotlin
package com.tooearly.alarm.mission

import com.tooearly.alarm.R

/** labels = COCO class names (MediaPipe EfficientDet). Used from P6. */
enum class ScanTarget(val titleRes: Int, val hintRes: Int, val labels: Set<String>) {
    GLASS(R.string.t_glass, R.string.h_glass, setOf("cup", "wine glass", "bottle")),
    BRUSH(R.string.t_brush, R.string.h_brush, setOf("toothbrush"))
}
```

### app/src/main/java/com/tooearly/alarm/mission/typing/TypeMissionScreen.kt
```kotlin
package com.tooearly.alarm.mission.typing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.ring.EmergencyButton
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.TextDim

@Composable
fun TypeMissionScreen(phrase: String, onSuccess: () -> Unit, onEmergency: () -> Unit) {
    var typed by remember { mutableStateOf("") }
    val ok = typed.trim().equals(phrase, ignoreCase = true)
    val bad = typed.isNotEmpty() && !phrase.startsWith(typed, ignoreCase = true)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    NightBackground {
        Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                EmergencyButton(onFinished = onEmergency)
            }
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.type_hint), color = TextDim, fontSize = 16.sp)
            Text(phrase, color = Accent, fontSize = 34.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 12.dp))
            OutlinedTextField(
                value = typed, onValueChange = { typed = it },
                isError = bad, singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focus)
            )
            Text("${typed.length} / ${phrase.length}", color = TextDim, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(16.dp))
            Button(onClick = onSuccess, enabled = ok, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.type_done), fontSize = 18.sp)
            }
            Spacer(Modifier.weight(0.4f))
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/common/CatGif.kt
```kotlin
package com.tooearly.alarm.ui.common

import android.os.Build
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder

/** Shows assets/cat.gif (user-supplied). Falls back to a bouncing 🐱. */
@Composable
fun CatGif(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val has = remember { runCatching { ctx.assets.list("")?.contains("cat.gif") == true }.getOrDefault(false) }
    if (has) {
        val loader = remember {
            ImageLoader.Builder(ctx).components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory()) else add(GifDecoder.Factory())
            }.build()
        }
        AsyncImage(
            model = "file:///android_asset/cat.gif",
            imageLoader = loader,
            contentDescription = null,
            modifier = modifier
        )
    } else {
        val t = rememberInfiniteTransition(label = "bounce")
        val dy by t.animateFloat(0f, -24f, infiniteRepeatable(tween(400), RepeatMode.Reverse), label = "dy")
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("🐱", fontSize = 96.sp, modifier = Modifier.offset(y = dy.dp))
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/common/NightBackground.kt
```kotlin
package com.tooearly.alarm.ui.common

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.tooearly.alarm.ui.theme.NightBottom
import com.tooearly.alarm.ui.theme.NightTop
import kotlin.random.Random

@Composable
fun NightBackground(content: @Composable BoxScope.() -> Unit) {
    val t = rememberInfiniteTransition(label = "stars")
    val alpha by t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "a")
    val stars = remember { List(40) { Triple(Random.nextFloat(), Random.nextFloat() * 0.6f, Random.nextFloat()) } }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(NightTop, NightBottom)))) {
        Canvas(Modifier.fillMaxSize()) {
            stars.forEach { (x, y, p) ->
                drawCircle(
                    Color.White.copy(alpha = (alpha * (0.4f + 0.6f * p)).coerceIn(0f, 1f)),
                    radius = 1.5f + 2f * p,
                    center = Offset(x * size.width, y * size.height)
                )
            }
        }
        content()
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/common/PermissionGate.kt
```kotlin
package com.tooearly.alarm.ui.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/** Returns a function: ask(listOfPermissions). No-op when the list is empty. */
@Composable
fun rememberAskPermissions(onResult: (Map<String, Boolean>) -> Unit = {}): (List<String>) -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions(), onResult)
    return { perms -> if (perms.isNotEmpty()) launcher.launch(perms.toTypedArray()) }
}
```

### app/src/main/java/com/tooearly/alarm/ui/happy/HappyEndingScreen.kt
```kotlin
package com.tooearly.alarm.ui.happy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.theme.Accent

@Composable
fun HappyEndingScreen(boy: String, girl: String, onClose: () -> Unit) {
    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("😊🛏️💤", fontSize = 80.sp)
            Text(stringResource(R.string.good_morning) + " $boy", fontSize = 28.sp,
                fontWeight = FontWeight.Bold, color = Accent, modifier = Modifier.padding(top = 16.dp))
            Text(stringResource(R.string.happy_line, girl), fontSize = 18.sp,
                textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.happy_close), fontSize = 18.sp)
            }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/ring/EmergencyButton.kt
```kotlin
package com.tooearly.alarm.ui.ring

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tooearly.alarm.R
import com.tooearly.alarm.mission.EMERGENCY_WAIT_SECONDS
import com.tooearly.alarm.ui.theme.TextDim
import kotlinx.coroutines.delay

/** "Emergency >" — escape hatch that only works after a 30 s wait (cancellable). */
@Composable
fun EmergencyButton(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    var running by remember { mutableStateOf(false) }
    var left by remember { mutableIntStateOf(EMERGENCY_WAIT_SECONDS) }

    LaunchedEffect(running) {
        if (running) {
            left = EMERGENCY_WAIT_SECONDS
            while (left > 0) { delay(1000); left-- }
            running = false
            onFinished()
        }
    }

    if (!running) {
        TextButton(onClick = { running = true }, modifier = modifier) {
            Text(stringResource(R.string.emergency) + " >", color = TextDim)
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Text("⏳ $left", color = TextDim, modifier = Modifier.padding(end = 4.dp))
            TextButton(onClick = { running = false }) { Text(stringResource(R.string.emergency_cancel)) }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/ring/RingActivity.kt
```kotlin
package com.tooearly.alarm.ui.ring

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tooearly.alarm.R
import com.tooearly.alarm.alarm.AlarmController
import com.tooearly.alarm.alarm.RingState
import com.tooearly.alarm.mission.MissionHost
import com.tooearly.alarm.ui.happy.HappyEndingScreen
import com.tooearly.alarm.ui.theme.TooEarlyTheme

class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        // Back is ignored: the alarm can only be dismissed via a mission / emergency wait.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        })
        setContent { TooEarlyTheme { RingRoot(onFinish = { finish() }) } }
    }
}

@Composable
private fun RingRoot(onFinish: () -> Unit) {
    val ctx = LocalContext.current
    val s by AlarmController.state.collectAsStateWithLifecycle()
    when (val st = s) {
        RingState.Idle -> LaunchedEffect(Unit) { onFinish() }
        is RingState.Ringing -> RingScreen(st) { AlarmController.startMissions(ctx) }
        is RingState.Mission -> MissionHost(
            st,
            onPassed = { AlarmController.missionPassed() },
            onEmergency = { AlarmController.emergencyDismiss(ctx) }
        )
        is RingState.Done -> HappyEndingScreen(
            boy = st.alarm.boyName.ifBlank { stringResource(R.string.default_boy) },
            girl = st.alarm.girlName.ifBlank { stringResource(R.string.default_girl) }
        ) { AlarmController.reset(); onFinish() }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/ring/RingScreen.kt
```kotlin
package com.tooearly.alarm.ui.ring

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.alarm.RingState
import com.tooearly.alarm.ui.common.CatGif
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.ui.theme.Danger
import com.tooearly.alarm.util.ampm
import com.tooearly.alarm.util.clock12

@Composable
fun RingScreen(state: RingState.Ringing, onStart: () -> Unit) {
    val a = state.alarm
    val boy = a.boyName.ifBlank { stringResource(R.string.default_boy) }
    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(clock12(a.hour, a.minute), fontSize = 72.sp, fontWeight = FontWeight.Light, color = Accent)
                Text(ampm(a.hour), fontSize = 18.sp)
                Chip(stringResource(R.string.wakes_chip, boy), Modifier.padding(top = 12.dp))
            }
            CatGif(Modifier.size(220.dp))
            Chip(stringResource(R.string.alarm_tune))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier.fillMaxWidth().height(64.dp)
            ) { Text(stringResource(R.string.start_mission), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Chip(text: String, modifier: Modifier = Modifier) {
    Surface(color = CardColor, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 15.sp)
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/theme/Color.kt
```kotlin
package com.tooearly.alarm.ui.theme

import androidx.compose.ui.graphics.Color

val NightTop = Color(0xFF0B1330)
val NightBottom = Color(0xFF1B2A5C)
val Accent = Color(0xFFFFC857)
val Danger = Color(0xFFE5383B)
val CardColor = Color(0x14FFFFFF)
val TextMain = Color(0xFFF2F4FF)
val TextDim = Color(0xB3F2F4FF)
```

### app/src/main/java/com/tooearly/alarm/ui/theme/Theme.kt
```kotlin
package com.tooearly.alarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun TooEarlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, onPrimary = NightTop,
            background = NightTop, onBackground = TextMain,
            surface = NightBottom, onSurface = TextMain,
            error = Danger
        ),
        typography = AppTypography,
        content = content
    )
}
```

### app/src/main/java/com/tooearly/alarm/ui/theme/Type.kt
```kotlin
package com.tooearly.alarm.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AppTypography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp),
    bodyLarge = TextStyle(fontSize = 17.sp)
)
```

### app/src/main/java/com/tooearly/alarm/util/Permissions.kt
```kotlin
package com.tooearly.alarm.util

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

object Permissions {
    fun needed(ctx: Context): List<String> = buildList {
        if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        add(Manifest.permission.CAMERA)
        add(Manifest.permission.RECORD_AUDIO)
    }.filter { ContextCompat.checkSelfPermission(ctx, it) != PackageManager.PERMISSION_GRANTED }

    fun canFullScreen(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 34)
            ctx.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
        else true

    fun fullScreenSettings(ctx: Context): Intent? =
        if (Build.VERSION.SDK_INT >= 34)
            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${ctx.packageName}"))
        else null
}
```

### app/src/main/java/com/tooearly/alarm/util/TimeFormat.kt
```kotlin
package com.tooearly.alarm.util

import java.util.Locale

fun clock12(h: Int, m: Int): String =
    "%d:%02d".format(Locale.US, if (h % 12 == 0) 12 else h % 12, m)

fun ampm(h: Int): String = if (h < 12) "AM" else "PM"
```

### README.md (changed)
- §13: P1–P4 টিক (PATCH5)
- §18 "Contract amendments" যোগ
