# Too Early Alarm — Android (Kotlin) — AGENT README

> Audience: AI coding agents (and humans) adding code to this repo.
> Read this whole file BEFORE writing code. Follow the protocol in §3 and §14.

---

## 1. Product in one paragraph

**Too Early Alarm** is a funny, cozy, dark-blue "couple alarm" for **Android only**.
A boy must wake at 5:00 AM; his girlfriend sleeps until 9:00 AM beside him. The normal alarm wakes her
and causes a daily fight. This app wakes **only the boy**: phone-on-his-side vibration, a *whisper* alarm
(very low, slowly rising volume), or a silent wave — then he must finish a **mission** (scan an object,
type a phrase, say a word on beat) to dismiss it. Happy ending: she keeps sleeping.
Tagline: **"Wake up one person, without disturbing the other."**

Inspiration (screens seen in a reel, "WHAT is my boyfriend's alarm 💀"):
1. Object-scan mission: title "Cutlery", "Find this", green bounding box, camera, 30s countdown, top-right "Emergency >".
2. Ring screen: big time (e.g. 6:26), small label chip, **dancing cat meme**, music title chip, big red **Start Mission** button.
3. Typing mission: phrase **"You got this"** with counter `0 / 12`, "Done" button, keyboard.
4. Voice mission: blue screen, "Say the word on beat to turn off the alarm", grid of words, "Waiting..", big yellow **Go!**.

Our twist: missions are **glass 🥛 / toothbrush 🪥** scan (random), typing, voice-on-beat. Boy must leave the bed.

---

## 2. Hard constraints (do not violate)

| # | Rule |
|---|------|
| C1 | **Kotlin only**, Jetpack Compose UI, single `app` module. No Java files. |
| C2 | **Android only.** minSdk 26, compileSdk/targetSdk = latest stable (≥ 35). No Windows/iOS code. |
| C3 | Alarm MUST ring with app closed, screen locked, device in Doze, after reboot. |
| C4 | **No copyrighted media bundled.** No Apple "Radar", no real meme files. User drops own files (see §9). Code must degrade gracefully if files are missing. |
| C5 | UI text default language = **Bangla** (`values/`), English in `values-en/`. Never hard-code UI strings in Kotlin. |
| C6 | Visual theme: early-morning, **dark blue**, sleepy, cozy, cute. Accent warm yellow `#FFC857`. |
| C7 | Offline-first. No network permission. No analytics, no ads. |
| C8 | Keep dependencies minimal (§5). Ask before adding a library. |
| C9 | Whisper/vibration modes must never exceed the user's `maxVolumePercent` unless "escalation" is explicitly enabled. |
| C10 | Every dismiss path (mission success, emergency wait, test mode) must call `AlarmController.dismiss()` exactly once. |

---

## 3. Agent working protocol (READ)

1. Open `STATUS` table in §13. Pick the **first unchecked** item whose dependencies are checked.
2. Create only the files listed for that item. Do not touch unrelated files.
3. Match the **contracts** in §7 exactly (names, signatures, packages). Other agents depend on them.
4. After coding, produce a numbered patch note: `PATCH<N>.md` (N = last number + 1, e.g. `PATCH4.md`).
   It must list **every file created/changed and the full code of each change**.
5. Tick the item in §13 (edit only that checkbox line + add your PATCH number).
6. Never "refactor while passing". Never rename public APIs without a PATCH note section `BREAKING`.
7. If a spec is ambiguous, choose the simplest option, write the choice under `DECISIONS` in your patch note.
8. Keep code compact; comments only for non-obvious logic (Android quirks). No dead code.

---

## 4. Architecture

```
UI (Compose)  ──►  ViewModel (StateFlow)  ──►  Repository (DataStore)
                                   │
                                   └──►  AlarmScheduler (AlarmManager.setAlarmClock)
                                                │  fires
                                                ▼
                                       AlarmReceiver ──► AlarmService (foreground, mediaPlayback)
                                                            ├─ SoundPlayer  (MediaPlayer / ramp)
                                                            ├─ Vibrator     (pattern per mode)
                                                            └─ notification w/ fullScreenIntent
                                                                      │
                                                                      ▼
                                                              RingActivity (showWhenLocked)
                                                                      │ Start Mission
                                                                      ▼
                                              MissionHost ─► Scan | Type | Voice  ─► success
                                                                      │
                                                                      ▼
                                              AlarmController.dismiss() ─► HappyEnding
```

- **Single source of truth for ringing state:** `AlarmController` (object) exposes `StateFlow<RingState>`.
- No DI framework. Manual singletons via `TooEarlyApp.instance` (Application class).
- Navigation: `navigation-compose` inside `MainActivity`. `RingActivity` is separate (lock-screen).

---

## 5. Dependencies (allowed list)

```toml
# gradle/libs.versions.toml (use latest stable at build time)
[versions]  agp, kotlin, composeBom, activityCompose, navCompose, lifecycle,
            datastore, serialization, coil, camerax, mediapipe, coroutines
[libraries]
androidx.core:core-ktx
androidx.activity:activity-compose
androidx.compose:compose-bom  (+ ui, material3, ui-tooling-preview)
androidx.navigation:navigation-compose
androidx.lifecycle:lifecycle-viewmodel-compose, lifecycle-runtime-compose
androidx.datastore:datastore-preferences
org.jetbrains.kotlinx:kotlinx-serialization-json
org.jetbrains.kotlinx:kotlinx-coroutines-android
io.coil-kt:coil-compose, io.coil-kt:coil-gif          # cat meme gif
androidx.camera:camera-core, camera-camera2, camera-lifecycle, camera-view
com.google.mediapipe:tasks-vision                       # object detection (COCO)
```
Plugins: `com.android.application`, `org.jetbrains.kotlin.android`, `org.jetbrains.kotlin.plugin.compose`,
`org.jetbrains.kotlin.plugin.serialization`.

Object detection choice: **MediaPipe ObjectDetector + EfficientDet-Lite0** (COCO labels include
`cup`, `wine glass`, `bottle`, `bowl`, `toothbrush`, `fork`, `knife`, `spoon`).
Alternative (if MediaPipe is a problem): ML Kit Image Labeling — label names differ ("Drinkware", "Cup");
keep label sets in one map in `MissionTargets.kt` and log detected labels in debug builds.

---

## 6. Repository layout (target ≈ 44 files)

```
too_early_kotlin/
├─ README.md                      ← this file
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle/libs.versions.toml
└─ app/
   ├─ build.gradle.kts
   ├─ proguard-rules.pro
   └─ src/main/
      ├─ AndroidManifest.xml
      ├─ assets/
      │   ├─ cat.gif                      (USER supplies)
      │   └─ efficientdet_lite0.tflite    (download from Google official model zoo)
      ├─ res/
      │   ├─ raw/alarm_music.mp3          (USER supplies)
      │   ├─ values/strings.xml           (Bangla default)
      │   ├─ values-en/strings.xml
      │   ├─ values/themes.xml
      │   ├─ xml/backup_rules.xml, data_extraction_rules.xml
      │   └─ drawable/ic_alarm.xml, ic_launcher_foreground.xml (vector), mipmap-anydpi-v26/ic_launcher.xml
      └─ java/com/tooearly/alarm/
         ├─ TooEarlyApp.kt
         ├─ MainActivity.kt
         ├─ data/
         │   ├─ AlarmModel.kt
         │   ├─ AlarmRepository.kt
         │   └─ SettingsStore.kt
         ├─ alarm/
         │   ├─ AlarmScheduler.kt
         │   ├─ AlarmReceiver.kt
         │   ├─ BootReceiver.kt
         │   ├─ AlarmService.kt
         │   ├─ AlarmController.kt
         │   ├─ SoundPlayer.kt
         │   ├─ VibrationEngine.kt
         │   └─ NotificationFactory.kt
         ├─ mission/
         │   ├─ Mission.kt
         │   ├─ MissionTargets.kt
         │   ├─ MissionPicker.kt
         │   ├─ MissionHost.kt
         │   ├─ scan/ ScanMissionScreen.kt, ObjectScanner.kt, CameraPreview.kt
         │   ├─ typing/ TypeMissionScreen.kt
         │   └─ voice/ VoiceMissionScreen.kt, BeatEngine.kt
         ├─ ui/
         │   ├─ theme/ Color.kt, Theme.kt, Type.kt
         │   ├─ nav/ NavGraph.kt
         │   ├─ home/ HomeScreen.kt, HomeViewModel.kt, AlarmEditSheet.kt, ModePicker.kt
         │   ├─ story/ StoryScreen.kt
         │   ├─ ring/ RingActivity.kt, RingScreen.kt, EmergencyButton.kt
         │   ├─ happy/ HappyEndingScreen.kt
         │   └─ common/ NightBackground.kt, CatGif.kt, PermissionGate.kt
         └─ util/ Permissions.kt, TimeFormat.kt
```
Package root: `com.tooearly.alarm`. Application id: `com.tooearly.alarm`.

---

## 7. Contracts (exact signatures — do not change)

### 7.1 data/AlarmModel.kt
```kotlin
@Serializable enum class WakeMode { VIBRATION_ONLY, WHISPER, SILENT_WAVE, EARPHONE_ONLY }
@Serializable enum class MissionType { SCAN, TYPE, VOICE }

@Serializable
data class AlarmModel(
    val id: Int,
    val hour: Int,                       // 0..23
    val minute: Int,                     // 0..59
    val enabled: Boolean = true,
    val days: Set<Int> = emptySet(),     // java.time.DayOfWeek.value 1..7 ; empty = one-shot
    val mode: WakeMode = WakeMode.WHISPER,
    val missions: Set<MissionType> = setOf(MissionType.SCAN),
    val boyName: String = "",
    val girlName: String = "",
    val soundUri: String? = null,        // null → res/raw/alarm_music
    val maxVolumePercent: Int = 25,      // whisper cap, 1..100
    val escalate: Boolean = false        // C9
)
```

### 7.2 data/AlarmRepository.kt
```kotlin
class AlarmRepository(context: Context) {
    val alarms: Flow<List<AlarmModel>>
    suspend fun get(id: Int): AlarmModel?
    suspend fun upsert(alarm: AlarmModel)
    suspend fun delete(id: Int)
    suspend fun nextId(): Int
}
```
Storage: DataStore Preferences, one key `alarms_json` (kotlinx.serialization list).

### 7.3 alarm/AlarmScheduler.kt
```kotlin
object AlarmScheduler {
    fun schedule(ctx: Context, a: AlarmModel)      // setAlarmClock → PendingIntent(AlarmReceiver, extra id)
    fun cancel(ctx: Context, id: Int)
    fun rescheduleAll(ctx: Context, list: List<AlarmModel>)   // used by BootReceiver
    fun nextTriggerMillis(a: AlarmModel, now: Long = System.currentTimeMillis()): Long
}
```
Use `AlarmManager.setAlarmClock` (Doze-exempt, no exact-alarm permission needed). After a repeating alarm fires,
the receiver re-schedules the next occurrence.

### 7.4 alarm/AlarmController.kt
```kotlin
sealed interface RingState {
    data object Idle : RingState
    data class Ringing(val alarm: AlarmModel, val startedAt: Long) : RingState
    data class Mission(val alarm: AlarmModel, val queue: List<MissionType>, val index: Int) : RingState
    data class Done(val alarm: AlarmModel) : RingState
}
object AlarmController {
    val state: StateFlow<RingState>
    fun onFired(ctx: Context, alarm: AlarmModel)   // from AlarmReceiver → starts AlarmService
    fun startMissions(ctx: Context)                // Ringing → Mission(queue from MissionPicker)
    fun missionPassed()                            // advance; last → dismiss()
    fun dismiss(ctx: Context)                      // stop service, Done state, reschedule repeats
    fun emergencyDismiss(ctx: Context)             // only called after EmergencyButton wait finished
}
```

### 7.5 alarm/SoundPlayer.kt & VibrationEngine.kt
```kotlin
class SoundPlayer(ctx: Context) {
    fun start(alarm: AlarmModel)     // honours mode: VIBRATION_ONLY/SILENT_WAVE → no sound
    fun stop()
    fun setVolumeScalar(v: Float)    // 0f..1f of STREAM_ALARM
}
// Whisper ramp: start 3% → +3% every 8 s → clamp maxVolumePercent (unless escalate=true → +5%/15 s to 100%).
// EARPHONE_ONLY: route to wired/BT headset via MediaPlayer.setPreferredDevice(); if none → fallback to VIBRATION_ONLY.
class VibrationEngine(ctx: Context) {
    fun start(mode: WakeMode)       // VIBRATION_ONLY: strong 800/600 ms; WHISPER: soft 150/1850; SILENT_WAVE: ramp amplitude 20→120
    fun stop()
}
```
Use `VibrationEffect.createWaveform` with amplitudes; USAGE_ALARM attributes.

### 7.6 mission/
```kotlin
// MissionPicker.kt
object MissionPicker { fun buildQueue(a: AlarmModel): List<MissionType> }   // shuffled, ≥1 item
// MissionTargets.kt
enum class ScanTarget(val titleRes: Int, val hintRes: Int, val labels: Set<String>) {
    GLASS(R.string.t_glass, R.string.h_glass, setOf("cup","wine glass","bottle")),
    BRUSH(R.string.t_brush, R.string.h_brush, setOf("toothbrush"))
}
// MissionHost.kt
@Composable fun MissionHost(state: RingState.Mission, onPassed: () -> Unit, onEmergency: () -> Unit)
// Each mission screen:
@Composable fun ScanMissionScreen(target: ScanTarget, seconds: Int = 30, onSuccess: () -> Unit, onEmergency: () -> Unit)
@Composable fun TypeMissionScreen(phrase: String, onSuccess: () -> Unit, onEmergency: () -> Unit)
@Composable fun VoiceMissionScreen(words: List<String>, onSuccess: () -> Unit, onEmergency: () -> Unit)
// ObjectScanner.kt
class ObjectScanner(ctx: Context, private val wanted: Set<String>, private val minScore: Float = 0.45f) {
    fun analyze(image: ImageProxy, onBox: (RectF?) -> Unit, onHit: () -> Unit)   // needs 3 consecutive hits
    fun close()
}
```
- Scan: CameraX preview, green box overlay on detection, success after **3 consecutive frames** ≥ `minScore`.
- Type: default phrase `"You got this"` (12 chars), live counter `n / 12`, Done enabled only on exact match (case-insensitive, trimmed). Phrases list in strings (`phrases` string-array), picked randomly.
- Voice: `SpeechRecognizer` (RECORD_AUDIO). Grid of 8 words, one highlighted on a beat (`BeatEngine`, 90 BPM),
  user must say the highlighted word; fuzzy match (case-insensitive, Levenshtein ≤1). "Go!" overlay animation. If
  `SpeechRecognizer.isRecognitionAvailable()` is false → skip to next mission.
- **Emergency**: `EmergencyButton` top-right "Emergency >" → starts a 30 s countdown with progress; cancel allowed;
  on finish → `onEmergency()`. (So he cannot instantly cheat.)
- Mission timeout: scan 30 s then new target (not dismiss). No mission may dismiss the alarm except success/emergency.

### 7.7 ui/
```kotlin
@Composable fun NightBackground(content: @Composable BoxScope.() -> Unit)     // vertical gradient #0B1330 → #1B2A5C + twinkling stars
@Composable fun CatGif(modifier: Modifier)                                    // Coil ImageLoader+GifDecoder; assets/cat.gif; fallback = 🐱 emoji Text
@Composable fun RingScreen(state: RingState.Ringing, onStart: () -> Unit)     // big time, cat, music chip, red "Start Mission"
@Composable fun HappyEndingScreen(boy: String, girl: String, onClose: () -> Unit)
@Composable fun StoryScreen(boy: String, girl: String, onFinish: () -> Unit)  // 6 scenes, §10
@Composable fun HomeScreen(vm: HomeViewModel, onOpenStory: () -> Unit)
```

### 7.8 util/
```kotlin
object Permissions {
    fun needed(ctx: Context): List<String>     // POST_NOTIFICATIONS(33+), CAMERA, RECORD_AUDIO
    fun canFullScreen(ctx: Context): Boolean
}
```

---

## 8. Manifest requirements

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
<uses-permission android:name="android.permission.VIBRATE"/>
<uses-permission android:name="android.permission.WAKE_LOCK"/>
<uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE"/>
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"/>
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED"/>
<uses-permission android:name="android.permission.CAMERA"/>
<uses-permission android:name="android.permission.RECORD_AUDIO"/>
<uses-feature android:name="android.hardware.camera" android:required="false"/>

<activity .../MainActivity exported=true (LAUNCHER)/>
<activity .../ui.ring.RingActivity exported=false
          android:showWhenLocked="true" android:turnScreenOn="true"
          android:launchMode="singleTask" android:excludeFromRecents="true"/>
<service .../alarm.AlarmService android:foregroundServiceType="mediaPlayback" exported=false/>
<receiver .../alarm.AlarmReceiver exported=false/>
<receiver .../alarm.BootReceiver exported=true>  BOOT_COMPLETED, LOCKED_BOOT_COMPLETED, MY_PACKAGE_REPLACED </receiver>
```

---

## 9. Assets (user-supplied — never fabricate or download copyrighted items)

| File | Purpose | If missing |
|------|---------|-----------|
| `res/raw/alarm_music.mp3` | alarm tune (user may pick own via SAF in settings; persist URI permission) | generate soft sine bell via `AudioTrack` fallback |
| `assets/cat.gif` | dancing cat meme | show 🐱 emoji, big, bouncing animation |
| `assets/efficientdet_lite0.tflite` | COCO detector | scan mission disabled; `MissionPicker` excludes SCAN |

Note for humans: the iPhone "Radar" tone is Apple property; use it only as a private file you export yourself.

---

## 10. Story mode (6 scenes, Bangla default)

Names come from `boyName`/`girlName` (defaults "ছেলে"/"মেয়ে"). Scenes (emoji art, `Crossfade`, tap "পরের দৃশ্য →"):
1. 🌙🛏️😴 রাত — দুজন একই বিছানায় ঘুমাচ্ছে।
2. ⏰ সকাল ৫:০০ — অ্যালার্ম ভয়ংকর জোরে বাজছে (icon shakes).
3. 😡🫣 মেয়ে জেগে গেছে — "এত সকালে!! এত Too Early কেন?!" (blanket pull animation)
4. 🥷🚶 প্রতিদিন একই কাণ্ড — চুপিচুপি বেরোয় কিন্তু ঘুম আর আসে না।
5. 💡📱 সমাধান — Too Early Alarm: শুধু একজন জাগবে।
6. 😊🛏️💤 সুখের সমাপ্তি — সে নিঃশব্দে উঠল, মেয়ে ঘুমাচ্ছে।
Shown on first launch (flag in `SettingsStore.storySeen`) and from Home "📖 গল্প দেখো".

---

## 11. UI/Design spec

- Colors: `NightTop #0B1330`, `NightBottom #1B2A5C`, `Accent #FFC857`, `Danger #E5383B` (Start Mission), `Card #FFFFFF14`, text `#F2F4FF`.
- Shapes: 24 dp rounded cards, pill buttons; big time font 72 sp light.
- Home: header "😴 Too Early Alarm", list of alarm cards (time, who wakes, mode emoji, switch), FAB "+".
- `AlarmEditSheet` (ModalBottomSheet): time picker, boy/girl names, `ModePicker` (4 cards with emoji + one-line Bangla description),
  mission chips (SCAN / TYPE / VOICE), whisper cap slider, "টেস্ট করো" button (fires a 5-second-later test alarm).
- Ring screen (reel-like): big time, chip "জাগবে: <boy>", `CatGif`, music chip, red full-width **Start Mission**; EmergencyButton top-right on mission screens.
- Haptics + subtle animations (twinkling stars, bouncing cat). No heavy shaders.

---

## 12. Android quirks checklist (agents: verify each)

- [ ] Use `setAlarmClock`, not `setExact*` (permission + Doze).
- [ ] Notification channel `alarm_ring` importance HIGH, category ALARM, `fullScreenIntent` → `RingActivity`.
- [ ] Start `AlarmService` with `startForegroundService` from `AlarmReceiver` and call `startForeground` within 5 s with `FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK`.
- [ ] Android 13+: request `POST_NOTIFICATIONS` at first alarm save; Android 14: check `NotificationManager.canUseFullScreenIntent()`; if false, open `ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT`.
- [ ] Ask user once to disable battery optimisation (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` via settings screen only; do not auto-open).
- [ ] `RingActivity`: `setShowWhenLocked(true)`, `setTurnScreenOn(true)`, `KeyguardManager.requestDismissKeyguard`, keep screen on; handle back press = ignore.
- [ ] Use `AudioAttributes.USAGE_ALARM`; set `STREAM_ALARM` volume via `AudioManager`, restore previous volume on dismiss.
- [ ] `BootReceiver` re-schedules all enabled alarms (use `goAsync()` + coroutine).
- [ ] Camera/Mic permission denied → skip that mission type (never block dismissal forever).
- [ ] Process death: `AlarmController` state must be rebuildable from `AlarmService` (persist ringing alarm id in `SettingsStore.activeAlarmId`).
- [ ] Do not leak MediaPlayer/Vibrator/Camera; release in `onDestroy`/`DisposableEffect`.

---

## 13. STATUS (agents tick when done: `[x]` + PATCH number)

| ✓ | Phase | Items | Files |
|---|-------|-------|-------|
| [x] | P0 Scaffold (PATCH4) | Gradle (root, app, version catalog), manifest, themes, strings (bn+en), icons, `TooEarlyApp`, `MainActivity` stub | ~12 |
| [x] | P1 Data (PATCH5) | `AlarmModel`, `AlarmRepository`, `SettingsStore`, `TimeFormat` | 4 |
| [x] | P2 Alarm core (PATCH5) | `AlarmScheduler`, `AlarmReceiver`, `BootReceiver`, `AlarmService`, `AlarmController`, `SoundPlayer`, `VibrationEngine`, `NotificationFactory` | 8 |
| [x] | P3 Theme & common UI (PATCH5) | `Color/Theme/Type`, `NightBackground`, `CatGif`, `PermissionGate`, `Permissions` | 6 |
| [x] | P4 Ring flow (PATCH5) | `RingActivity`, `RingScreen`, `EmergencyButton`, `HappyEndingScreen`, `MissionHost`, `MissionPicker`, `Mission`/`MissionTargets` | 7 |
| [x] | P5 Home & story (PATCH6) | `NavGraph`, `HomeScreen`, `HomeViewModel`, `AlarmEditSheet`, `ModePicker`, `StoryScreen` | 6 |
| [x] | P6 Missions (PATCH6) | Type → Scan (`CameraPreview`, `ObjectScanner`, `ScanMissionScreen`) → Voice (`BeatEngine`, `VoiceMissionScreen`) | 6 |
| [x] | P7 Polish (PATCH7) | Earphone-only mode, custom sound picker, escalation setting, proguard, unit tests, README update | ~5 |

Approx total: **~44 files, ~3,500 lines** (≈ 35 Kotlin files).
Order matters: P0→P1→P2 must work end-to-end (alarm rings on lock screen with vibration/whisper, a simple "Dismiss" button) BEFORE building missions.

---

## 14. Patch note format (`PATCH<N>.md`)

```
# PATCH<N> — <phase/item name>
## Files created
### path/to/File.kt
```kotlin
<full code>
```
## Files changed
### path/to/Other.kt  (lines/regions changed)
<diff or full replaced region>
## DECISIONS
- ...
## BREAKING
- (none)
## How to test
- ...
```
Existing patches: PATCH1 (Flutter prototype, superseded), PATCH2 (Rust prototype, superseded), PATCH3 (README), PATCH4 (P0 scaffold), PATCH5 (P1–P4), PATCH6 (P5–P6), PATCH7 (P7).
Next agent writes **PATCH8**.

---

## 15. Testing checklist (manual, per phase)

- P2: set alarm +2 min, lock phone, wait → screen wakes, vibration/whisper starts, notification visible; reboot → alarm still scheduled.
- Whisper: volume starts barely audible, ramps, never exceeds cap; vibration-only produces no sound.
- Missions: wrong object does not pass; 3 consecutive hits passes; typing requires exact phrase; voice mismatch ignored.
- Emergency: 30 s wait, cancel works, completion dismisses.
- Permissions denied: app never traps the user; skipped missions recorded.
- Unit tests (JVM): `AlarmScheduler.nextTriggerMillis`, `MissionPicker.buildQueue`, Levenshtein matcher, typing validator.

---

## 16. Do NOT

- Do not add network/ads/analytics. Do not add Firebase.
- Do not bundle copyrighted audio/images. Do not scrape Instagram or other sites.
- Do not make dismissal possible without success or the 30 s emergency wait (except Test alarms flagged `isTest`).
- Do not change package name, minSdk, or the contracts in §7 without a `BREAKING` section.
- Do not write long explanations in code; keep functions short.

---

## 17. Glossary

- **Boy / Girl**: just labels (names editable). The boy is the one being woken.
- **Whisper mode**: very quiet rising tune + soft vibration, capped by `maxVolumePercent`.
- **Silent wave**: no sound, vibration amplitude ramps up.
- **Mission**: a task that must be completed to dismiss. **Emergency**: delayed escape hatch.

---

## 18. Contract amendments (PATCH5)

- `RingState.Ringing` gained `isTest: Boolean = false`; `AlarmController.onFired(ctx, alarm, isTest = false)`; new `restoreIfIdle`, `reset()`.
- `AlarmController.dismiss` does NOT reschedule (the receiver already schedules the next repeat at fire time).
- `BootReceiver` listens to `BOOT_COMPLETED` + `MY_PACKAGE_REPLACED` only (DataStore is credential-encrypted, so no `LOCKED_BOOT_COMPLETED`).
- `AlarmScheduler.scheduleTest(ctx, alarm, delayMs=10_000)` fires an unsaved alarm (id 0); real alarm ids start at 1.
- `MissionPicker.implemented` lists the mission types that exist; P6 must add `SCAN`, `VOICE` there and branch in `MissionHost`.
- `MainActivity` currently shows a temporary **DevScreen** (test buttons). P5 replaces it with `NavGraph`/`HomeScreen`.
- `MissionTargets.kt` / `EMERGENCY_WAIT_SECONDS` live in `mission/`.

## 19. Contract amendments (PATCH6)

- `MissionPicker.buildQueue` now checks runtime availability: SCAN needs CAMERA permission + `assets/efficientdet_lite0.tflite`; VOICE needs RECORD_AUDIO + `SpeechRecognizer.isRecognitionAvailable`. TYPE is the fallback.
- `ObjectScanner.wanted` is a `var` (target rotates every 30 s without recreating the detector).
- Scan box overlay is approximate (PreviewView FILL_CENTER vs. normalised bitmap rect).
- `util/Fuzzy.kt` holds `levenshtein` and `speechMatches` (unit-test in P7).
- Manifest has `<queries>` for `android.speech.RecognitionService`.
- Home: id `0` = new alarm; `HomeViewModel.save()` assigns id and schedules.
- Remaining (P7): custom sound picker (SAF), settings/battery-optimisation hint, unit tests, release proguard check.

## 20. Contract amendments (PATCH7) — plan 100% complete

- `HomeScreen(vm, onOpenStory, onOpenSettings)`; new route `settings` → `SettingsScreen(onBack)`.
- `AlarmEditSheet` now edits `soundUri` via SAF `OpenDocument("audio/*")` with persistable read permission.
- New utils: `Battery` (ignore-battery-optimisation intent), `OnResume` composable.
- Manifest: `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (user-triggered only from Settings).
- JVM unit tests in `app/src/test/...` (scheduler, fuzzy match, JSON).
- `assets/ASSETS.txt` lists user-supplied files.
- Future ideas (not planned): home-screen widget, snooze-less statistics, per-alarm cat gif.
