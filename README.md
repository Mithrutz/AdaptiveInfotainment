# Adaptive Infotainment

An Android Automotive OS (AAOS) application featuring **adaptive layout** and **driver-assistance functionality**, built around four user stories: adaptive UI based on steering position, custom speed limit configuration, live speed monitoring, and overspeed alerting.

![Platform](https://img.shields.io/badge/platform-Android%20Automotive%20OS-orange)
![Language](https://img.shields.io/badge/language-Kotlin-blue)
![Min SDK](https://img.shields.io/badge/minSdk-29-green)
![Tests](https://img.shields.io/badge/tests-28%20passing-brightgreen)

---

## 📋 User Stories

| ID | Story |
|---|---|
| **US1** | As a driver, I want the infotainment layout to automatically adjust based on my steering position, so that the interface remains convenient and safe to interact with while driving. |
| **US2** | As a driver, I want the ability to set a custom speed limit for my drive, so that I can personalize the speed limit threshold based on my preferences or specific driving conditions. |
| **US3** | As a driver, I want the system to compare my vehicle's speed with the correct speed limit — using the custom speed limit if one is set, otherwise the default — so that I can remain aware of whether I am driving within configured limits. |
| **US4** | As a driver, I want to receive a warning when my vehicle speed exceeds the allowed speed limit, so that I can immediately slow down and avoid potential risks or violations. |

---

## 🚗 Feature Summary

| Feature | Signal / Mechanism | Status |
|---|---|---|
| Adaptive layout (US1) | `INFO_DRIVER_SEAT` (VHAL, static property) | ✅ Implemented — layout mirrors LTR/RTL based on seat position |
| Custom speed limit (US2) | `SharedPreferences` | ✅ Implemented — set, persist, and reset to default |
| Speed monitoring (US3) | `PERF_VEHICLE_SPEED` (VHAL, live) | ✅ Implemented — live comparison against active limit |
| Overspeed alert (US4) | Derived from US3 comparison | ✅ Implemented — visual banner + color change + audio beep |

---

## 🏗️ Architecture

```
MainActivity.kt            → UI, dialog handling, adaptive layout application
CarSignalRepository.kt     → Car API connection, live Speed signal, static Driver Seat read
SpeedLimitPreferences.kt   → Persistent storage for the custom speed limit (US2)
SpeedLogic.kt              → Pure business logic (input validation, overspeed detection) — unit-testable
activity_main.xml          → Horizontal layout: main cards (Speed/Limit) + alert zone
dialog_speed_limit.xml     → Custom limit input dialog
```

### Data flow

1. `MainActivity` creates a `CarSignalRepository` and calls `connect()`
2. `Car.createCar()` initializes the connection to the system `car_service`
3. On `ready = true`:
   - `INFO_DRIVER_SEAT` is read once (static property) to determine steering side
   - A `CarPropertyEventCallback` is registered for `PERF_VEHICLE_SPEED` (live updates)
4. On every speed change, the value is converted to mph and compared against the active limit (`SpeedLimitPreferences.getActiveLimit()`)
5. `MainActivity.render()` updates the UI: current speed, overspeed banner visibility, text color, and triggers a single alert tone on the transition into an overspeed state

---

## 🔧 Technical Requirements

- **Android Studio** (recent version, with Automotive support)
- **minSdk 29** (Android 10)
- **compileSdk 37**
- **Android Automotive emulator**: `Automotive (1408p landscape) with Google Play`
- `android.car.jar` extracted from the local SDK (`platforms/android-XX/optional/`), placed in `app/libs/`

---

## 🔐 Required Permissions

```xml
<uses-permission android:name="android.car.permission.CAR_SPEED" />
<uses-permission android:name="android.car.permission.CAR_INFO" />
```

`CAR_SPEED` requires manual runtime granting via ADB (declaring it in the Manifest is not sufficient):

```bash
adb shell pm grant --user 10 com.example.adaptiveinfotainment android.car.permission.CAR_SPEED
adb shell am force-stop com.example.adaptiveinfotainment
adb shell am start -n com.example.adaptiveinfotainment/.MainActivity
```

> Check the active user ID with `adb shell pm list users` — on multi-user AAOS emulators, the app typically runs under a user other than `0`.

`CAR_INFO` was found to be granted automatically on this emulator configuration (`normal`-level protection), requiring no manual `pm grant` step.

---

## ▶️ Running on the Emulator

1. Create/select an Automotive AVD: `Automotive (1408p landscape) with Google Play`
2. Run the app from Android Studio (**Run ▶️**)
3. Grant `CAR_SPEED` manually (see above)
4. Test the features:
   - **US1**: Layout renders mirrored/standard based on the emulator's default `INFO_DRIVER_SEAT` value (left-hand drive by default)
   - **US2**: Tap "Set Custom Limit" → enter a value → Save / Reset to Default
   - **US3 & US4**: Change **Car speed** in Extended Controls → observe live speed updates and the overspeed banner/beep when exceeding the active limit

---

## 🧪 Testing

This project uses three layers of automated testing:

| Layer | Tool | Location | Tests |
|---|---|---|---|
| Unit tests | JUnit (local JVM) | `src/test` | 23 — Boundary Value Analysis, Equivalence Classes, Negative Testing |
| UI tests | Espresso | `src/androidTest` | 4 — view rendering, button interaction, dialog flow |
| System-level UI tests | UI Automator | `src/androidTest` | 1 — app launch and system-level UI discovery |

**Total: 28 tests, 100% passing.**

See [`TEST_CASES.md`](./TEST_CASES.md) for manual test scenarios and [`TEST_REPORT_SUMMARY.md`](./TEST_REPORT_SUMMARY.md) for the consolidated automated test report.

Run tests locally:

```bash
./gradlew testDebugUnitTest          # unit tests, no emulator needed
./gradlew connectedDebugAndroidTest  # Espresso + UI Automator, requires running emulator
```

---

## 🐛 Issues Encountered and Resolved

| Issue | Cause | Solution |
|---|---|---|
| `SecurityException: Do not have read permissions [PERF_VEHICLE_SPEED]` | `CAR_SPEED` is a `dangerous`-level permission, not auto-granted | Granted manually via `adb shell pm grant --user <id>` |
| Permission reset after reinstalling via Run ▶️ | Reinstalling the APK can reset manually granted runtime permissions | Re-grant `CAR_SPEED` after each fresh install |
| App running (confirmed via Logcat) but not visible on screen | Activity was resolved to a display ID not matching the visible emulator window (multi-display AAOS quirk) | Resolved by performing **Wipe Data** on the AVD, which reset the corrupted task/display state |
| `INFO_DRIVER_SEAT` value could not be changed via `inject-vhal-event` | Property has `ChangeMode: Static` — VHAL does not apply runtime injection to static properties by design | Documented as an emulator limitation; code correctness verified via Logcat (`value = 1`) and static code inspection of the layout-mirroring logic |
| Combined Gradle test report (`TestReport` task) returned empty for instrumented tests | Instrumented test results on this AGP version are stored as Protocol Buffer (`.pb`)/log files, not JUnit XML, which the `TestReport` task cannot parse | Abandoned automatic merging; created a manual consolidated summary (`TEST_REPORT_SUMMARY.md`) from both native HTML reports |

---

## 📱 Screenshots

*(add emulator screenshots here — main dashboard, custom limit dialog, overspeed alert state)*

---

## 👤 Author

Individual project — AAOS driver-assistance capstone, built in Kotlin for Android Automotive OS.
