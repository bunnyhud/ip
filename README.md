# ROCKET VISUAL CLIENT

Android companion app built with Kotlin.

## Version 0.2.0
- Redesigned dark home screen.
- Floating R button with drag-to-move support.
- Overlay permission handoff resumes the overlay automatically after approval.
- Foreground service notification keeps the user-enabled overlay service alive.
- Local profile presets: Performance, Battery Saver, Potato UI and Standard.
- Profiles are stored with SharedPreferences.

## Scope and limitations
The presets adjust the ROCKET companion interface only. ROCKET does not inject into games, read game memory, alter game assets, reveal hidden players, or promise higher FPS in third-party games. Use Android and device-manufacturer settings for system-level performance options.

## Build
Open this repository in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then build the app debug variant. GitHub Actions also builds the debug APK on pushes to `main` and stores it as a workflow artifact.
