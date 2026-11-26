# Sinners Music

A dark, Y2K liquid-glass Android music player with a metallic ghost identity. The starter app plays audio files selected from the device using Android's system picker; it does not upload or stream the selected files.

## Build an APK

The **Sinners Music Android APK** workflow runs on pushes to `main` and can also be started with `workflow_dispatch`. On success, download the `sinners-music-apk` workflow artifact. It contains `app-debug.apk`, an installable debug build.

## Local build

With Java 17, Android SDK platform 35, and Gradle 8.9 installed:

```sh
gradle assembleDebug
```

The generated APK is at `app/build/outputs/apk/debug/app-debug.apk`.
