# 🌿 Wellora — Your Personal Wellness Habit Tracker

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room%20DB-FF6F00?style=for-the-badge&logo=sqlite&logoColor=white)
![Material3](https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=material-design&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26-orange?style=for-the-badge)
![Version](https://img.shields.io/badge/Version-1.0-blue?style=for-the-badge)
[![Live Demo](https://img.shields.io/badge/Live%20Demo-Try%20it%20now-FF4500?style=for-the-badge&logo=appetize)](https://appetize.io/app/b_27ynrmub7of56r2qf3t7awvupi)

> **Build streaks. Break bad patterns. One tap to log Water, Exercise, Sleep, and Meditation — with real stats that actually tell you something.**

[📱 Features](#-features) • [🏗️ Architecture](#️-architecture) • [🚀 Getting Started](#-getting-started) • [🎯 Future Goals](#-future-goals) • [🔗 Live Demo](https://appetize.io/app/b_27ynrmub7of56r2qf3t7awvupi)

---

## 📸 Screenshots

<p align="center">
  <b>Splash</b>&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;<b>Dashboard</b>&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;<b>Habit Stats</b><br/>
  <img src="screenshots/screen_splash.gif" height="420" />
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <img src="screenshots/screen_dashboard.png" height="420" />
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <img src="screenshots/screen_stats.png" height="420" />
</p>
<br/>
<p align="center">
  <b>Log Entry</b>&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;<b>Entry Detail</b>&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;&emsp;<b>Date Filter</b><br/>
  <img src="screenshots/screen_add_edit.png" height="420" />
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <img src="screenshots/screen_detail.png" height="420" />
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <img src="screenshots/screen_date_filter.png" height="420" />
</p>

> 📂 *All high-resolution screenshots are available in the [`screenshots/`](screenshots/) directory.*

---

## 🤔 The Problem

Most people want to build better health habits — drink more water, exercise regularly, sleep enough, meditate daily. The problem? Habit apps are either:

- **Too complex** — bloated with features nobody uses, requiring setup that feels like a project.
- **Too shallow** — basic streak counters with no real insight into your actual patterns.
- **Not local-first** — requiring accounts, subscriptions, or cloud sync before you can log a single glass of water.

**I built Wellora to fix that.**

---

## 💡 The Solution

Wellora is a focused, offline-first native Android app that makes habit tracking effortless. Log your Water 💧, Exercise 🏃, Sleep 😴, and Meditation 🧘 in seconds — and get back genuinely useful stats: daily totals, weekly averages, monthly summaries, and consecutive-day streaks. No account. No subscription. No internet required.

One app. Four habits. Complete clarity on how consistent you actually are.

---

## ✨ Features

### 📊 Dashboard — Your Day at a Glance
- 2×2 category grid with today's logged total and unit displayed per habit.
- **Streak badge** (🔥 Nd) automatically surfaces on any card where you have an active consecutive-day streak.
- Dynamic greeting with today's date — the app always feels current.
- One-tap FAB to quickly log any entry without navigating to a specific category first.

### 📈 Habit Stats Screen — Real Insight Per Category
- Dedicated stats page for each of the 4 habit types.
- **Summary cards** showing: total today, total this week, total this month, and weekly average.
- **Animated progress bar** visualising today's total against the week's best.
- Full scrollable history of every logged entry for that habit.
- **Date range filter** — tap the calendar to drill into any single day's history.
- Quick-filter chips to toggle between custom date ranges and the default "this week" view.
- Inline delete with a confirmation dialog to prevent accidental removal.

### ✏️ Log & Edit Entry — Precise and Flexible
- Supports all 4 habit types from a single form — the unit label auto-updates (ml / min / hrs) as you switch.
- Numeric input with built-in validation: blank and zero values are rejected with clear inline error messages.
- **Date picker** restricted to today or past dates only — no future logging.
- Optional free-text notes field for context (e.g., "post-gym session", "woke up at 3am").
- Full edit support: pre-populates all fields when editing an existing entry.

### 🔍 Entry Detail View
- Full read-only breakdown of a single logged entry: habit type, value + unit, date, timestamp, and notes.
- Direct shortcut to edit the entry from the detail screen.

### 🏆 Streak Engine
- Calculates consecutive-day streaks per habit type independently using epoch-day arithmetic.
- Streak resets if no entry was logged on either today or yesterday — accurate and honest.
- Streak count displayed live on the dashboard and in the stats screen.

### 🎨 Polished UI/UX
- Built entirely with Jetpack Compose + Material 3.
- Each habit has its own accent colour and icon — Water (blue), Exercise (green), Sleep (indigo), Meditation (purple).
- Animated splash screen with the Wellora logo on launch.
- Snackbar feedback for every create, update, and delete action.
- Fully offline — all data lives in a local Room (SQLite) database.

---

## 🏗️ Architecture

Wellora is built using the **MVVM (Model-View-ViewModel)** architectural pattern, with a **Repository layer** for clean separation between the database and the UI:

```text
wellora/
├── README.md                                   # This file
├── LICENSE                                     # CC BY-NC 4.0 open-source rights
├── screenshots/                                # High-res UI captures and GIFs
│   ├── screen_splash.gif
│   ├── screen_dashboard.png
│   ├── screen_stats.png
│   ├── screen_add_edit.png
│   ├── screen_detail.png
│   └── screen_date_filter.png
├── app/
│   ├── build.gradle.kts                        # App-level build configurations
│   └── src/main/
│       ├── AndroidManifest.xml                 # App manifest (permissions, components)
│       └── java/com/wellness/habitlog/
│           ├── MainActivity.kt
│           ├── AppNavigation.kt                # Sealed routes + NavHost graph
│           ├── data/
│           │   ├── HabitEntry.kt               # Room @Entity — core data model
│           │   ├── HabitDao.kt                 # DAO: queries, aggregates, streak data
│           │   ├── HabitDatabase.kt            # Room database singleton
│           │   └── HabitRepository.kt          # Abstracts all DAO access
│           ├── viewmodel/
│           │   └── HabitViewModel.kt           # State, filters, streak engine, summaries
│           └── ui/
│               ├── screens/
│               │   ├── SplashScreen.kt
│               │   ├── MainScreen.kt           # Dashboard grid
│               │   ├── HabitStatsScreen.kt     # Per-habit analytics + history
│               │   ├── AddEditScreen.kt        # Log / edit entry form
│               │   └── DetailScreen.kt         # Read-only entry view
│               ├── components/
│               │   ├── HabitCard.kt            # Reusable history list item
│               │   ├── SummaryCard.kt          # Animated stats card
│               │   └── HabitUtils.kt           # Colour, icon, format helpers
│               └── theme/
│                   ├── Color.kt
│                   └── Theme.kt                # Material 3 colour scheme
├── gradle/                                     # Gradle wrapper and version catalog
│   └── libs.versions.toml                      # Centralized dependency management
├── build.gradle.kts                            # Project-level build configurations
├── settings.gradle.kts                         # Project settings and module definitions
├── gradlew                                     # Linux/macOS build script
└── gradlew.bat                                 # Windows build script
```

### 🔧 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0.21 |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Navigation** | Navigation Compose 2.7.7 (string-route based) |
| **State Management** | ViewModel + StateFlow + SharedFlow |
| **Local Database** | Room 2.6.1 (SQLite) |
| **Async / Reactive** | Kotlin Coroutines + Flow |
| **Annotation Processing** | KSP 2.0.21-1.0.25 |
| **Architecture Pattern** | MVVM + Repository |
| **Build System** | Gradle KTS + Version Catalog |
| **Min SDK** | API 26 (Android 8.0 Oreo) |
| **Target SDK** | API 34 (Android 14) |

### 🧮 Streak Calculation Engine

The streak algorithm runs entirely in the ViewModel using epoch-day arithmetic — no third-party library required:

```kotlin
// Streak logic — HabitViewModel.kt
private suspend fun calculateStreak(habitType: String): Int {
    val epochDays = repository.getDistinctEpochDaysForHabit(habitType).sortedDescending()
    if (epochDays.isEmpty()) return 0

    val todayEpochDay = (System.currentTimeMillis() / 86_400_000L).toInt()
    if (epochDays.first() < todayEpochDay - 1) return 0   // gap > 1 day → streak dead

    var streak = 0
    var expected = epochDays.first()
    for (day in epochDays) {
        if (day == expected) { streak++; expected-- } else break
    }
    return streak
}
```

A streak breaks immediately if the last logged day is more than one calendar day before today — no grace periods, no artificial inflation.

---

## 📱 Screens

| Screen | What It Does |
|---|---|
| **Splash** | Animated Wellora logo on launch |
| **Dashboard (Main)** | 2×2 grid of habit categories — daily totals, streak badges, quick-add FAB |
| **Habit Stats** | Full analytics for one habit: summary cards, animated progress bar, date-filtered history, inline delete |
| **Add / Edit Entry** | Single form to log or update any entry — type selector, value input, date picker, notes |
| **Detail** | Read-only view of a single log entry with edit shortcut |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 11+
- Android device or emulator (API 26+)

### Run Locally

```bash
git clone https://github.com/meel-ayush/wellora.git
cd wellora
```

Open the project in Android Studio → select your device → click ▶ **Run**

> *No API keys, no internet connection, no backend required. The app runs fully offline using a local Room database.*

---

## ⚠️ Current Storage Model

Wellora v1.0 stores all data locally using **Room (SQLite)**. Entries persist across app restarts on the same device indefinitely. There is no cloud sync, no user account, and no network dependency — this was a deliberate design decision to ensure the app is instant, private, and dependency-free while the core tracking engine and UX were being validated.

---

## 🎯 Future Goals

Here's what's planned for upcoming versions:

- [ ] **Daily targets & progress rings** — Set a daily goal per habit (e.g., 2000ml water) and see a progress ring fill in real time.
- [ ] **Bar / line charts** — Visual weekly and monthly trend charts using a charting library.
- [ ] **Push notifications & reminders** — Configurable daily reminders per habit with custom times.
- [ ] **Cloud sync & multi-device support** — Firebase Firestore backend for syncing across devices.
- [ ] **Custom habit types** — Allow users to define their own habits beyond the built-in four.
- [ ] **Export to CSV** — One-tap export of the full history for personal data analysis.
- [ ] **Widgets** — Home screen widgets showing today's totals and streak counts.
- [ ] **Dark mode** — Full Material 3 dynamic colour theming with dark/light toggle.

---

## 🎯 Why This Project?

Most wellness apps are either overkill or oversimplified. Wellora finds the productive middle ground: enough structure to build real habits, enough simplicity to actually use it every day.

This project demonstrates:
- End-to-end native Android development with Jetpack Compose and Material 3.
- Production-grade Room database integration with complex DAO queries (aggregates, date-range filtering, epoch-day streak arithmetic).
- Reactive UI architecture using StateFlow and coroutine-based data pipelines.
- Clean MVVM + Repository separation that is genuinely ready to scale — plug in a Firestore backend and nothing in the ViewModel or UI layer needs to change.

---

## 🧑‍💻 Developer

**Ayush Meel**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=flat&logo=linkedin)](https://linkedin.com/in/ayushmeel)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-181717?style=flat&logo=github)](https://github.com/meel-ayush)

---

## 📄 License

This project is licensed under the [Creative Commons Attribution-NonCommercial 4.0 International License (CC BY-NC 4.0)](LICENSE).

*In short: You are free to download, modify, and use this code privately for local learning or school projects. However, if you share this project or any modifications publicly, you must give clear credit to the original author. You are strictly prohibited from using this project, its code, or its concepts for commercial purposes, generating revenue, or business operations without explicit written permission.*

---

<div align="center">
  <i>Built with ❤️ and a stubborn belief that consistency beats intensity — every time.</i>
</div>
