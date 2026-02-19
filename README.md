# Android Assessment — Kotlin + Jetpack Compose

## Project Structure

```
AndroidAssessment/
├── build.gradle.kts
├── settings.gradle.kts
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   └── kotlin/com/assessment/app/
        │       ├── MainActivity.kt              # Single-activity host + NavHost
        │       ├── Screen.kt                    # Sealed class for nav routes
        │       ├── ui/
        │       │   ├── theme/Theme.kt           # Material3 theme
        │       │   └── screens/
        │       │       ├── LoginScreen.kt       # Page 1
        │       │       ├── TextCheckScreen.kt   # Page 2
        │       │       └── PinScreen.kt         # Page 3
        └── androidTest/
            └── kotlin/com/assessment/app/
                └── AppFlowTest.kt               # Instrumentation APK
```

---

## App Pages

### Page 1 — Login (`LoginScreen`)
- `OutlinedTextField` with `PasswordVisualTransformation` (testTag: `password_field`)
- `Button` — Login (testTag: `login_button`)
- Inline error `Text` on validation failure (testTag: `error_text`)
- Valid password: **`Test@2026`**

### Page 2 — Text Check (`TextCheckScreen`)
- `Text` displaying **"test text 1"** (testTag: `content_text`)
- **"Test text"** `Button` → navigates to PIN page (testTag: `btn_test_text`)
- **"Not test text"** `OutlinedButton` → calls `finishAffinity()` (testTag: `btn_not_test_text`)

### Page 3 — PIN Input (`PinScreen`)
- `OutlinedTextField` with `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)`
- This triggers the **system numeric numpad** on all devices
- Digits only, max 6 characters enforced in `onValueChange` (testTag: `pin_field`)

---

## Key Compose Patterns Used

| Pattern | Where |
|---|---|
| `remember { mutableStateOf(...) }` | State management in Login + Pin screens |
| `KeyboardType.Password` / `.NumberPassword` | Correct IME keyboard type per field |
| `PasswordVisualTransformation()` | Masks characters with bullets |
| `Modifier.testTag(...)` | Exposes nodes to UiAutomator2 via accessibility layer |
| `NavHost` + `composable(route)` | Navigation between screens |
| Sealed class `Screen` | Type-safe navigation routes |

---

## How testTag Works with UiAutomator2

Compose's `Modifier.testTag("foo")` sets a **semantic property** on the node. UiAutomator2 reads this through the accessibility layer as the node's **resource-name**:

```kotlin
// In the app (Compose):
Modifier.testTag("password_field")

// In the test (UiAutomator2):
device.findObject(By.res("com.assessment.app", "password_field"))
```

This is why no XML view IDs are needed — testTags serve the same purpose in Compose.

---

## Build & Run

### Prerequisites
- Android Studio Iguana / Hedgehog (2023.1+)
- Kotlin 1.9.x
- Connected device or emulator (API 24+)

### Build
```bash
cd AndroidAssessment
./gradlew assembleDebug
```

### Install
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Run Instrumentation Tests
```bash
# Build + install both APKs + run tests in one command:
./gradlew connectedAndroidTest

# Or manually:
./gradlew assembleAndroidTest
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w \
  -e class com.assessment.app.AppFlowTest \
  com.assessment.app.test/androidx.test.runner.AndroidJUnitRunner
```

---

## What the Instrumentation Test Does

1. **Presses Home** — clean starting state
2. **Launches app** via `PackageManager.getLaunchIntentForPackage()`
3. **Login**: finds `password_field` → sets text `"Test@2026"` → clicks `login_button`
4. **Text Check**: reads `content_text` node text
   - equals `"test text 1"` → clicks `btn_test_text`
   - doesn't match → clicks `btn_not_test_text` and returns
5. **PIN**: finds `pin_field` → clicks to focus → sets text `"8526"` → dismisses keyboard

---

## ADB Reference for PIN Input
```bash
# Equivalent adb commands for entering PIN "8526":
adb shell input text "8526"
# or via individual key events:
adb shell input keyevent 15   # 8
adb shell input keyevent 12   # 5
adb shell input keyevent 9    # 2
adb shell input keyevent 13   # 6
```
