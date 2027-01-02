# Noteku

A lightweight, offline Android notes app built with Java and native Android views. Notes are stored locally with the platform SQLite database; the app has no runtime third-party dependencies and does not request network access.

## Features
- Create and edit notes
- Search note titles and contents
- Delete notes from the editor or by long-pressing a list item
- Offline storage using SQLite
- No account, network permission, or external runtime dependencies

## Lightweight design
- Java + native Android Views (no Compose, Flutter, or React Native)
- SQLiteOpenHelper for local storage
- Minimum SDK 16 (Android 4.1)
- R8 code shrinking and resource shrinking enabled for release builds

## Compatibility
- Minimum Android version: Android 4.1 (API 16)
- Target SDK: 36
- App ID: `com.noteku.app`

## Build APK
GitHub Actions builds a debug APK whenever code is pushed to `main`, and can also be started manually from the Actions tab.

Download the artifact named `noteku-debug-apk` from a successful workflow run. The workflow uses Java 17 and installs Android SDK API 36 and Build Tools 36.0.0.

The debug APK is intended for direct installation and testing. Release builds enable R8 and resource shrinking; a distributable release APK must be signed with the app's release key.
