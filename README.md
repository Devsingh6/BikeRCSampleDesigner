# Bike RC Sample Designer (Android)

A lightweight, offline Android Studio project for creating **non-official SAMPLE / NOT VALID** motorcycle card mockups.

## Included
- Front and back preview
- Editable bike details
- Front PNG export
- Back PNG export
- Two-page PDF export (front and back)
- Offline operation; no account, network, or backend required
- Masked example chassis/engine values and a decorative, non-scannable QR placeholder

## Build the APK
This environment does not have the Android SDK or Gradle installed, so an APK could not be compiled here. To build it:
1. Install Android Studio (with Android SDK Platform 35).
2. Open this folder as an existing Android Studio project.
3. Allow Gradle sync to download the Android Gradle Plugin and Kotlin plugin.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compileSdk 35, and minSdk 26.

## Important
This is only a visual sample-card designer. It does not generate or reproduce a government-issued Registration Certificate, official QR code, seal, security feature, or proof of registration. Do not use real personal or vehicle identifiers in sample exports.
