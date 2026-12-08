# PATCH4 — P0 Scaffold (Kotlin / Compose, Android)

## বানাও ও চালাও
1. Android Studio (সর্বশেষ) দিয়ে `too_early_kotlin` ফোল্ডার খোলো → Gradle Sync (wrapper/JDK 17 অটো)।
2. ফোন/এমুলেটরে Run ▶ → নীল স্ক্রিনে "✅ P0 প্রস্তুত" দেখা গেলে ঠিক আছে।
3. APK: `Build > Build APK(s)`।

## DECISIONS
- `gradle-wrapper.jar` অন্তর্ভুক্ত নয়; Android Studio নিজে wrapper তৈরি করে (বা `gradle wrapper`).
- ভার্সন: AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compileSdk/targetSdk 35 — পরে নতুন stable-এ আপগ্রেড করা যাবে।
- Manifest-এ শুধু permission + MainActivity। Service/Receiver/RingActivity সংশ্লিষ্ট ধাপে যোগ হবে (ক্লাস নেই বলে)।
- Camera/MediaPipe ডিপেন্ডেন্সি P6-এ।
- থিম: framework `android:Theme.Material.NoActionBar` (বাড়তি লাইব্রেরি লাগে না)।
- `README.md` §13-এ P0 টিক দেওয়া হয়েছে।

## BREAKING
- নেই।

## পরিবর্তিত/নতুন ফাইল ও কোড

### settings.gradle.kts
```
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "TooEarlyAlarm"
include(":app")
```

### build.gradle.kts
```
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
```

### gradle.properties
```
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
```

### gradle/wrapper/gradle-wrapper.properties
```
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.9-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

### gradle/libs.versions.toml
```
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

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

### app/build.gradle.kts
```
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
    // P6 will add: androidx.camera:* and com.google.mediapipe:tasks-vision
}
```

### app/proguard-rules.pro
```
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.tooearly.alarm.**$$serializer { *; }
-keepclassmembers class com.tooearly.alarm.** { *** Companion; }
-keepclasseswithmembers class com.tooearly.alarm.** { kotlinx.serialization.KSerializer serializer(...); }
```

### app/src/main/AndroidManifest.xml
```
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

        <!-- P2/P4 add: AlarmService, AlarmReceiver, BootReceiver, RingActivity (see README §8) -->
    </application>
</manifest>
```

### app/src/main/res/values/strings.xml
```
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
</resources>
```

### app/src/main/res/values-en/strings.xml
```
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
</resources>
```

### app/src/main/res/values/colors.xml
```
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="night_top">#FF0B1330</color>
    <color name="night_bottom">#FF1B2A5C</color>
    <color name="accent">#FFFFC857</color>
    <color name="danger">#FFE5383B</color>
    <color name="ic_bg">#FF0B1330</color>
</resources>
```

### app/src/main/res/values/themes.xml
```
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.TooEarly" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">@color/night_top</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowLightStatusBar">false</item>
    </style>
</resources>
```

### app/src/main/res/xml/backup_rules.xml
```
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <include domain="sharedpref" path="." />
</full-backup-content>
```

### app/src/main/res/xml/data_extraction_rules.xml
```
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <include domain="sharedpref" path="." />
    </cloud-backup>
</data-extraction-rules>
```

### app/src/main/res/drawable/ic_launcher_foreground.xml
```
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <!-- clock face -->
    <path android:fillColor="#FFFFC857"
        android:pathData="M54,30 a24,24 0 1,0 0.01,0 z" />
    <path android:fillColor="#FF0B1330"
        android:pathData="M54,38 a16,16 0 1,0 0.01,0 z" />
    <!-- hands -->
    <path android:fillColor="#FFFFC857"
        android:pathData="M52.5,44 h3 v10 h8 v3 h-11 z" />
    <!-- bells -->
    <path android:fillColor="#FFFFC857"
        android:pathData="M30,34 a8,8 0 0,1 12,-8 l-8,10 z" />
    <path android:fillColor="#FFFFC857"
        android:pathData="M78,34 a8,8 0 0,0 -12,-8 l8,10 z" />
</vector>
```

### app/src/main/res/drawable/ic_alarm.xml
```
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M12,4a8,8 0 1,0 0.01,0zM12.75,8.5v4l3,1.8 -0.75,1.2 -3.75,-2.2V8.5z" />
</vector>
```

### app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
```
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_bg" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

### app/src/main/java/com/tooearly/alarm/TooEarlyApp.kt
```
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

### app/src/main/java/com/tooearly/alarm/MainActivity.kt
```
package com.tooearly.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFFC857))) {
                P0Screen()
            }
        }
    }
}

// Temporary P0 screen; replaced by NavGraph in P5.
@Composable
private fun P0Screen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1330), Color(0xFF1B2A5C))))
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("😴", fontSize = 72.sp)
        Text(
            stringResource(R.string.app_name),
            fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFC857)
        )
        Text(
            stringResource(R.string.tagline),
            color = Color(0xFFF2F4FF), textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            stringResource(R.string.p0_ok),
            color = Color(0xB3F2F4FF), modifier = Modifier.padding(top = 32.dp)
        )
    }
}
```

### README.md (changed)
- §13: P0 টিক `[x]` + PATCH4
- "Existing patches" লাইন আপডেট; পরের নম্বর PATCH5
