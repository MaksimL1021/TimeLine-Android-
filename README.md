# Pixel Planner 🌸

A fully-offline, kawaii pixel-styled task planner for Android. No account, no server,
no internet permission — all data lives in a local Room/SQLite database on the device.

## Features

- **Рабочие зоны (Workspaces):** separate spaces like ВУЗ, Дом, Работа, Проекты.
- Each workspace has three views:
  - **Общий список** — every task, with add/edit/delete, completion toggle, topic marker.
  - **По темам** — group tasks under horizontal topic chips; attach existing tasks to a topic.
  - **Таймлайн** — scheduled tasks on a pinch-zoomable time axis; drag to reschedule,
    drag the right edge to change duration, "Сегодня" jumps to today, tap empty create.
- One task belongs to at most one topic (v1). A task keeps its place in the general list
  even after it's added to a topic.
- Light / Dark / Auto theme, remembered across restarts.

## Tech stack

- Kotlin + Jetpack Compose (Material 3)
- Room (SQLite) for local persistence, KSP for codegen
- MVVM: UI → ViewModel → PlannerRepository → Room DAOs
- Navigation Compose

## Build environment (important — bleeding edge)

This project was set up against a 2026 toolchain:

| Component        | Version                        |
|------------------|--------------------------------|
| Android Gradle Plugin | 9.4.1 (built-in Kotlin)   |
| Kotlin (via AGP) | 2.2.10                         |
| KSP              | 2.2.10-2.0.2                   |
| Gradle           | 9.6.0                          |
| compileSdk / targetSdk | 37                       |
| minSdk           | 26                             |
| JDK              | 17+ (Android Studio JBR 25 works) |

Notes specific to AGP 9:
- The standalone `org.jetbrains.kotlin.android` plugin is **not** applied — AGP 9 has
  built-in Kotlin. Only `kotlin.plugin.compose` and `ksp` are applied.
- `android.disallowKotlinSourceSets=false` in `gradle.properties` lets KSP register its
  generated sources under the built-in Kotlin source sets.

## Building

```bash
# Uses the Gradle wrapper (Gradle 9.6.0)
./gradlew assembleDebug        # debug APK -> app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # JVM unit tests (dates, timeline model)
./gradlew connectedAndroidTest # Room DAO instrumented tests (needs a device/emulator)
./gradlew assembleRelease      # release APK -> app/build/outputs/apk/release/
```

`local.properties` must point `sdk.dir` at your Android SDK (already set for this machine).

## Offline guarantee

The app declares no permissions at all (no `INTERNET`). It runs identically with Wi-Fi,
mobile data, and airplane mode in any state. Data is stored only in the app's private
database; uninstalling the app removes it (export/import is planned for v2).
# TimeLine-Android-
