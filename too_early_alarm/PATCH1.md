# PATCH1 — Too Early Alarm (নতুন অ্যাপ)

## কেন Flutter?
একই Dart কোড → Android + Windows (+iOS/Web)। native UI/অ্যানিমেশন, কম্পন/অডিও প্লাগিন আছে, দ্রুত বিল্ড।

## সেটআপ
```
flutter create . --platforms=android,windows
# নিচের ফাইলগুলো বদলাও, তারপর:
flutter pub get
flutter run -d windows     # বা: flutter run (Android)
flutter build apk          # Android
flutter build windows      # Windows
```
## পরিবর্তন
1. `pubspec.yaml` — নতুন (নিচে)
2. `lib/main.dart` — নতুন (নিচে)
3. `android/app/src/main/AndroidManifest.xml` — `<manifest>`-এর ভেতরে যোগ:
```xml
<uses-permission android:name="android.permission.VIBRATE"/>
<uses-permission android:name="android.permission.WAKE_LOCK"/>
```
## সীমাবদ্ধতা
- অ্যালার্ম বাজতে অ্যাপ খোলা থাকতে হবে (wakelock চালু থাকে); ফোন চার্জে রাখো।
- Windows-এ কম্পন নেই; ফিসফিস সুর কাজ করে।

## pubspec.yaml
```yaml
name: too_early_alarm
description: Wake one person, without disturbing the other.
publish_to: none
version: 1.0.0
environment:
  sdk: ">=3.0.0 <4.0.0"
dependencies:
  flutter:
    sdk: flutter
  shared_preferences: ^2.2.2
  vibration: ^1.8.4
  audioplayers: ^6.0.0
  wakelock_plus: ^1.2.5
flutter:
  uses-material-design: true
```

## lib/main.dart
```dart
import 'dart:async';
import 'dart:math';
import 'dart:typed_data';
import 'package:audioplayers/audioplayers.dart';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:vibration/vibration.dart';
import 'package:wakelock_plus/wakelock_plus.dart';

void main() => runApp(const App());

const bg1 = Color(0xFF0B1330), bg2 = Color(0xFF1B2A5C), accent = Color(0xFFFFC857);

class App extends StatelessWidget {
  const App({super.key});
  @override
  Widget build(BuildContext c) => MaterialApp(
        title: 'Too Early Alarm',
        debugShowCheckedModeBanner: false,
        theme: ThemeData.dark(useMaterial3: true).copyWith(
            colorScheme: ColorScheme.fromSeed(
                seedColor: accent, brightness: Brightness.dark)),
        home: const Home(),
      );
}

class Night extends StatelessWidget {
  final Widget child;
  const Night({super.key, required this.child});
  @override
  Widget build(BuildContext c) => Container(
        decoration: const BoxDecoration(
            gradient: LinearGradient(
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
                colors: [bg1, bg2])),
        child: SafeArea(child: child),
      );
}

// ---------- Home / controller ----------
class Home extends StatefulWidget {
  const Home({super.key});
  @override
  State<Home> createState() => _HomeState();
}

class _HomeState extends State<Home> {
  TimeOfDay time = const TimeOfDay(hour: 5, minute: 0);
  String mode = 'vib', boy = 'ছেলে', girl = 'মেয়ে';
  bool armed = false, ringing = false;
  int lastDay = -1;
  Timer? timer;
  late SharedPreferences sp;

  static const modes = {
    'vib': ['📳', 'শুধু কম্পন', 'ফোন তার দিকের বালিশে কাঁপবে'],
    'whisper': ['🤫', 'ফিসফিস অ্যালার্ম', 'খুব আস্তে নরম সুর + হালকা কম্পন'],
    'silent': ['🌙', 'নীরব + হালকা ঢেউ', 'শব্দ নেই, শুধু আলতো কম্পন'],
  };

  @override
  void initState() {
    super.initState();
    SharedPreferences.getInstance().then((p) {
      sp = p;
      setState(() {
        time = TimeOfDay(
            hour: p.getInt('h') ?? 5, minute: p.getInt('m') ?? 0);
        mode = p.getString('mode') ?? 'vib';
        boy = p.getString('boy') ?? boy;
        girl = p.getString('girl') ?? girl;
      });
      if (!(p.getBool('seen') ?? false)) {
        p.setBool('seen', true);
        WidgetsBinding.instance.addPostFrameCallback((_) => story());
      }
    });
  }

  void story() => Navigator.push(
      context, MaterialPageRoute(builder: (_) => StoryPage(boy: boy, girl: girl)));

  void arm() {
    sp.setInt('h', time.hour);
    sp.setInt('m', time.minute);
    sp.setString('mode', mode);
    sp.setString('boy', boy);
    sp.setString('girl', girl);
    WakelockPlus.enable();
    lastDay = -1;
    timer?.cancel();
    timer = Timer.periodic(const Duration(seconds: 1), (_) {
      final n = DateTime.now();
      if (n.hour == time.hour && n.minute == time.minute && lastDay != n.day) {
        lastDay = n.day;
        ring();
      }
    });
    setState(() => armed = true);
  }

  void disarm() {
    timer?.cancel();
    WakelockPlus.disable();
    setState(() => armed = false);
  }

  Future<void> ring() async {
    if (ringing) return;
    ringing = true;
    await Navigator.push(
        context,
        MaterialPageRoute(
            builder: (_) => RingPage(mode: mode, boy: boy, girl: girl)));
    ringing = false;
  }

  @override
  void dispose() {
    timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext c) => Scaffold(
        body: Night(
          child: ListView(padding: const EdgeInsets.all(20), children: [
            const Text('😴 Too Early Alarm',
                textAlign: TextAlign.center,
                style: TextStyle(fontSize: 28, fontWeight: FontWeight.bold)),
            const Text('একজনকে জাগাও, অন্যজনকে নয়',
                textAlign: TextAlign.center,
                style: TextStyle(color: Colors.white70)),
            const SizedBox(height: 16),
            Row(children: [
              Expanded(child: _name('🧑 যাকে জাগাবে', boy, (v) => boy = v)),
              const SizedBox(width: 10),
              Expanded(child: _name('👧 যে ঘুমাবে', girl, (v) => girl = v)),
            ]),
            const SizedBox(height: 16),
            InkWell(
              onTap: () async {
                final t = await showTimePicker(context: c, initialTime: time);
                if (t != null) setState(() => time = t);
              },
              child: Container(
                padding: const EdgeInsets.all(18),
                decoration: BoxDecoration(
                    color: Colors.white10, borderRadius: BorderRadius.circular(20)),
                child: Column(children: [
                  Text(time.format(c),
                      style: const TextStyle(
                          fontSize: 56, color: accent, fontWeight: FontWeight.w300)),
                  Text('শুধু $boy জাগবে • $girl ঘুমাবে 💤',
                      style: const TextStyle(color: Colors.white70)),
                ]),
              ),
            ),
            const SizedBox(height: 16),
            for (final e in modes.entries)
              Card(
                color: mode == e.key ? accent.withOpacity(.2) : Colors.white10,
                child: ListTile(
                  leading: Text(e.value[0], style: const TextStyle(fontSize: 28)),
                  title: Text(e.value[1]),
                  subtitle: Text(e.value[2]),
                  trailing: mode == e.key
                      ? const Icon(Icons.check_circle, color: accent)
                      : null,
                  onTap: () => setState(() => mode = e.key),
                ),
              ),
            const SizedBox(height: 12),
            FilledButton.icon(
              style: FilledButton.styleFrom(
                  padding: const EdgeInsets.all(16),
                  backgroundColor: armed ? Colors.redAccent : accent,
                  foregroundColor: armed ? Colors.white : bg1),
              onPressed: armed ? disarm : arm,
              icon: Icon(armed ? Icons.bedtime_off : Icons.bedtime),
              label: Text(armed ? 'অ্যালার্ম বন্ধ করো' : 'শুভরাত্রি – অ্যালার্ম চালু',
                  style: const TextStyle(fontSize: 18)),
            ),
            if (armed)
              const Padding(
                padding: EdgeInsets.all(12),
                child: Text('📱 ফোন চার্জে রেখে অ্যাপ খোলা রাখো, তার দিকের বালিশের পাশে।',
                    textAlign: TextAlign.center,
                    style: TextStyle(color: Colors.white60)),
              ),
            Row(mainAxisAlignment: MainAxisAlignment.center, children: [
              TextButton(onPressed: story, child: const Text('📖 গল্প দেখো')),
              TextButton(
                  onPressed: () => Navigator.push(
                      c, MaterialPageRoute(builder: (_) => RingPage(mode: mode, boy: boy, girl: girl))),
                  child: const Text('🔔 টেস্ট')),
            ]),
          ]),
        ),
      );

  Widget _name(String l, String v, void Function(String) f) => TextFormField(
        initialValue: v,
        decoration: InputDecoration(labelText: l, border: const OutlineInputBorder()),
        onChanged: f,
      );
}

// ---------- Story mode ----------
class StoryPage extends StatefulWidget {
  final String boy, girl;
  const StoryPage({super.key, required this.boy, required this.girl});
  @override
  State<StoryPage> createState() => _StoryPageState();
}

class _StoryPageState extends State<StoryPage> with SingleTickerProviderStateMixin {
  int i = 0;
  late final AnimationController ac =
      AnimationController(vsync: this, duration: const Duration(milliseconds: 150))
        ..repeat(reverse: true);
  @override
  void dispose() {
    ac.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext c) {
    final b = widget.boy, g = widget.girl;
    final s = [
      ['🌙🛏️😴', 'রাত ১১টা', '$b আর $g একই বিছানায় ঘুমাচ্ছে। অন্ধকার ঘর, নরম কম্বল। কী শান্তি!', false],
      ['⏰', 'সকাল ৫:০০', '$b-এর অ্যালার্ম: "পিঁ পিঁ পিঁ পিঁ!!!" ভয়ংকর জোরে!', true],
      ['😡🫣🛏️', '$g জেগে গেছে!', 'কম্বলে মুখ ঢেকে মনে মনে: "এত সকালে!! আমার বয়ফ্রেন্ডের অ্যালার্ম এত Too Early কেন?!"', false],
      ['🥷🚶', 'প্রতিদিন একই কাণ্ড', '$b চুপিচুপি বেরোয়, কিন্তু $g-এর ঘুম আর আসে না। রোজ ঝগড়া! 😤', false],
      ['💡📱', 'সমাধান!', 'তারা বানাল Too Early Alarm — শুধু $b জাগবে, $g নয়।', false],
      ['😊🛏️💤', 'সুখের সমাপ্তি', '$b নিঃশব্দে উঠল। $g শান্তিতে ঘুমাচ্ছে। কোনো ঝগড়া নেই! ❤️', false],
    ][i];
    return Scaffold(
      body: Night(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(children: [
            Expanded(
              child: Center(
                child: AnimatedBuilder(
                  animation: ac,
                  builder: (_, ch) => Transform.rotate(
                      angle: s[3] == true ? (ac.value - .5) * .3 : 0, child: ch),
                  child: Text(s[0] as String, style: const TextStyle(fontSize: 80)),
                ),
              ),
            ),
            Text(s[1] as String,
                style: const TextStyle(fontSize: 26, color: accent, fontWeight: FontWeight.bold)),
            const SizedBox(height: 10),
            Text(s[2] as String,
                textAlign: TextAlign.center, style: const TextStyle(fontSize: 18)),
            const SizedBox(height: 24),
            FilledButton(
              onPressed: () => i < 5 ? setState(() => i++) : Navigator.pop(c),
              child: Text(i < 5 ? 'পরের দৃশ্য →' : 'অ্যালার্ম সেট করি ✔'),
            ),
          ]),
        ),
      ),
    );
  }
}

// ---------- Ring page ----------
class RingPage extends StatefulWidget {
  final String mode, boy, girl;
  const RingPage({super.key, required this.mode, required this.boy, required this.girl});
  @override
  State<RingPage> createState() => _RingPageState();
}

class _RingPageState extends State<RingPage> {
  final player = AudioPlayer();
  Timer? t;
  bool done = false;

  Uint8List wav(double freq, double secs) {
    const sr = 8000;
    final n = (sr * secs).toInt();
    final d = ByteData(44 + n * 2);
    void s(int o, String x) {
      for (var k = 0; k < 4; k++) d.setUint8(o + k, x.codeUnitAt(k));
    }
    s(0, 'RIFF'); d.setUint32(4, 36 + n * 2, Endian.little); s(8, 'WAVE'); s(12, 'fmt ');
    d.setUint32(16, 16, Endian.little); d.setUint16(20, 1, Endian.little);
    d.setUint16(22, 1, Endian.little); d.setUint32(24, sr, Endian.little);
    d.setUint32(28, sr * 2, Endian.little); d.setUint16(32, 2, Endian.little);
    d.setUint16(34, 16, Endian.little); s(36, 'data'); d.setUint32(40, n * 2, Endian.little);
    for (var k = 0; k < n; k++) {
      final env = sin(pi * k / n); // soft fade in/out
      d.setInt16(44 + k * 2, (sin(2 * pi * freq * k / sr) * env * 12000).toInt(), Endian.little);
    }
    return d.buffer.asUint8List();
  }

  Future<void> vib(int ms) async {
    try {
      if (await Vibration.hasVibrator() == true) Vibration.vibrate(duration: ms);
    } catch (_) {}
  }

  @override
  void initState() {
    super.initState();
    final m = widget.mode;
    if (m == 'whisper') {
      player.setReleaseMode(ReleaseMode.loop);
      player.setVolume(.08);
      player.play(BytesSource(wav(440, 2)));
    }
    t = Timer.periodic(const Duration(seconds: 2), (_) =>
        vib(m == 'vib' ? 900 : 250));
    vib(m == 'vib' ? 900 : 250);
  }

  void stop() {
    t?.cancel();
    player.stop();
    try { Vibration.cancel(); } catch (_) {}
    setState(() => done = true);
  }

  @override
  void dispose() {
    t?.cancel();
    player.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext c) => Scaffold(
        body: Night(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(mainAxisAlignment: MainAxisAlignment.center, children: [
              Text(done ? '😊🛏️💤' : '🫨📳',
                  style: const TextStyle(fontSize: 80)),
              const SizedBox(height: 16),
              Text(done ? 'সুপ্রভাত ${widget.boy}!' : 'উঠো ${widget.boy}, চুপিচুপি! 🤫',
                  style: const TextStyle(fontSize: 26, color: accent, fontWeight: FontWeight.bold)),
              const SizedBox(height: 10),
              Text(
                  done
                      ? '${widget.girl} শান্তিতে ঘুমাচ্ছে। কোনো ঝগড়া নেই! ❤️'
                      : '${widget.girl} এখনো গভীর ঘুমে... Zzz 💤',
                  textAlign: TextAlign.center,
                  style: const TextStyle(fontSize: 18)),
              const SizedBox(height: 30),
              FilledButton(
                onPressed: done ? () => Navigator.pop(c) : stop,
                child: Text(done ? 'ঠিক আছে' : 'আমি উঠেছি ✔'),
              ),
            ]),
          ),
        ),
      );
}
```
