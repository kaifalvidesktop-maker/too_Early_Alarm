# PATCH7 — P7 Polish (গান বাছাই, সেটিংস, ব্যাটারি, ইউনিট টেস্ট)

## DECISIONS
- গান: SAF দিয়ে প্রতি-অ্যালার্ম; স্থায়ী রিড-পারমিশন নেওয়া হয়; ফাইল না চললে নরম ঘণ্টায় ফলব্যাক (SoundPlayer আগেই করে)।
- ব্যাটারি অপটিমাইজেশন শুধু Settings থেকে ইউজার চাপলে খোলে।
- JVM টেস্ট: `./gradlew testDebugUnitTest`

## BREAKING
- `HomeScreen` এখন তৃতীয় প্যারামিটার `onOpenSettings` নেয়।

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
junit = "4.13.2"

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
junit = { module = "junit:junit", version.ref = "junit" }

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
    testOptions { unitTests.isReturnDefaultValues = true }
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
    testImplementation(libs.junit)
}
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
    <uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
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

    <string name="pick_sound">🎵 গান বেছে নাও</string>
    <string name="sound_default">ডিফল্ট গান</string>
    <string name="settings_title">সেটিংস</string>
    <string name="battery_ok">✅ ব্যাটারি অপটিমাইজেশন বন্ধ — অ্যালার্ম নির্ভরযোগ্য</string>
    <string name="battery_bad">⚠️ ব্যাটারি অপটিমাইজেশন চালু — অ্যালার্ম দেরিতে বাজতে পারে</string>
    <string name="battery_btn">ঠিক করো</string>
    <string name="perm_notif">নোটিফিকেশন</string>
    <string name="perm_cam">ক্যামেরা (স্ক্যান মিশন)</string>
    <string name="perm_mic">মাইক (ভয়েস মিশন)</string>
    <string name="perm_fs">ফুল-স্ক্রিন অ্যালার্ম</string>
    <string name="model_scan">স্ক্যান মডেল ফাইল</string>
    <string name="open_app_settings">অ্যাপ সেটিংস খোলো</string>
    <string name="back">← ফিরে যাও</string>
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

    <string name="pick_sound">🎵 Pick a song</string>
    <string name="sound_default">Default tune</string>
    <string name="settings_title">Settings</string>
    <string name="battery_ok">✅ Battery optimisation off — alarm is reliable</string>
    <string name="battery_bad">⚠️ Battery optimisation on — alarm may be late</string>
    <string name="battery_btn">Fix</string>
    <string name="perm_notif">Notifications</string>
    <string name="perm_cam">Camera (scan mission)</string>
    <string name="perm_mic">Microphone (voice mission)</string>
    <string name="perm_fs">Full-screen alarm</string>
    <string name="model_scan">Scan model file</string>
    <string name="open_app_settings">Open app settings</string>
    <string name="back">← Back</string>
</resources>
```

### app/src/main/java/com/tooearly/alarm/util/Battery.kt
```kotlin
package com.tooearly.alarm.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings

object Battery {
    fun isIgnoring(ctx: Context): Boolean =
        ctx.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName)

    fun requestIntent(ctx: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}"))

    fun appSettingsIntent(ctx: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
}
```

### app/src/main/java/com/tooearly/alarm/ui/common/OnResume.kt
```kotlin
package com.tooearly.alarm.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun OnResume(block: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val cb by rememberUpdatedState(block)
    DisposableEffect(owner) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) cb() }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/settings/SettingsScreen.kt
```kotlin
package com.tooearly.alarm.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.mission.scan.ObjectScanner
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.OnResume
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.util.Battery
import com.tooearly.alarm.util.Permissions

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    OnResume { tick++ }
    @Suppress("UNUSED_EXPRESSION") tick   // re-read statuses after returning from system settings

    fun has(p: String) = ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED
    val battery = Battery.isIgnoring(ctx)

    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text("⚙️ " + stringResource(R.string.settings_title), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Accent)

            Card {
                Text(stringResource(if (battery) R.string.battery_ok else R.string.battery_bad))
                if (!battery) Button(onClick = { ctx.startActivity(Battery.requestIntent(ctx)) }) {
                    Text(stringResource(R.string.battery_btn))
                }
            }

            Card {
                if (Build.VERSION.SDK_INT >= 33) Status(R.string.perm_notif, has(Manifest.permission.POST_NOTIFICATIONS))
                Status(R.string.perm_fs, Permissions.canFullScreen(ctx))
                Status(R.string.perm_cam, has(Manifest.permission.CAMERA))
                Status(R.string.perm_mic, has(Manifest.permission.RECORD_AUDIO))
                Status(R.string.model_scan, ObjectScanner.available(ctx))
                Button(onClick = { ctx.startActivity(Battery.appSettingsIntent(ctx)) }) {
                    Text(stringResource(R.string.open_app_settings))
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(color = CardColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    }
}

@Composable
private fun Status(label: Int, ok: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Text(if (ok) "✅" else "❌")
    }
}
```

### app/src/main/java/com/tooearly/alarm/ui/home/AlarmEditSheet.kt
```kotlin
package com.tooearly.alarm.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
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
    var sound by remember { mutableStateOf(initial.soundUri) }
    val ctx = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            sound = u.toString()
        }
    }
    val dayNames = stringArrayResource(R.array.day_short)

    fun build() = initial.copy(
        hour = tp.hour, minute = tp.minute, enabled = true, days = days, mode = mode,
        missions = missions, boyName = boy.trim(), girlName = girl.trim(),
        maxVolumePercent = cap.toInt(), escalate = esc, soundUri = sound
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

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }) { Text(stringResource(R.string.pick_sound)) }
                Text(
                    sound?.let { Uri.parse(it).lastPathSegment?.substringAfterLast('/') } ?: stringResource(R.string.sound_default),
                    Modifier.weight(1f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                if (sound != null) TextButton(onClick = { sound = null }) { Text("✕") }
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
fun HomeScreen(vm: HomeViewModel, onOpenStory: () -> Unit, onOpenSettings: () -> Unit) {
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
                        Row {
                            TextButton(onClick = onOpenStory) { Text(stringResource(R.string.story_btn)) }
                            TextButton(onClick = onOpenSettings) { Text("⚙️ " + stringResource(R.string.settings_title)) }
                        }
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
import com.tooearly.alarm.ui.settings.SettingsScreen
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
        composable("home") { HomeScreen(vm, { nav.navigate("story") }, { nav.navigate("settings") }) }
        composable("settings") { SettingsScreen { nav.popBackStack() } }
        composable("story") {
            StoryScreen(boy, girl) { vm.markStorySeen(); nav.popBackStack() }
        }
    }
    LaunchedEffect(ui.loaded, ui.storySeen) {
        if (ui.loaded && !ui.storySeen) nav.navigate("story")
    }
}
```

### app/src/main/assets/ASSETS.txt
```
Put your own files here (not bundled for copyright/licence reasons):
  assets/cat.gif                     - dancing cat meme (optional, falls back to a bouncing cat emoji)
  assets/efficientdet_lite0.tflite   - MediaPipe EfficientDet-Lite0 (COCO) model, needed for the scan mission
  res/raw/alarm_music.mp3            - alarm tune (optional, falls back to a soft synthesized bell)
```

### app/src/test/java/com/tooearly/alarm/alarm/AlarmSchedulerTest.kt
```kotlin
package com.tooearly.alarm.alarm

import com.tooearly.alarm.data.AlarmModel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmSchedulerTest {
    private val zone = ZoneId.systemDefault()
    private fun ms(y: Int, mo: Int, d: Int, h: Int, mi: Int) =
        LocalDateTime.of(y, mo, d, h, mi).atZone(zone).toInstant().toEpochMilli()
    private val a = AlarmModel(1, 5, 0)

    @Test fun laterToday() =
        assertEquals(ms(2026, 12, 9, 5, 0), AlarmScheduler.nextTriggerMillis(a, ms(2026, 12, 9, 4, 0)))

    @Test fun tomorrowWhenPassed() =
        assertEquals(ms(2026, 12, 10, 5, 0), AlarmScheduler.nextTriggerMillis(a, ms(2026, 12, 9, 6, 0)))

    @Test fun exactlyNowGoesTomorrow() =
        assertEquals(ms(2026, 12, 10, 5, 0), AlarmScheduler.nextTriggerMillis(a, ms(2026, 12, 9, 5, 0)))

    @Test fun mondayOnlyFromWednesday() =
        assertEquals(
            ms(2026, 12, 14, 5, 0),
            AlarmScheduler.nextTriggerMillis(a.copy(days = setOf(1)), ms(2026, 12, 9, 6, 0))
        )
}
```

### app/src/test/java/com/tooearly/alarm/util/FuzzyTest.kt
```kotlin
package com.tooearly.alarm.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FuzzyTest {
    @Test fun distance() = assertEquals(3, levenshtein("kitten", "sitting"))
    @Test fun containsMatch() = assertTrue(speechMatches("hey there", "Hey"))
    @Test fun spacingAndCase() = assertTrue(speechMatches("Good Morning", "goodmorning"))
    @Test fun oneTypo() = assertTrue(speechMatches("redy", "Ready"))
    @Test fun mismatch() = assertFalse(speechMatches("rise", "Shine"))
}
```

### app/src/test/java/com/tooearly/alarm/data/AlarmModelTest.kt
```kotlin
package com.tooearly.alarm.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AlarmModelTest {
    @Test fun jsonRoundTrip() {
        val a = AlarmModel(
            id = 3, hour = 5, minute = 0, days = setOf(1, 3), mode = WakeMode.SILENT_WAVE,
            missions = setOf(MissionType.SCAN, MissionType.VOICE), boyName = "A", girlName = "B",
            soundUri = "content://x/y", maxVolumePercent = 12, escalate = true
        )
        val s = AlarmJson.encodeToString(AlarmModel.serializer(), a)
        assertEquals(a, AlarmJson.decodeFromString(AlarmModel.serializer(), s))
    }

    @Test fun unknownKeysIgnored() {
        val s = """{"id":1,"hour":6,"minute":30,"future":true}"""
        assertEquals(6, AlarmJson.decodeFromString(AlarmModel.serializer(), s).hour)
    }
}
```

### README.md (changed)
- §13: P7 টিক; §20 যোগ
