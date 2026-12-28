# Noteku

A lightweight Android notes app that stores notes locally on the device.

## Features
- Create and edit notes
- Search note titles and contents
- Delete notes from the editor or by long-pressing a list item
- Offline storage using SQLite
- No account, network permission, or external dependencies

## Compatibility
- Minimum Android version: Android 4.4 (API 19)
- Target SDK: 28
- App ID: `com.noteku.app`

## Build APK
GitHub Actions builds a debug APK whenever code is pushed to `main`, and can also be started manually from the Actions tab.

Download the artifact named `noteku-debug-apk` from a successful workflow run. The workflow uses the Android SDK already provisioned on the GitHub-hosted runner and installs the required API 35 packages.
