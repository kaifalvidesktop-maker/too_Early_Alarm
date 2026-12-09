# PATCH6 — P5 Home/Story/Nav + P6 Missions (Scan, Voice)

## আগে যা লাগবে
- Scan মিশনের জন্য `app/src/main/assets/efficientdet_lite0.tflite` (Google MediaPipe অফিসিয়াল EfficientDet-Lite0) রাখো। না থাকলে SCAN বাদ পড়ে, TYPE চলে।
- ঐচ্ছিক: `res/raw/alarm_music.mp3`, `assets/cat.gif`।

## DECISIONS
- NavGraph: home + story; প্রথমবার গল্প অটো খোলে (`storySeen` ফ্ল্যাগ)।
- নতুন অ্যালার্মের ডিফল্ট মিশন: SCAN + TYPE; ডিফল্ট মোড: WHISPER।
- স্ক্যান বক্স আনুমানিক; ৩০ সেকেন্ডে টাইম আউট হলে টার্গেট বদলায়, অ্যালার্ম বন্ধ হয় না।
- ক্যামেরা/মাইক অনুমতি ছাড়া মিশন কিউতে আসে না।

## BREAKING
- `MainActivity` এখন NavGraph দেখায় (DevScreen বাদ)।
- `MissionPicker`/`MissionHost` পরিবর্তিত (README §19)।

## ফাইল ও কোড

### gradle/libs.versions.toml
```toml
[versions]
agp = "8.7.3"
kotlin = "2.0.21"
coreKtx = "1.15.0"
activityCompose = "1.9.3"
composeBom = "2024.12.01"
navCompose = "2.8.5"
lifecycle = "2.8.7"
datastore = "1.1.1"
serialization = "1.7.3"
coroutines = "1.9.0"
coil = "2.7.0"
camerax = "1.4.0"
mediapipe = "0.10.14"

[libraries]
androidx-core-ktx = { module = "androidx.core:core-ktx", version.ref = "coreKtx" }
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { module = "androidx.compose.ui:ui" }
androidx-compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
androidx-compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
androidx-compose-material3 = { module = "androidx.compose.material3:material3" }
androidx-navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navCompose" }
androidx-lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "serialization" }
kotlinx-coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
coil-compose = { module = "io.coil-kt:coil-compose", version.ref = "coil" }
coil-gif = { module = "io.coil-kt:coil-gif", version.ref = "coil" }
androidx-camera-core = { module = "androidx.camera:camera-core", version.ref = "camerax" }
androidx-camera-camera2 = { module = "androidx.camera:camera-camera2", version.ref = "camerax" }
androidx-camera-lifecycle = { module = "androidx.camera:camera-lifecycle", version.ref = "camerax" }
androidx-camera-view = { module = "androidx.camera:camera-view", version.ref = "camerax" }
mediapipe-tasks-vision = { module = "com.google.mediapipe:tasks-vision", version.ref = "mediapipe" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

### app/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.tooearly.alarm"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tooearly.alarm"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mediapipe.tasks.vision)
}
```

### app/proguard-rules.pro
```pro
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.tooearly.alarm.**$$serializer { *; }
-keepclassmembers class com.tooearly.alarm.** { *** Companion; }
-keepclasseswithmembers class com.tooearly.alarm.** { kotlinx.serialization.KSerializer serializer(...); }
-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.mediapipe.**
-dontwarn com.google.protobuf.**
```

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

    <queries>
        <intent><action android:name="android.speech.RecognitionService" /></intent>
    </queries>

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

    <string name="home_empty">কোনো অ্যালার্ম নেই — নিচের + চাপো</string>
    <string name="new_alarm">নতুন অ্যালার্ম</string>
    <string name="save">সংরক্ষণ</string>
    <string name="delete">মুছো</string>
    <string name="test_10">টেস্ট (১০ সেকেন্ড)</string>
    <string name="boy_label">যাকে জাগাবে</string>
    <string name="girl_label">যে ঘুমাবে</string>
    <string name="mission_scan">📷 স্ক্যান</string>
    <string name="mission_type">⌨️ টাইপ</string>
    <string name="mission_voice">🎤 ভয়েস</string>
    <string name="whisper_cap">ফিসফিস সর্বোচ্চ ভলিউম: %1$d%%</string>
    <string name="escalate">না উঠলে ধীরে জোরে করো</string>
    <string name="fs_warn">ফুল-স্ক্রিন অনুমতি না দিলে লক স্ক্রিনে অ্যালার্ম দেখা যাবে না</string>
    <string name="fs_btn">অনুমতি</string>
    <string name="story_btn">📖 গল্প দেখো</string>
    <string name="next_scene">পরের দৃশ্য →</string>
    <string name="story_finish">অ্যালার্ম সেট করি ✔</string>
    <string name="once">একবার</string>
    <string name="everyday">প্রতিদিন</string>
    <string name="s1_t">রাত ১১টা</string>
    <string name="s1_b">%1$s আর %2$s একই বিছানায় ঘুমাচ্ছে। অন্ধকার ঘর, নরম কম্বল। কী শান্তি!</string>
    <string name="s2_t">সকাল ৫:০০</string>
    <string name="s2_b">%1$s-এর অ্যালার্ম: "পিঁ পিঁ পিঁ!!!" ভয়ংকর জোরে!</string>
    <string name="s3_t">%2$s জেগে গেছে!</string>
    <string name="s3_b">কম্বলে মুখ ঢেকে মনে মনে: "এত সকালে!! আমার বয়ফ্রেন্ডের অ্যালার্ম এত Too Early কেন?!"</string>
    <string name="s4_t">প্রতিদিন একই কাণ্ড</string>
    <string name="s4_b">%1$s চুপিচুপি বেরোয়, কিন্তু %2$s-এর ঘুম আর আসে না। রোজ ঝগড়া! 😤</string>
    <string name="s5_t">সমাধান!</string>
    <string name="s5_b">তারা বানাল Too Early Alarm — শুধু %1$s জাগবে, %2$s নয়।</string>
    <string name="s6_t">সুখের সমাপ্তি</string>
    <string name="s6_b">%1$s নিঃশব্দে উঠল। %2$s শান্তিতে ঘুমাচ্ছে। কোনো ঝগড়া নেই! ❤️</string>
    <string name="scan_find">এটা খুঁজে বের করো</string>
    <string name="scan_need_cam">ক্যামেরার অনুমতি লাগবে</string>
    <string name="scan_grant">অনুমতি দাও</string>
    <string name="voice_title">বিটের সাথে শব্দটা বলো, অ্যালার্ম বন্ধ হবে</string>
    <string name="voice_wait">অপেক্ষা…</string>
    <string name="voice_listen">শুনছি… বলো!</string>
    <string name="voice_again">আবার বলো</string>
    <string name="voice_go">Go!</string>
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

    <string name="home_empty">No alarms yet — tap + below</string>
    <string name="new_alarm">New alarm</string>
    <string name="save">Save</string>
    <string name="delete">Delete</string>
    <string name="test_10">Test (10 s)</string>
    <string name="boy_label">Who wakes up</string>
    <string name="girl_label">Who sleeps</string>
    <string name="mission_scan">📷 Scan</string>
    <string name="mission_type">⌨️ Type</string>
    <string name="mission_voice">🎤 Voice</string>
    <string name="whisper_cap">Whisper max volume: %1$d%%</string>
    <string name="escalate">Slowly get louder if not up</string>
    <string name="fs_warn">Without full-screen permission the alarm will not show on the lock screen</string>
    <string name="fs_btn">Allow</string>
    <string name="story_btn">📖 Watch story</string>
    <string name="next_scene">Next scene →</string>
    <string name="story_finish">Set my alarm ✔</string>
    <string name="once">Once</string>
    <string name="everyday">Every day</string>
    <string name="s1_t">11 PM</string>
    <string name="s1_b">%1$s and %2$s sleep in the same bed. Dark room, soft blanket. So peaceful!</string>
    <string name="s2_t">5:00 AM</string>
    <string name="s2_b">%1$s\'s alarm: "BEEP BEEP BEEP!!!" scary loud!</string>
    <string name="s3_t">%2$s woke up!</string>
    <string name="s3_b">Face under the blanket: "WHAT is my boyfriend\'s alarm, why so early, too early for all this!"</string>
    <string name="s4_t">Every single day</string>
    <string name="s4_b">%1$s sneaks out quietly, but %2$s cannot sleep again. Daily fight! 😤</string>
    <string name="s5_t">The solution!</string>
    <string name="s5_b">They made Too Early Alarm — wakes only %1$s, not %2$s.</string>
    <string name="s6_t">Happy ending</string>
    <string name="s6_b">%1$s got up silently. %2$s sleeps peacefully. No fight! ❤️</string>
    <string name="scan_find">Find this</string>
    <string name="scan_need_cam">Camera permission needed</string>
    <string name="scan_grant">Allow</string>
    <string name="voice_title">Say the word on beat to turn off the alarm</string>
    <string name="voice_wait">Waiting…</string>
    <string name="voice_listen">Listening… say it!</string>
    <string name="voice_again">Say it again</string>
    <string name="voice_go">Go!</string>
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
    <string-array name="voice_words" translatable="false">
        <item>Wake up</item><item>Hey</item><item>Get ready</item><item>Go go</item>
        <item>Good morning</item><item>Rise</item><item>Ready</item><item>Shine</item>
    </string-array>
</resources>
```

### app/src/main/res/values/arrays_ui.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string-array name="day_short">
        <item>সোম</item><item>মঙ্গল</item><item>বুধ</item><item>বৃহ</item><item>শুক্র</item><item>শনি</item><item>রবি</item>
    </string-array>
</resources>
```

### app/src/main/res/values-en/arrays_ui.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string-array name="day_short">
        <item>Mon</item><item>Tue</item><item>Wed</item><item>Thu</item><item>Fri</item><item>Sat</item><item>Sun</item>
    </string-array>
</resources>
```

### app/src/main/java/com/tooearly/alarm/MainActivity.kt
```kotlin
package com.tooearly.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tooearly.alarm.ui.nav.NavGraph
import com.tooearly.alarm.ui.theme.TooEarlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TooEarlyTheme { NavGraph() } }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/home/HomeViewModel.kt
```kotlin
package com.tooearly.alarm.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tooearly.alarm.alarm.AlarmScheduler
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.AlarmRepository
import com.tooearly.alarm.data.SettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUi(
    val alarms: List<AlarmModel> = emptyList(),
    val storySeen: Boolean = true,
    val loaded: Boolean = false
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx = app.applicationContext
    private val repo = AlarmRepository(ctx)

    val ui: StateFlow<HomeUi> =
        combine(repo.alarms, SettingsStore.storySeen(ctx)) { a, s -> HomeUi(a, s, true) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUi())

    /** id == 0 means a new alarm. */
    fun save(a: AlarmModel) = viewModelScope.launch {
        val x = if (a.id == 0) a.copy(id = repo.nextId()) else a
        repo.upsert(x)
        AlarmScheduler.schedule(ctx, x)
    }

    fun toggle(a: AlarmModel) = save(a.copy(enabled = !a.enabled))

    fun delete(a: AlarmModel) = viewModelScope.launch {
        AlarmScheduler.cancel(ctx, a.id)
        repo.delete(a.id)
    }

    fun test(a: AlarmModel) = AlarmScheduler.scheduleTest(ctx, a)

    fun markStorySeen() = viewModelScope.launch { SettingsStore.setStorySeen(ctx) }
}
```

### app/src/main/java/com/tooearly/alarm/ui/nav/NavGraph.kt
```kotlin
package com.tooearly.alarm.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.home.HomeScreen
import com.tooearly.alarm.ui.home.HomeViewModel
import com.tooearly.alarm.ui.story.StoryScreen

@Composable
fun NavGraph() {
    val nav = rememberNavController()
    val vm: HomeViewModel = viewModel()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val first = ui.alarms.firstOrNull()
    val boy = first?.boyName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.default_boy)
    val girl = first?.girlName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.default_girl)

    NavHost(nav, startDestination = "home") {
        composable("home") { HomeScreen(vm) { nav.navigate("story") } }
        composable("story") {
            StoryScreen(boy, girl) { vm.markStorySeen(); nav.popBackStack() }
        }
    }
    LaunchedEffect(ui.loaded, ui.storySeen) {
        if (ui.loaded && !ui.storySeen) nav.navigate("story")
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/home/ModePicker.kt
```kotlin
package com.tooearly.alarm.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.data.WakeMode
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.ui.theme.TextDim

fun modeEmoji(m: WakeMode) = when (m) {
    WakeMode.VIBRATION_ONLY -> "📳"
    WakeMode.WHISPER -> "🤫"
    WakeMode.SILENT_WAVE -> "🌙"
    WakeMode.EARPHONE_ONLY -> "🎧"
}

@Composable
fun ModePicker(selected: WakeMode, onSelect: (WakeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WakeMode.entries.forEach { m ->
            val (t, d) = when (m) {
                WakeMode.VIBRATION_ONLY -> R.string.mode_vib to R.string.mode_vib_d
                WakeMode.WHISPER -> R.string.mode_whisper to R.string.mode_whisper_d
                WakeMode.SILENT_WAVE -> R.string.mode_silent to R.string.mode_silent_d
                WakeMode.EARPHONE_ONLY -> R.string.mode_ear to R.string.mode_ear_d
            }
            val sel = m == selected
            Surface(
                color = if (sel) Accent.copy(alpha = 0.2f) else CardColor,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().clickable { onSelect(m) }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(modeEmoji(m), fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(t), fontWeight = FontWeight.Bold)
                        Text(stringResource(d), color = TextDim, fontSize = 13.sp)
                    }
                    if (sel) Text("✔", color = Accent)
                }
            }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/home/AlarmEditSheet.kt
```kotlin
package com.tooearly.alarm.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tooearly.alarm.R
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.data.WakeMode
import com.tooearly.alarm.ui.theme.NightBottom

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditSheet(
    initial: AlarmModel,
    onDismiss: () -> Unit,
    onSave: (AlarmModel) -> Unit,
    onDelete: (() -> Unit)?,
    onTest: (AlarmModel) -> Unit
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tp = rememberTimePickerState(initial.hour, initial.minute, is24Hour = false)
    var boy by remember { mutableStateOf(initial.boyName) }
    var girl by remember { mutableStateOf(initial.girlName) }
    var mode by remember { mutableStateOf(initial.mode) }
    var missions by remember { mutableStateOf(initial.missions) }
    var days by remember { mutableStateOf(initial.days) }
    var cap by remember { mutableFloatStateOf(initial.maxVolumePercent.toFloat()) }
    var esc by remember { mutableStateOf(initial.escalate) }
    val dayNames = stringArrayResource(R.array.day_short)

    fun build() = initial.copy(
        hour = tp.hour, minute = tp.minute, enabled = true, days = days, mode = mode,
        missions = missions, boyName = boy.trim(), girlName = girl.trim(),
        maxVolumePercent = cap.toInt(), escalate = esc
    )

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = NightBottom) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { TimePicker(tp) }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(boy, { boy = it }, singleLine = true, label = { Text(stringResource(R.string.boy_label)) }, modifier = Modifier.weight(1f))
                OutlinedTextField(girl, { girl = it }, singleLine = true, label = { Text(stringResource(R.string.girl_label)) }, modifier = Modifier.weight(1f))
            }

            ModePicker(mode) { mode = it }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    MissionType.SCAN to R.string.mission_scan,
                    MissionType.TYPE to R.string.mission_type,
                    MissionType.VOICE to R.string.mission_voice
                ).forEach { (m, label) ->
                    FilterChip(
                        selected = m in missions,
                        onClick = {
                            val n = if (m in missions) missions - m else missions + m
                            if (n.isNotEmpty()) missions = n
                        },
                        label = { Text(stringResource(label)) }
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayNames.forEachIndexed { i, n ->
                    val d = i + 1
                    FilterChip(selected = d in days, onClick = { days = if (d in days) days - d else days + d }, label = { Text(n) })
                }
            }
            Text(
                if (days.isEmpty()) stringResource(R.string.once) else if (days.size == 7) stringResource(R.string.everyday) else "",
                style = MaterialTheme.typography.bodySmall
            )

            if (mode == WakeMode.WHISPER || mode == WakeMode.EARPHONE_ONLY) {
                Text(stringResource(R.string.whisper_cap, cap.toInt()))
                Slider(cap, { cap = it }, valueRange = 5f..60f, steps = 10)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(esc, { esc = it })
                Text(stringResource(R.string.escalate), modifier = Modifier.padding(start = 12.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { onSave(build()) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.save)) }
                OutlinedButton(onClick = { onTest(build()) }) { Text(stringResource(R.string.test_10)) }
            }
            if (onDelete != null) {
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/home/HomeScreen.kt
```kotlin
package com.tooearly.alarm.ui.home

import android.Manifest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tooearly.alarm.R
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.ui.theme.NightTop
import com.tooearly.alarm.ui.theme.TextDim
import com.tooearly.alarm.util.Permissions
import com.tooearly.alarm.util.ampm
import com.tooearly.alarm.util.clock12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel, onOpenStory: () -> Unit) {
    val ctx = LocalContext.current
    val ui by vm.ui.collectAsStateWithLifecycle()
    val ask = rememberAskPermissions()
    var editing by remember { mutableStateOf<AlarmModel?>(null) }
    var fsOk by remember { mutableStateOf(Permissions.canFullScreen(ctx)) }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) fsOk = Permissions.canFullScreen(ctx) }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }

    NightBackground {
        Box(Modifier.fillMaxSize().systemBarsPadding()) {
            LazyColumn(
                contentPadding = PaddingValues(20.dp, 20.dp, 20.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😴 " + stringResource(R.string.app_name), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Accent)
                        Text(stringResource(R.string.tagline), color = TextDim, textAlign = TextAlign.Center)
                        TextButton(onClick = onOpenStory) { Text(stringResource(R.string.story_btn)) }
                    }
                }
                if (!fsOk) item {
                    Surface(color = CardColor, shape = RoundedCornerShape(20.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.fs_warn), Modifier.weight(1f), fontSize = 13.sp)
                            TextButton(onClick = { Permissions.fullScreenSettings(ctx)?.let(ctx::startActivity) }) {
                                Text(stringResource(R.string.fs_btn))
                            }
                        }
                    }
                }
                if (ui.loaded && ui.alarms.isEmpty()) item {
                    Text(stringResource(R.string.home_empty), color = TextDim, modifier = Modifier.padding(top = 40.dp).fillMaxWidth(), textAlign = TextAlign.Center)
                }
                items(ui.alarms, key = { it.id }) { a ->
                    AlarmCard(a, onClick = { editing = a }, onToggle = { vm.toggle(a) })
                }
            }
            FloatingActionButton(
                onClick = { editing = AlarmModel(0, 5, 0, missions = setOf(MissionType.SCAN, MissionType.TYPE)) },
                containerColor = Accent, contentColor = NightTop,
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            ) { Text("+", fontSize = 28.sp) }
        }
    }

    editing?.let { a ->
        AlarmEditSheet(
            initial = a,
            onDismiss = { editing = null },
            onSave = { s ->
                vm.save(s)
                ask(Permissions.needed(ctx).filter { p ->
                    p == Manifest.permission.POST_NOTIFICATIONS ||
                        (p == Manifest.permission.CAMERA && MissionType.SCAN in s.missions) ||
                        (p == Manifest.permission.RECORD_AUDIO && MissionType.VOICE in s.missions)
                })
                editing = null
            },
            onDelete = if (a.id != 0) ({ vm.delete(a); editing = null }) else null,
            onTest = { vm.test(it) }
        )
    }
}

@Composable
private fun AlarmCard(a: AlarmModel, onClick: () -> Unit, onToggle: () -> Unit) {
    val boy = a.boyName.ifBlank { stringResource(R.string.default_boy) }
    val girl = a.girlName.ifBlank { stringResource(R.string.default_girl) }
    val names = stringArrayResource(R.array.day_short)
    val days = when {
        a.days.isEmpty() -> stringResource(R.string.once)
        a.days.size == 7 -> stringResource(R.string.everyday)
        else -> a.days.sorted().joinToString(" ") { names[it - 1] }
    }
    Surface(color = CardColor, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(clock12(a.hour, a.minute), fontSize = 40.sp, fontWeight = FontWeight.Light, color = if (a.enabled) Accent else TextDim)
                    Text(" " + ampm(a.hour), modifier = Modifier.padding(bottom = 6.dp))
                }
                Text("🧑 $boy • 👧 $girl 💤", color = TextDim, fontSize = 13.sp)
                Text("$days  ${modeEmoji(a.mode)}", color = TextDim, fontSize = 13.sp)
            }
            Switch(a.enabled, { onToggle() })
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/story/StoryScreen.kt
```kotlin
package com.tooearly.alarm.ui.story

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.theme.Accent

private data class Scene(val art: String, val title: Int, val body: Int)

private val scenes = listOf(
    Scene("🌙🛏️😴", R.string.s1_t, R.string.s1_b),
    Scene("⏰", R.string.s2_t, R.string.s2_b),
    Scene("😡🫣🛏️", R.string.s3_t, R.string.s3_b),
    Scene("🥷🚶", R.string.s4_t, R.string.s4_b),
    Scene("💡📱", R.string.s5_t, R.string.s5_b),
    Scene("😊🛏️💤", R.string.s6_t, R.string.s6_b)
)

@Composable
fun StoryScreen(boy: String, girl: String, onFinish: () -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    val t = rememberInfiniteTransition(label = "shake")
    val rot by t.animateFloat(-8f, 8f, infiniteRepeatable(tween(80), RepeatMode.Reverse), label = "r")
    val s = scenes[i]
    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Crossfade(i, label = "art") { idx ->
                    Text(scenes[idx].art, fontSize = 84.sp, modifier = Modifier.rotate(if (idx == 1) rot else 0f))
                }
            }
            Text(stringResource(s.title, boy, girl), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(stringResource(s.body, boy, girl), fontSize = 18.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp))
            Button(
                onClick = { if (i < scenes.lastIndex) i++ else onFinish() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(if (i < scenes.lastIndex) R.string.next_scene else R.string.story_finish), fontSize = 18.sp)
            }
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/util/Fuzzy.kt
```kotlin
package com.tooearly.alarm.util

fun levenshtein(a: String, b: String): Int {
    val dp = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        var prev = dp[0]
        dp[0] = i
        for (j in 1..b.length) {
            val tmp = dp[j]
            dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
            prev = tmp
        }
    }
    return dp[b.length]
}

private fun norm(s: String) = s.lowercase().filter { it.isLetter() }

/** Case-insensitive, punctuation-free match allowing 1 typo; "hey" inside "hey there" also counts. */
fun speechMatches(heard: String, target: String): Boolean {
    val h = norm(heard); val t = norm(target)
    return t.isNotEmpty() && (h == t || h.contains(t) || levenshtein(h, t) <= 1)
}
```

### app/src/main/java/com/tooearly/alarm/mission/scan/ObjectScanner.kt
```kotlin
package com.tooearly.alarm.mission.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.RectF
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector

/** COCO detector (assets/efficientdet_lite0.tflite). Needs 3 consecutive hits. */
class ObjectScanner(ctx: Context, var wanted: Set<String>, private val minScore: Float = 0.45f) {
    private var hits = 0
    private val detector: ObjectDetector? = runCatching {
        ObjectDetector.createFromOptions(
            ctx,
            ObjectDetector.ObjectDetectorOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath(MODEL).build())
                .setRunningMode(RunningMode.IMAGE)
                .setScoreThreshold(minScore)
                .setMaxResults(5)
                .build()
        )
    }.getOrNull()

    /** onBox gets a rect normalised to 0..1 (or null). */
    fun analyze(image: ImageProxy, onBox: (RectF?) -> Unit, onHit: () -> Unit) {
        val d = detector
        if (d == null) { image.close(); return }
        try {
            var bmp = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(image.planes[0].buffer)
            val rot = image.imageInfo.rotationDegrees
            if (rot != 0) bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rot.toFloat()) }, true)

            val found = d.detect(BitmapImageBuilder(bmp).build()).detections().firstNotNullOfOrNull { det ->
                val c = det.categories().firstOrNull()
                if (c != null && c.categoryName() in wanted && c.score() >= minScore) det.boundingBox() else null
            }
            if (found != null) {
                hits++
                onBox(RectF(found.left / bmp.width, found.top / bmp.height, found.right / bmp.width, found.bottom / bmp.height))
                if (hits >= 3) { hits = 0; onHit() }
            } else {
                hits = 0
                onBox(null)
            }
        } catch (_: Exception) {
            onBox(null)
        } finally {
            image.close()
        }
    }

    fun close() { runCatching { detector?.close() } }

    companion object {
        const val MODEL = "efficientdet_lite0.tflite"
        fun available(ctx: Context): Boolean = runCatching { ctx.assets.list("")?.contains(MODEL) == true }.getOrDefault(false)
    }
}
```

### app/src/main/java/com/tooearly/alarm/mission/scan/CameraPreview.kt
```kotlin
package com.tooearly.alarm.mission.scan

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

@Composable
fun CameraPreview(modifier: Modifier = Modifier, onFrame: (ImageProxy) -> Unit) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val frame by rememberUpdatedState(onFrame)
    val executor = androidx.compose.runtime.remember { Executors.newSingleThreadExecutor() }
    val view = androidx.compose.runtime.remember { PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }

    DisposableEffect(owner) {
        val future = ProcessCameraProvider.getInstance(ctx)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = view.surfaceProvider }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
                .also { it.setAnalyzer(executor) { img -> frame(img) } }
            runCatching {
                provider.unbindAll()
                provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            }
        }, ContextCompat.getMainExecutor(ctx))
        onDispose {
            runCatching { future.get().unbindAll() }
            executor.shutdown()
        }
    }
    AndroidView({ view }, modifier)
}
```

### app/src/main/java/com/tooearly/alarm/mission/scan/ScanMissionScreen.kt
```kotlin
package com.tooearly.alarm.mission.scan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.mission.ScanTarget
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.ring.EmergencyButton
import kotlinx.coroutines.delay

@Composable
fun ScanMissionScreen(target: ScanTarget, seconds: Int = 30, onSuccess: () -> Unit, onEmergency: () -> Unit) {
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberAskPermissions { granted = it[Manifest.permission.CAMERA] == true }
    LaunchedEffect(Unit) { if (!granted) ask(listOf(Manifest.permission.CAMERA)) }

    var cur by remember { mutableStateOf(target) }
    var left by remember { mutableIntStateOf(seconds) }
    var box by remember { mutableStateOf<RectF?>(null) }
    var done by remember { mutableStateOf(false) }
    val scanner = remember { ObjectScanner(ctx, target.labels) }
    DisposableEffect(Unit) { onDispose { scanner.close() } }
    scanner.wanted = cur.labels
    val success by rememberUpdatedState(onSuccess)

    // after the countdown the target changes (the alarm is never dismissed by timeout)
    LaunchedEffect(cur) {
        left = seconds
        while (left > 0) { delay(1000); left-- }
        cur = ScanTarget.entries.first { it != cur }
    }

    NightBackground {
        if (granted) {
            CameraPreview(Modifier.fillMaxSize()) { img ->
                scanner.analyze(img, { box = it }, {
                    if (!done) { done = true; Handler(Looper.getMainLooper()).post { success() } }
                })
            }
            Canvas(Modifier.fillMaxSize()) {
                box?.let {
                    drawRect(
                        Color(0xFF3DDC84),
                        topLeft = Offset(it.left * size.width, it.top * size.height),
                        size = Size(it.width() * size.width, it.height() * size.height),
                        style = Stroke(8f)
                    )
                }
            }
        }
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Chip("⏱ $left")
                EmergencyButton(onFinished = onEmergency)
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Chip(stringResource(R.string.scan_find))
                Text(stringResource(cur.titleRes), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
                if (!granted) {
                    Text(stringResource(R.string.scan_need_cam), color = Color.White)
                    Button(onClick = { ask(listOf(Manifest.permission.CAMERA)) }) { Text(stringResource(R.string.scan_grant)) }
                }
            }
            Chip(stringResource(cur.hintRes), Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun Chip(text: String, modifier: Modifier = Modifier) {
    Surface(color = Color(0x99000000), shape = RoundedCornerShape(50), modifier = modifier) {
        Text(text, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontSize = 15.sp)
    }
}
```

### app/src/main/java/com/tooearly/alarm/mission/voice/BeatEngine.kt
```kotlin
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
```

### app/src/main/java/com/tooearly/alarm/mission/voice/VoiceMissionScreen.kt
```kotlin
package com.tooearly.alarm.mission.voice

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.ring.EmergencyButton
import com.tooearly.alarm.util.speechMatches
import kotlinx.coroutines.delay

private enum class VStatus { WAIT, LISTEN, AGAIN }

@Composable
fun VoiceMissionScreen(words: List<String>, onSuccess: () -> Unit, onEmergency: () -> Unit) {
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberAskPermissions { granted = it[Manifest.permission.RECORD_AUDIO] == true }
    LaunchedEffect(Unit) { if (!granted) ask(listOf(Manifest.permission.RECORD_AUDIO)) }

    val target = remember { words.random() }
    var beat by remember { mutableIntStateOf(0) }
    var go by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf(VStatus.WAIT) }
    val success by rememberUpdatedState(onSuccess)
    val engine = remember { BeatEngine(90) }

    LaunchedEffect(Unit) { engine.ticks().collect { beat = it } }
    LaunchedEffect(Unit) { delay(1200); go = false }

    DisposableEffect(granted, go) {
        if (!granted || go) return@DisposableEffect onDispose {}
        val sr = SpeechRecognizer.createSpeechRecognizer(ctx)
        val h = Handler(Looper.getMainLooper())
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        var alive = true
        var passed = false

        fun listen() { if (alive) { status = VStatus.LISTEN; sr.startListening(intent) } }
        fun retry() { status = VStatus.AGAIN; h.postDelayed({ listen() }, 700) }
        fun check(b: Bundle?): Boolean =
            b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.any { speechMatches(it, target) } == true
        fun pass() { if (!passed) { passed = true; success() } }

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) { if (check(results)) pass() else retry() }
            override fun onPartialResults(partialResults: Bundle?) { if (check(partialResults)) pass() }
            override fun onError(error: Int) { retry() }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        listen()
        onDispose { alive = false; h.removeCallbacksAndMessages(null); sr.destroy() }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF1B3BD6))) {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { EmergencyButton(onFinished = onEmergency) }
            Text(stringResource(R.string.voice_title), color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(
                stringResource(when (status) {
                    VStatus.WAIT -> R.string.voice_wait
                    VStatus.LISTEN -> R.string.voice_listen
                    VStatus.AGAIN -> R.string.voice_again
                }),
                color = Color(0xFFCFD8FF), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            words.chunked(4).forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEachIndexed { c, w ->
                        val idx = r * 4 + c
                        val isTarget = w == target
                        val onBeat = beat % words.size == idx
                        Surface(
                            color = when {
                                isTarget && beat % 2 == 0 -> Color(0xFFFFC857)
                                onBeat -> Color(0x55FFFFFF)
                                else -> Color(0x2EFFFFFF)
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(w, color = if (isTarget && beat % 2 == 0) Color(0xFF0B1330) else Color.White,
                                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        if (go) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.voice_go), color = Color(0xFFFFC857), fontSize = 96.sp, fontWeight = FontWeight.Black)
        }
    }
}
```

### app/src/main/java/com/tooearly/alarm/mission/MissionPicker.kt
```kotlin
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
```

### README.md (changed)
- §13: P5, P6 টিক (PATCH6); §19 যোগ
