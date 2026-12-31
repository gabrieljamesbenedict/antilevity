# Antilevity

A minimal Kotlin Android `WebView` wrapper for `https://antigravity.google.com/remote`, targeting **Android 12 (API 31)+**.

Built without Android Studio, Node.js, or Capacitor — APKs are compiled via GitHub Actions.

## Details

- **Package ID:** `com.gabrieljamesbenedict.antilevity`
- **Min SDK:** 31 (Android 12)
- **Target / Compile SDK:** 35
- **Start URL:** `https://antigravity.google.com/remote`

## Getting the APK

1. Push this repo to GitHub (or run the **Build APK** workflow manually from the **Actions** tab).
2. Open the completed workflow run and download the `Antilevity-debug-apk` artifact.
3. Extract `app-debug.apk` and sideload it onto your Android phone.

## Features

- Full-screen hardware-accelerated `WebView` with edge-to-edge inset handling
- Persistent cookies (`CookieManager`) and DOM storage
- In-app navigation for `antigravity.google.com` and Google auth domains; external links open in the default browser
- File upload support (`onShowFileChooser`)
- System back button navigates WebView history before exiting
- Thin top loading progress bar
- State preserved across orientation and configuration changes

## Local Build (Optional)

If you ever install Gradle and the Android SDK locally:

```powershell
use-java 21
gradle assembleDebug
```
