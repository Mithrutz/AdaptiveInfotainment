# Test Cases — Adaptive Infotainment

Manual test scenarios for validating the four user stories implemented in the Adaptive Infotainment AAOS project.

**Test environment:** Android Automotive OS Emulator `Automotive (1408p landscape) with Google Play`, Extended Controls, ADB.

---

## TC-01 — Adaptive Layout Based on Steering Position (US1)

| Field | Detail |
|---|---|
| **Signal** | `INFO_DRIVER_SEAT` |
| **Objective** | Verify the layout mirrors correctly based on driver seat position |
| **Preconditions** | App installed and running; `CAR_INFO` permission available |

**Test Steps**

1. Launch the app with the emulator's default configuration
2. Check Logcat for the line: `Driver seat property = ..., value = 1`
3. Observe the layout orientation on screen (main cards vs. alert zone)
4. Attempt to inject a different seat value via ADB:
   ```
   adb shell dumpsys car_service inject-vhal-event 357122314 4
   ```
5. Restart the app and re-check Logcat and layout orientation

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 2 | Logcat confirms `value = 1` (left-hand seat, default) | | |
| 3 | Main cards (Speed/Limit) appear on the left, alert zone on the right | | |
| 4–5 | Value remains `1` — `INFO_DRIVER_SEAT` has `ChangeMode: Static` and cannot be modified at runtime via injection | | |

**Pass criteria:** App correctly reads and applies the driver seat position at launch. Runtime injection limitation is a documented emulator/VHAL constraint, not an app defect — verified via code inspection of `applyAdaptiveLayout()`.

---

## TC-02 — Custom Speed Limit: Valid Input (US2)

| Field | Detail |
|---|---|
| **Objective** | Verify a valid custom speed limit can be set and persists |
| **Preconditions** | App running, default limit active (50 MPH) |

**Test Steps**

1. Tap **Set Custom Limit**
2. Enter `75` in the input field
3. Tap **Save**
4. Observe the Speed Limit card

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 4 | Card shows `75 MPH`, label shows `Custom` | | |

**Pass criteria:** Entered value is saved, displayed correctly, and labeled as "Custom".

---

## TC-03 — Custom Speed Limit: Reset to Default (US2)

| Field | Detail |
|---|---|
| **Objective** | Verify resetting clears the custom limit and restores the default |
| **Preconditions** | A custom limit is currently active (e.g. from TC-02) |

**Test Steps**

1. Tap **Set Custom Limit**
2. Tap **Reset to Default**
3. Observe the Speed Limit card

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 3 | Card shows `50 MPH`, label shows `Default` | | |

**Pass criteria:** Custom limit is cleared; card reflects the hardcoded default value and label.

---

## TC-04 — Custom Speed Limit: Boundary Values (US2)

| Field | Detail |
|---|---|
| **Objective** | Verify boundary handling for the custom limit input |

**Test Steps**

1. Tap **Set Custom Limit**, enter `0`, tap **Save** → observe result
2. Tap **Set Custom Limit**, enter `300`, tap **Save** → observe result
3. Tap **Set Custom Limit**, enter `301`, tap **Save** → observe result
4. Tap **Set Custom Limit**, enter `-5`, tap **Save** → observe result

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 1 | Value rejected (0 is below the valid threshold); card unchanged | | |
| 2 | Value accepted (300 is the valid upper boundary); card shows `300 MPH` | | |
| 3 | Value rejected (301 exceeds the upper boundary); card unchanged | | |
| 4 | Value rejected (negative values are invalid); card unchanged | | |

**Pass criteria:** Matches automated boundary tests in `SpeedLogicTest` (see `TEST_REPORT_SUMMARY.md`).

---

## TC-05 — Custom Speed Limit: Negative/Invalid Input (US2)

| Field | Detail |
|---|---|
| **Objective** | Verify invalid, non-numeric input is rejected without crashing |

**Test Steps**

1. Tap **Set Custom Limit**, enter `abc`, tap **Save**
2. Tap **Set Custom Limit**, leave the field empty, tap **Save**
3. Tap **Set Custom Limit**, enter `65mph`, tap **Save**

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 1–3 | App does not crash; input is rejected; previously active limit remains unchanged | | |

**Pass criteria:** No crash under any invalid input; card state is preserved.

---

## TC-06 — Speed Monitoring Below Limit (US3)

| Field | Detail |
|---|---|
| **Signal** | `PERF_VEHICLE_SPEED` |
| **Objective** | Verify the current speed is displayed correctly and no alert triggers below the limit |
| **Preconditions** | `CAR_SPEED` permission granted; active limit known (e.g. 65 MPH) |

**Test Steps**

1. Open **Extended Controls → Car → Car sensor data**
2. Set **Car speed** to a value below the active limit (e.g. 40 mph)
3. Observe the Current Speed card and alert zone

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 3 | Card shows `40`; text is white/default color; alert banner is invisible; no sound | | |

**Pass criteria:** Speed updates live; no false-positive alert below the limit.

---

## TC-07 — Overspeed Alert Trigger (US4)

| Field | Detail |
|---|---|
| **Objective** | Verify the overspeed alert triggers correctly when the limit is exceeded |
| **Preconditions** | Active limit known (e.g. 65 MPH) |

**Test Steps**

1. Set **Car speed** to a value above the active limit (e.g. 80 mph)
2. Observe the Current Speed card, alert banner, and audio

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 2 | Speed digit turns red; alert banner becomes visible (`⚠ OVERSPEED — SLOW DOWN`); a single alert tone plays | | |

**Pass criteria:** All three alert indicators (color, banner, sound) activate together on the transition into overspeed.

---

## TC-08 — Overspeed Alert Recovery (US3 + US4)

| Field | Detail |
|---|---|
| **Objective** | Verify the alert clears correctly when speed returns below the limit |
| **Preconditions** | Vehicle currently in an overspeed state (from TC-07) |

**Test Steps**

1. Set **Car speed** back to a value below the active limit
2. Observe the Current Speed card and alert banner

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 2 | Speed digit returns to white/default color; alert banner becomes invisible | | |

**Pass criteria:** Alert state clears fully and consistently when no longer overspeeding.

---

## TC-09 — Overspeed Alert Re-Trigger (US4)

| Field | Detail |
|---|---|
| **Objective** | Verify the alert (including sound) re-triggers on a second overspeed event, not just the first |

**Test Steps**

1. Set speed above the limit → confirm alert triggers (as in TC-07)
2. Set speed below the limit → confirm alert clears (as in TC-08)
3. Set speed above the limit again → observe alert and sound

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 3 | Banner and red color reappear; alert tone plays again (not suppressed from the first trigger) | | |

**Pass criteria:** Alert sound plays on every new transition into overspeed, not just once per app session.

---

## TC-10 — Boundary: Speed Exactly Equal to Limit (US3 + US4)

| Field | Detail |
|---|---|
| **Objective** | Verify no false alert triggers when speed exactly equals the limit |

**Test Steps**

1. Set the active limit to a known value (e.g. 65 MPH)
2. Set **Car speed** to exactly the same value (65 mph)
3. Observe the Current Speed card and alert zone

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 3 | No alert triggers — speed equal to the limit is not considered "over" the limit | | |

**Pass criteria:** Matches automated boundary test `isOverspeeding_speedEqualsLimit_returnsFalse` in `SpeedLogicTest`.

---

## Cross-cutting Test Cases

### TC-11 — App Survives Permission Loss After Reinstall

| Field | Detail |
|---|---|
| **Objective** | Verify the app doesn't crash if `CAR_SPEED` permission is reset after a reinstall |

**Test Steps**

1. Reinstall the app via **Run ▶️** in Android Studio
2. Launch without re-granting `CAR_SPEED`
3. Observe the Current Speed card and Logcat

| Step | Expected Result | Actual Result | Status |
|---|---|---|---|
| 3 | Card remains at its last/default value; app does not crash; Logcat shows a caught `SecurityException` | | |

**Pass criteria:** No crash; app remains usable until permission is re-granted.

---

## Test Execution Summary Template

| Test Case | User Story | Result | Notes |
|---|---|---|---|
| TC-01 Adaptive Layout | US1 | | |
| TC-02 Valid Custom Limit | US2 | | |
| TC-03 Reset to Default | US2 | | |
| TC-04 Boundary Values | US2 | | |
| TC-05 Invalid Input | US2 | | |
| TC-06 Speed Below Limit | US3 | | |
| TC-07 Overspeed Trigger | US4 | | |
| TC-08 Alert Recovery | US3/US4 | | |
| TC-09 Alert Re-Trigger | US4 | | |
| TC-10 Boundary: Speed = Limit | US3/US4 | | |
| TC-11 Permission Loss | Cross-cutting | | |
