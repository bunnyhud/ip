# ROCKET VISUAL CLIENT

Android companion app built with Kotlin. Current version: **0.3.0**.

## Features
- Custom ROCKET launcher icon and dark control hub.
- Floating R overlay with explicit Android overlay permission.
- Eight sections: Floating, Visual, Effects, Logs, Stretch, Configs, Performance and Interface.
- Local visual themes, interface effects, compact/minimal options and UI-only performance presets.
- Manual session notes stored locally.
- Layout preview ratios (4:3, 5:4, 16:9, 16:10, 18:9, 19.5:9, 20:9) and interface scale control.
- Three local configuration slots for saving/loading settings.
- Battery settings shortcut where supported.

## Scope and limitations
All visual presets, stretch ratios, effects and performance controls apply only to ROCKET's own interface or preview. The app does not inject into Standoff 2, read or alter game memory/assets, reveal hidden players, intercept gameplay events, or promise increased FPS in third-party games. Session logs are manual notes, not game telemetry.

## Build
Open in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then build the debug variant. GitHub Actions builds the debug APK on pushes to `main` and stores it as a workflow artifact.
