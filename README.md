# Antilevity

[![Build APK](https://github.com/gabrieljamesbenedict/antilevity/actions/workflows/build-apk.yml/badge.svg)](https://github.com/gabrieljamesbenedict/antilevity/actions/workflows/build-apk.yml)
[![Latest Release](https://img.shields.io/github/v/release/gabrieljamesbenedict/antilevity)](https://github.com/gabrieljamesbenedict/antilevity/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE.md)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions/oreo)

A simple mobile wrapper for **Google Antigravity** on Android devices below version 14 (**Android 8.0 and up**).

> **Disclaimer:** Antilevity is an unofficial wrapper created for compatibility with older Android versions and is not affiliated with or endorsed by Google.

## Why?

When an official mobile app stops supporting older Android versions, Antilevity lets you keep using Google Antigravity's web version as a standalone app on your phone—without needing a newer OS or extra bloat.

## Features

- Full-screen access to `https://antigravity.google.com/remote`
- Clean edge-to-edge layout with light and dark mode support
- Keeps you signed in between sessions
- Opens Google sign-in inside the app and sends external links to your default browser
- Back button navigates page history before closing the app
- File upload support
- Thin top loading progress bar
- Doesn't reload when you rotate your phone
- Built-in update checker that downloads and verifies new releases from GitHub

## Download & Install

1. Go to the [Releases](https://github.com/gabrieljamesbenedict/antilevity/releases/latest) page.
2. Download the latest `Antilevity-v*.apk` file.
3. Open the APK on your Android 8.0+ device and allow installation from your browser or file manager if prompted.

> **Note:** Starting with **v0.3.0**, releases are signed with a persistent release key so future updates install smoothly in-place without losing your session. If you're coming from **v0.2.1 or older**, uninstall the old app once before installing v0.3.0.

## Troubleshooting

- **Page looks broken or won't load:** Make sure **Android System WebView** is updated from the Google Play Store. *(Android 8 and 9 stopped receiving Chrome/WebView updates at version 138, though the app still runs fine on them.)*
- **Google Sign-In won't work:** Google sometimes blocks sign-ins inside wrapper apps. If this happens on your device, please open an issue.

## App Details

| Property | Value |
| --- | --- |
| **App Name** | Antilevity |
| **Package ID** | `com.gabrieljamesbenedict.antilevity` |
| **Min SDK** | 26 (Android 8.0) |
| **Target / Compile SDK** | 35 (Android 15) |
| **Start URL** | `https://antigravity.google.com/remote` |
| **Stack** | Kotlin, AndroidX, `WebView`, Gradle (Kotlin DSL) |

## Building

### GitHub Actions (Recommended)

- Every push and pull request targeting `main` or `dev` builds a debug APK and uploads it as an Actions artifact (`Antilevity-debug-apk`).
- Pushing a version tag matching `v*` (e.g., `v0.2.0`) automatically builds the APK and publishes a GitHub Release with `Antilevity-v*.apk` attached.

### Local Build (Optional)

No Android Studio is required if you have JDK 21, Gradle, and the Android SDK command-line tools installed:

```powershell
use-java 21
gradle assembleDebug
```

## License

This project is licensed under the [MIT License](LICENSE.md).
