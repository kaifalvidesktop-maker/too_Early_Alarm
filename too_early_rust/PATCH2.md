# PATCH2 — Rust সংস্করণ (egui + rodio)

## Rust ঠিক হবে?
- Windows: সহজ, নিচের কোড চলে।
- Android: সম্ভব (`cargo-apk`/`xbuild`), কিন্তু কম্পন ও ব্যাকগ্রাউন্ড অ্যালার্মে JNI লাগে → Flutter-এর চেয়ে কঠিন।

## ফাইল বসাও (নিজের ফাইল)
- `assets/music.mp3` — অ্যালার্মের গান
- `assets/cat.jpg` (বা `.png`) — বিড়াল মিম (নিজের/লাইসেন্সমুক্ত ছবি)
- `assets/font.ttf` — বাংলা চাইলে Noto Sans Bengali

## স্পিকার
`rodio` + `cpal` দিয়ে সব আউটপুট ডিভাইসের তালিকা; ComboBox থেকে বেছে `OutputStream::try_from_device`। ফিসফিস মোডে ভলিউম 0.08।

## চালানো
```
cargo run --release
```
Android (আলাদা সেটআপ): `cargo install cargo-apk` → Cargo.toml-এ `[lib] crate-type=["cdylib"]` ও `android_main` লাগবে।

## Cargo.toml
```toml
[package]
name = "too_early_alarm"
version = "0.1.0"
edition = "2021"

[dependencies]
eframe = "0.29"
egui_extras = { version = "0.29", features = ["all_loaders"] }
image = { version = "0.25", features = ["jpeg", "png", "gif"] }
rodio = "0.19"
chrono = "0.4"
```

## src/main.rs
```rust
use chrono::{Local, Timelike, Datelike};
use eframe::egui::{self, load::Bytes, Color32, RichText};
use rodio::{cpal::traits::{DeviceTrait, HostTrait}, source::Source, Decoder, OutputStream, OutputStreamHandle, Sink};
use std::{fs::File, io::BufReader, sync::Arc};

#[derive(PartialEq, Clone, Copy)]
enum Mode { Whisper, Normal, Silent }

struct App {
    h: u32, m: u32, mode: Mode, armed: bool, ringing: bool, last_day: u32,
    boy: String, girl: String,
    cat: Option<Arc<[u8]>>,
    devices: Vec<String>, dev: usize,
    stream: Option<(OutputStream, OutputStreamHandle)>,
    sink: Option<Sink>,
}

impl App {
    fn new() -> Self {
        let devices = rodio::cpal::default_host().output_devices()
            .map(|d| d.filter_map(|x| x.name().ok()).collect()).unwrap_or_default();
        Self {
            h: 5, m: 0, mode: Mode::Whisper, armed: false, ringing: false, last_day: 0,
            boy: "Boy".into(), girl: "Girl".into(),
            cat: std::fs::read("assets/cat.jpg").or_else(|_| std::fs::read("assets/cat.png")).ok().map(|v| v.into()),
            devices, dev: 0, stream: None, sink: None,
        }
    }

    // স্পিকার বেছে নিয়ে অডিও স্ট্রিম খোলা
    fn open_speaker(&mut self) {
        let host = rodio::cpal::default_host();
        let dev = host.output_devices().ok()
            .and_then(|mut d| d.find(|x| x.name().ok().as_deref() == self.devices.get(self.dev).map(|s| s.as_str())));
        self.stream = match dev {
            Some(d) => OutputStream::try_from_device(&d).ok(),
            None => OutputStream::try_default().ok(),
        };
    }

    fn play(&mut self) {
        if self.mode == Mode::Silent { return; }
        self.open_speaker();
        if let Some((_, h)) = &self.stream {
            if let (Ok(sink), Ok(f)) = (Sink::try_new(h), File::open("assets/music.mp3")) {
                if let Ok(src) = Decoder::new(BufReader::new(f)) {
                    sink.set_volume(if self.mode == Mode::Whisper { 0.08 } else { 1.0 });
                    sink.append(src.buffered().repeat_infinite());
                    self.sink = Some(sink);
                }
            }
        }
    }

    fn stop(&mut self) {
        if let Some(s) = self.sink.take() { s.stop(); }
        self.stream = None;
        self.ringing = false;
    }
}

impl eframe::App for App {
    fn update(&mut self, ctx: &egui::Context, _: &mut eframe::Frame) {
        ctx.request_repaint_after(std::time::Duration::from_secs(1));
        let n = Local::now();
        if self.armed && !self.ringing && n.hour() == self.h && n.minute() == self.m && self.last_day != n.day() {
            self.last_day = n.day();
            self.ringing = true;
            self.play();
        }
        egui::CentralPanel::default()
            .frame(egui::Frame::none().fill(Color32::from_rgb(11, 19, 48)).inner_margin(20.0))
            .show(ctx, |ui| {
                ui.vertical_centered(|ui| {
                    ui.label(RichText::new("Too Early Alarm").size(30.0).color(Color32::from_rgb(255, 200, 87)));
                    ui.label("Wake one person, without disturbing the other.");
                });
                ui.add_space(12.0);
                if self.ringing {
                    ui.vertical_centered(|ui| {
                        if let Some(c) = &self.cat {
                            ui.add(egui::Image::from_bytes("bytes://cat", Bytes::Shared(c.clone())).max_height(260.0));
                        } else {
                            ui.label(RichText::new("🐱").size(100.0));
                        }
                        ui.label(RichText::new(format!("Wake up {}, quietly!", self.boy)).size(24.0));
                        ui.label(format!("{} is still sleeping... Zzz", self.girl));
                        if ui.button("I'm up").clicked() { self.stop(); }
                    });
                    return;
                }
                ui.horizontal(|ui| {
                    ui.label("Wake:"); ui.text_edit_singleline(&mut self.boy);
                    ui.label("Sleep:"); ui.text_edit_singleline(&mut self.girl);
                });
                ui.horizontal(|ui| {
                    ui.label("Time:");
                    ui.add(egui::DragValue::new(&mut self.h).range(0..=23));
                    ui.label(":");
                    ui.add(egui::DragValue::new(&mut self.m).range(0..=59));
                });
                ui.horizontal(|ui| {
                    ui.radio_value(&mut self.mode, Mode::Whisper, "Whisper");
                    ui.radio_value(&mut self.mode, Mode::Normal, "Normal");
                    ui.radio_value(&mut self.mode, Mode::Silent, "Silent");
                });
                egui::ComboBox::from_label("Speaker")
                    .selected_text(self.devices.get(self.dev).cloned().unwrap_or("Default".into()))
                    .show_ui(ui, |ui| {
                        for (i, d) in self.devices.clone().iter().enumerate() {
                            ui.selectable_value(&mut self.dev, i, d);
                        }
                    });
                ui.add_space(10.0);
                ui.horizontal(|ui| {
                    if ui.button(if self.armed { "Disarm" } else { "Good night - Arm" }).clicked() {
                        self.armed = !self.armed;
                        self.last_day = 0;
                    }
                    if ui.button("Test").clicked() { self.ringing = true; self.play(); }
                });
                if self.armed { ui.label("Alarm armed. Keep the app open and the PC awake."); }
            });
    }
}

fn main() -> eframe::Result {
    eframe::run_native(
        "Too Early Alarm",
        eframe::NativeOptions::default(),
        Box::new(|cc| {
            egui_extras::install_image_loaders(&cc.egui_ctx);
            // বাংলা ফন্ট (ঐচ্ছিক): assets/font.ttf (Noto Sans Bengali)
            if let Ok(b) = std::fs::read("assets/font.ttf") {
                let mut f = egui::FontDefinitions::default();
                f.font_data.insert("bn".into(), egui::FontData::from_owned(b));
                f.families.get_mut(&egui::FontFamily::Proportional).unwrap().insert(0, "bn".into());
                cc.egui_ctx.set_fonts(f);
            }
            Ok(Box::new(App::new()))
        }),
    )
}
```
