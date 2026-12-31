# Glass Launcher

A Liquid Glass style Android launcher (Kotlin, Jetpack Compose, minSdk 26, targetSdk 35).

## Build and install

1. Unzip, then open the `GlassLauncher` folder in Android Studio. Let Gradle sync (needs internet)
   and accept any prompt to install Android SDK 35. If offered an AGP upgrade, decline it for now.
2. Build the APK: **Build > Build APK(s)**, or `./gradlew assembleDebug`
   (`gradlew.bat assembleDebug` on Windows). Output: `app/build/outputs/apk/debug/app-debug.apk`.
3. Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk` (or copy the APK to the phone
   and open it). Then press Home and pick **Glass Launcher > Always**.

No computer: push the folder to a GitHub repository. The included workflow builds the APK;
download it from the run's Artifacts.

For judging smoothness use the release build (`./gradlew assembleRelease`); debug builds of Compose
are noticeably slower.

## Gestures

- Swipe down on a home page: Control Center (swipe up, tap outside or Back to close)
- Long-press an icon: jiggle mode, then drag to reorder or swap with the dock
- Hold a dragged icon at a screen edge: change page
- Swipe past the last page: App Library

## Android limits

- Apps cannot switch Wi-Fi or Bluetooth directly, so those tiles open system screens.
- System-wide brightness needs the "Modify system settings" permission.
- The glass is layered gradients, not a live blur.
- Work-profile apps are not listed.
