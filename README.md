# KalTracker

<div align="center">
  <img height="150px" width="150px" src="https://github.com/ivoxavier/kaltracker/blob/master/ubuntu_touch/assets/logo.svg" />

  <h3>Track your calories, simply.</h3>

  <p>
    KalTracker is an open-source calorie tracking app that helps
    you monitor your food intake. It supports barcode scanning
    and uses the OpenFoodFacts API.
  </p>
</div>

---

## Getting Started

### Clone the repository

```bash
gh repo clone ivoxavier/kaltracker
cd kaltracker
```

---

## Building

KalTracker is organized into two platform directories:

- `ubuntu_touch/` — Ubuntu Touch app (QML/C++, built with Clickable)
- `android/` — Android app (Kotlin & Jetpack Compose, built with Gradle)

### Ubuntu Touch

**Prerequisites:** [Clickable](https://clickable-ut.dev/) 8 or newer.

Move into the Ubuntu Touch directory before running Clickable commands:

```bash
cd ubuntu_touch
```

#### Build the `.click` package

```bash
clickable build
```

#### Build and install on a connected device

```bash
clickable
```

#### Debug in Desktop Mode

```bash
clickable desktop --gdb
```

#### Run in Desktop Mode with Dark Mode

```bash
clickable desktop --dark-mode
```

#### Run in a specific language

```bash
clickable desktop --lang pt_PT
```

#### Open the IDE

```bash
clickable ide
```

---

### Android (Gradle CLI)

**Prerequisites:**

- **Android SDK** (`compileSdk 36`, `targetSdk 36`, `minSdk 26`)
- **JDK 17+** (Gradle daemon toolchain uses JVM 21, configured in `android/gradle/gradle-daemon-jvm.properties`)

#### 1. Configure the Android SDK location

Either set the `ANDROID_HOME` environment variable:

```bash
# macOS
export ANDROID_HOME="$HOME/Library/Android/sdk"

# Linux
export ANDROID_HOME="$HOME/Android/Sdk"
```

Or create `android/local.properties` with your SDK path:

```properties
sdk.dir=/path/to/your/Android/sdk
```

> **Note:** On Linux/macOS, ensure the Gradle wrapper is executable (`chmod +x android/gradlew`). On Windows, replace `./gradlew` with `gradlew.bat`.

#### 2. Build commands

Move into the Android directory:

```bash
cd android
```

- **Build Debug APK** (`app/build/outputs/apk/debug/app-debug.apk`):

  ```bash
  ./gradlew assembleDebug
  ```

- **Build and install Debug APK on a connected device/emulator (via ADB):**

  ```bash
  ./gradlew installDebug
  ```

- **Build Release APK** (`app/build/outputs/apk/release/`):

  ```bash
  ./gradlew assembleRelease
  ```

- **Build Release Android App Bundle (`.aab`)** (`app/build/outputs/bundle/release/`):

  ```bash
  ./gradlew bundleRelease
  ```

- **Quick Kotlin compilation check (without packaging an APK):**

  ```bash
  ./gradlew compileDebugKotlin
  ```

- **Clean build outputs:**

  ```bash
  ./gradlew clean
  ```

#### Useful Gradle CLI notes

- You can also run Gradle directly from the repository root using `-p android` and an inline `ANDROID_HOME`:

  ```bash
  ANDROID_HOME="$HOME/Library/Android/sdk" ./android/gradlew -p android assembleDebug
  ```

- The app version (`versionName` and `versionCode`) is automatically derived from the latest Git tag (defaulting to `1.15.0` if unavailable).
- `assembleRelease` produces an unsigned APK unless a signing configuration is provided in `android/app/build.gradle.kts`.

---

## Contributors

Thanks to everyone who has contributed to KalTracker!

<a href="https://github.com/ivoxavier/kaltracker/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=ivoxavier/kaltracker" />
</a>

---

## License

Copyright © 2022–2023 Ivo Xavier

This project is licensed under the GNU GPL v3.

- `kaltracker/qzxing` is licensed under the Apache License 2.0.
- `kaltracker/js/jsonpath.js` is licensed under the MIT License.

---

<div align="center">
  Made with ❤️ by the KalTracker contributors.
</div>
