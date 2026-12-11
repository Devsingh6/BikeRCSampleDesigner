# Build the BikeRC APK without a computer (using GitHub Actions)

This source package includes a GitHub Actions workflow that builds a debug APK in GitHub's cloud.

## Steps
1. Sign in to GitHub in your phone browser and create a new empty repository.
2. Upload the contents of this project folder to the repository (including the hidden `.github/workflows/android.yml` file).
3. Open the repository's **Actions** tab.
4. Select **Build BikeRC Android APK** and tap **Run workflow** (or wait for the first push build).
5. When the run finishes successfully, open that run and find **Artifacts**.
6. Download `BikeRC-debug-apk`, extract it on your phone, and tap `app-debug.apk` to install.
7. If Android asks, allow your browser or Files app to install unknown apps, then install.

## Build configuration
- Java 17
- Gradle 8.9
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21

## Safety / scope
This app is a visual sample-card designer only. It does not create a government-issued RC, official QR code, seal, security feature, or proof of registration. Use dummy sample data only.
