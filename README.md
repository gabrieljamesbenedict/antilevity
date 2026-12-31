# Antilevity

[![Build APK](https://github.com/gabrieljamesbenedict/antilevity/actions/workflows/build-apk.yml/badge.svg)](https://github.com/gabrieljamesbenedict/antilevity/actions/workflows/build-apk.yml)
[![Latest Release](https://img.shields.io/github/v/release/gabrieljamesbenedict/antilevity)](https://github.com/gabrieljamesbenedict/antilevity/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE.md)
[![Android 12+](https://img.shields.io/badge/Android-12%2B%20(API%2031)-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions/12)

A lightweight, pure Kotlin Android `WebView` wrapper for [Google Antigravity Remote](https://antigravity.google.com/remote), built for devices running **Android 12 (API 31)+**.

> **Disclaimer:** Antilevity is an unofficial wrapper created for personal compatibility with older Android versions (such as Android 12/13) and is not affiliated with or endorsed by Google.

## Why?

When an official mobile app raises its minimum Android version beyond what a device still receives updates for, Antilevity provides a minimal, standalone APK that wraps the web app directly using Android's up-to-date System WebView—without extra frameworks, bloat, or bundled JS runtimes.

## Features

- Full-screen, hardware-accelerated `WebView` loading `https://antigravity.google.com/remote`
- Edge-to-edge system bar inset handling with light and dark theme support
- Persistent cookies (`CookieManager`) and DOM storage so sessions stay signed in
- In-app navigation for `antigravity.google.com` and Google auth domains; external links open in your default browser
- System back button navigates WebView history before exiting the app
- File upload support (`onShowFileChooser`)
- Thin top loading progress bar
- State preserved across screen rotation and configuration changes

## Download & Install

1. Go to the [Releases](https://github.com/gabrieljamesbenedict/antilevity/releases/latest) page.
2. Download the latest `Antilevity-v*.apk` file.
3. Open the APK on your Android 12+ device and allow installation from your browser/file manager if prompted.

> **Note:** Release APKs are currently debug-signed builds compiled automatically by GitHub Actions. If you reinstall a differently signed build later, uninstall the previous version first.

## App Details

| Property | Value |
| --- | --- |
| **App Name** | Antilevity |
| **Package ID** | `com.gabrieljamesbenedict.antilevity` |
| **Min SDK** | 31 (Android 12) |
| **Target / Compile SDK** | 35 (Android 15) |
| **Start URL** | `https://antigravity.google.com/remote` |
| **Stack** | Kotlin, AndroidX, `WebView`, Gradle (Kotlin DSL) |

## Building

### GitHub Actions (Recommended)

- Every push and pull request targeting `main` or `dev` builds a debug APK and uploads it as an Actions artifact (`Antilevity-debug-apk`).
- Pushing a version tag matching `v*` (e.g., `v0.1.0`) automatically builds the APK and publishes a GitHub Release with `Antilevity-v*.apk` attached.

### Local Build (Optional)

No Android Studio is required if you have JDK 21, Gradle, and the Android SDK command-line tools installed:

```powershell
use-java 21
gradle assembleDebug
```

## Troubleshooting

- **Rendering issues:** Make sure **Android System WebView** is updated from the Google Play Store.
- **Google Sign-In blocked (`disallowed_useragent`):** Some Google OAuth flows restrict embedded WebViews. If you encounter this on your device, please open an issue.

## License

This project is licensed under the [MIT License](LICENSE.md).
