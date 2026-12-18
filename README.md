# Deenora — Your Daily Companion for Deen

A native Android app (Kotlin + Jetpack Compose, Material 3) built from the *Deenora Product & Business Blueprint*.
It covers the full **Phase 1 (MVP)** scope plus the **Hijri calendar** and **Ramadan mode** from Phase 2.

## Features

| Area | What's included |
|---|---|
| **Home** | Salaam greeting, Hijri + Gregorian date, live next-prayer countdown hero, today's 5 prayers, quick actions, continue reading, ayah of the day, dua of the day, next Islamic event |
| **Quran** | All 114 surahs (Tanzil Arabic text), Saheeh International (EN) + Jalandhry (UR) translations, surah / juz / bookmark tabs, search, last-read position, sajdah markers, Bismillah header, copy / share / bookmark / report-error per ayah, adjustable Arabic size and line spacing, translation modes (app language / EN / UR / both / Arabic only), **low-glare Sepia and Night reading themes** |
| **Prayer times** | On-device calculation (Adhan library), 10 recognised methods, Hanafi / standard Asr, high-latitude rules, day-by-day navigation, per-prayer alerts, "minutes before" offset, precise-alarm prompt, reboot-safe scheduling |
| **Qibla** | Rotation-vector compass corrected for magnetic declination, Kaaba marker, haptic "aligned" feedback, distance to the Kaaba, calibration warning, no-sensor fallback, **Open in Maps** fallback |
| **Duas & adhkar** | Morning / evening adhkar (Arabic, transliteration, translation, count, virtue, hadith source), daily-life duas, Quranic duas (pulled live from the Quran text), hardship duas, Ramadan duas, save / copy / share / report |
| **Tasbeeh** | Large tap circle with progress ring and bead lights, 6 dhikr presets, targets 33 / 99 / 100 / ∞, rounds and all-time totals, haptics toggle, auto-save |
| **Hijri calendar** | Umm al-Qura month grid with Gregorian dates, Fridays highlighted, key dates, ±2-day moon-sighting adjustment |
| **Ramadan** | Countdown / day-of-Ramadan hero, today's suhoor and iftar, full month timetable, fasting tracker, 30-juz Quran goal tracker |
| **Learn** | 5 lessons (Pillars of Islam, Articles of Faith, Wudu, Daily Prayers, Fasting) with references, a quiz per lesson and progress tracking |
| **Profile** | Language (English / اردو, RTL), theme (system / light / dark), translation mode, location, calculation settings, notifications, quiet hours, saved items, **delete all my data**, About & content-source register |
| **Onboarding** | Welcome → language → location (GPS or manual city, permission asked only on tap) → calculation method → home. No account required. |

## Design

* **Palette:** deep emerald, warm ivory, charcoal, restrained gold (Blueprint §5); full light and dark schemes.
* **Islamic motifs:** an interlaced eight-pointed-star (khatam) lattice behind hero cards, pointed mihrab arches, Rub el Hizb star medallions for surah/ayah numbers, and a custom set of line icons (mosque, Quran on a rehal stand, Kaaba, tasbeeh, lantern, crescent, raised hands…).
* **Typography:** Amiri Quran for the Quran, Amiri for duas, Noto Nastaliq Urdu for the Urdu interface, Plus Jakarta Sans for English — all OFL-licensed and bundled.
* **Responsive at any size:**
  * Phones: bottom navigation bar.
  * Landscape phones, foldables and tablets: navigation rail.
  * Expanded widths (≥ 840 dp): two-pane Quran (index + reader), two-column Prayer / Calendar / Ramadan / Profile, adaptive grids everywhere, and capped line lengths for comfortable reading.
* Accessibility: respects system font scale, content descriptions on icon buttons, 48 dp touch targets, information never conveyed by colour alone.

## Build & run

1. Install **Android Studio** (Ladybug 2024.2 or newer) with JDK 17+.
2. *File ▸ Open* the `Deenora` folder and let Gradle sync (it downloads Gradle 8.11.1, AGP 8.7.3, Kotlin 2.1.0 and the libraries).
3. Run the `app` configuration on a device or emulator (Android 8.0 / API 26 or newer).

If Android Studio offers to upgrade the Android Gradle Plugin, accepting is fine.

> **Note:** the project was written without access to the Android SDK, so it has not been compiled yet. If the first sync or build reports an error, send the message and it can be fixed quickly.

### Before publishing on Google Play (from the blueprint)
* Bump `targetSdk` / `compileSdk` to the level Google Play currently requires.
* Replace `support@deenora.app` (in `ui/Format.kt`) with your real support address, and publish a privacy policy.
* Have a qualified reviewer verify all religious content (see below), then sign an App Bundle.

## Content sources and review status

| Content | Source | Status |
|---|---|---|
| Quran Arabic | Tanzil Quran Text (Simple, Hafs) — bundled verbatim, 6,236 ayahs, verse counts verified per surah | Verified text, never edited |
| English translation | Saheeh International (via Tanzil) | Check licence terms for commercial use |
| Urdu translation | Fateh Muhammad Jalandhry (via Tanzil) | Check licence terms for commercial use |
| Morning / evening adhkar | Seen-Arabic/Morning-And-Evening-Adhkar-DB (MIT) | Needs scholar review; Urdu translations still to be added |
| Quranic duas | Read at runtime from the Tanzil text by ayah reference | Text verified (from Quran) |
| Hadith duas (daily, hardship, Ramadan) | Curated with Bukhari / Muslim / Abu Dawud / Tirmidhi / Ibn Majah references | **Pending scholar review** (`"review": "pending"` in `assets/duas/duas.json`) |
| Lessons | Written for Deenora with Quran / hadith references | **Pending scholar review** |
| Prayer times / Qibla | Adhan (batoulapps, MIT) | Validate against local mosque timetables |

Every ayah and dua has a **Report a content error** button that opens an email to the support address (Blueprint §4 correction process).

## Project structure

```
app/src/main/
├── assets/            quran/{ar,en,ur,meta}.json · duas/{duas,adhkar}.json · learn/lessons.json · cities.json
├── java/com/deenora/app/
│   ├── data/          Settings (DataStore) · Quran · Prayer (Adhan) · Hijri · Content · Location
│   ├── notify/        Notification channels, alarm scheduler, boot receiver
│   ├── qibla/         Compass heading sensor
│   └── ui/            theme · components (ornaments, glyphs, cards) · navigation · screens
└── res/               fonts · strings (en + ur) · adaptive icon · splash
tools/                 Python scripts that regenerate the assets and strings
licenses/              Font and dataset licences
```

## Privacy

No account, no ads, no analytics, and the app makes no network requests of its own (it does not even request the INTERNET permission). Location (approximate only), bookmarks and settings stay in local DataStore storage. *Profile ▸ Delete all my data* erases everything.
