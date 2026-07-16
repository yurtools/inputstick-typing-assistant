# Typing Assistant for InputStick — Architecture and Implementation

## Overview

Typing Assistant for InputStick is a single-activity Android application written in Kotlin. It accepts text from multiple entry points, lets the user review and edit it, normalizes it according to configurable rules, and forwards it to an InputStick USB receiver through the official InputStick Android broadcast API.

The design prioritizes:

- **Local-only processing** — no network, no analytics, no cloud.
- **Minimal permissions** — file shares use temporary URI permissions; no broad storage permission is requested.
- **Hardware isolation** — business logic is unit-testable without an InputStick device.
- **Official API compliance** — uses the latest official `InputStickBroadcast` helper from `inputstick/InputStickAPI-Android`.

## High-level component diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Android OS                                   │
│  PROCESS_TEXT │ ACTION_SEND │ ACTION_SEND_MULTIPLE │ LAUNCHER        │
└─────────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┴─────────────────────┐
        ▼                                               ▼
┌─────────────────────┐                     ┌─────────────────────┐
│  EditorMenuActivity │                     │  DirectSendActivity │
│  "Stick Edit"       │                     │  "Stick Type"     │
└──────────┬──────────┘                     └──────────┬──────────┘
           │                                            │
           ▼                                            ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         MainActivity                                 │
│  - Jetpack Compose + Material 3                                      │
│  - Top app bar, source/char-count header, scrollable editor          │
│  - Keyboard layout selector, Append Enter switch, status, send       │
│  - Observes MainViewModel state                                      │
└─────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         MainViewModel                                │
│  - Holds editor text, source, settings, status, error messages       │
│  - Loads intents, normalizes text, triggers transmission             │
└─────────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌───────────────┐   ┌─────────────────┐   ┌───────────────────┐
│ IntentParser  │   │  TextProcessor  │   │ SharedFileLoader  │
│               │   │                 │   │                   │
│ Maps intents  │   │ BOM / line ends │   │ Reads content URI │
│ to ContentResult│ │ tabs / trim     │   │ validates text    │
└───────────────┘   └─────────────────┘   └───────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                   InputStickTransmitter                              │
│  - Checks InputStickUtility support                                  │
│  - Calls InputStickBroadcast.type(...)                               │
│  - Optionally appends Enter keystroke                                │
└─────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│              InputStickUtility (official companion app)              │
│  - Bluetooth pairing/connection                                      │
│  - HID queue and transmission                                        │
└─────────────────────────────────────────────────────────────────────┘
```

## Key classes

### `MainActivity`
The launcher entry point. It sets up a Jetpack Compose `setContent` block, creates `MainViewModel`, and renders `MainScreen`. The screen is built with Material 3: a scrollable column containing the source/character-count header, an expanding multiline editor, a full-width keyboard-layout dropdown, an "Append Enter" switch row, a status row, and a full-width primary send button. Paste, Clear, and Settings are accessible from the top app bar.

### `MainViewModel`
Holds all UI state for `MainScreen` using Compose `mutableStateOf`. It loads external intents through `IntentParser`, applies `TextProcessor` normalization, updates `Settings`, and triggers `InputStickTransmitter`. Keeping state in the ViewModel lets the composables remain stateless and preview-friendly.

### `EditorMenuActivity`
A transparent forwarder registered for `PROCESS_TEXT` and `SEND` actions with the label "Edit in InputStick". It forwards the intent to `MainActivity` and finishes. It exists as a separate component so the editor menu can be toggled on/off without affecting the launcher icon.

### `DirectSendActivity`
A transparent activity registered for `PROCESS_TEXT` and `SEND` actions with the label "Send to InputStick". It parses the incoming text, normalizes it, and sends it through `InputStickTransmitter` without opening the editor. It can also be toggled on/off in Settings.

### `IntentParser`
A pure-ish helper that converts an incoming `Intent` into a `ContentResult`. It handles:
- `Intent.ACTION_PROCESS_TEXT` → selected text
- `Intent.ACTION_SEND` with `text/plain` → shared text
- `Intent.ACTION_SEND` with a stream URI → delegates to `SharedFileLoader`
- `Intent.ACTION_SEND_MULTIPLE` → explicit multiple-files error
- Unknown actions → empty manual-entry result

### `SharedFileLoader`
Reads a single shared file through the `ContentResolver`. It:
- Queries the display name for extension validation.
- Accepts text MIME types and generic types (`application/octet-stream`, `*/*`).
- Performs a bounded binary sniff on the first 4 KB.
- Decodes the content as UTF-8 and strips a leading BOM.
- Enforces the hard size limit before decoding.

### `TextProcessor`
Pure logic for text normalization and validation. It is fully unit-testable and runs on the JVM. Responsibilities include BOM removal, line-ending normalization, tab replacement, whitespace trimming, character counting, size checks, binary detection, MIME/extension validation, and UTF-8 decoding.

### `InputStickTransmitter`
Wraps the official `InputStickBroadcast` API. It checks that InputStickUtility is installed, requests a connection, sends the text with the selected layout, and optionally sends an Enter keystroke. It exposes a simple `Status` enum for UI feedback.

### `MenuComponentManager`
Uses `PackageManager.setComponentEnabledSetting()` to enable or disable `EditorMenuActivity` and `DirectSendActivity` based on user preferences. This is the only reliable way to remove manifest-registered text-selection/share entries from other apps' menus at runtime. `MainActivity` is always left enabled so the launcher icon remains available.

### `Settings`
Typed wrapper around `SharedPreferences`. It persists user choices and converts them into a `TextProcessingConfig` for `TextProcessor`.

### `SettingsActivity`
Hosts an AndroidX `PreferenceFragmentCompat` loaded from `res/xml/preferences.xml`.

## Data flow

1. An external intent creates either `EditorMenuActivity` (review, label "Stick Edit") or `DirectSendActivity` (immediate, label "Stick Type"). A launcher tap creates `MainActivity`.
2. For review workflows, `EditorMenuActivity` forwards the intent to `MainActivity`.
3. `MainActivity` passes the intent to `MainViewModel.loadIntent(...)`.
4. `MainViewModel` asks `IntentParser` for a `ContentResult`; `IntentParser` either returns text directly or asks `SharedFileLoader` to read a URI.
5. `MainViewModel` applies `TextProcessor` normalization and exposes the result as immutable Compose state.
6. `MainScreen` observes the state and renders the source indicator, character count, editor content, and controls.
7. The user edits text, selects a layout, toggles "Append Enter", and taps **Send**.
8. `MainViewModel` validates the text, shows a large-content warning when appropriate, and calls `InputStickTransmitter.send(...)`.
9. `DirectSendActivity` creates its own `MainViewModel` instance, performs the same validation, and sends immediately, showing a toast for the result.
10. `InputStickTransmitter` reports status changes through its callback; errors show a dialog in the UI or a toast in direct-send mode.

## InputStick integration

The app uses the official broadcast helper (`com.inputstick.api.broadcast.InputStickBroadcast`) rather than a direct Bluetooth connection. This is the officially recommended path for simple typing use cases:

```kotlin
InputStickBroadcast.type(context, text, layoutCode)
```

Benefits:
- No Bluetooth permissions in the typing app.
- No device discovery, pairing, or connection management code.
- InputStickUtility handles firmware differences and user preferences.

Limitations:
- The app cannot observe connection progress in detail.
- Timing and typing speed are controlled by InputStickUtility user settings.
- Cancellation of already-buffered keystrokes is not guaranteed.

The exact API source is recorded in `vendor/inputstick-api/` at commit `6f2056b`.

## Security and privacy

- All text processing happens on the device.
- No analytics, advertising, or cloud SDKs are included.
- No text content is logged to Logcat or crash reports.
- Shared files are read through the temporary URI permission granted by the sender; the app does not request `READ_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_FILES`.
- Transient content is not retained after the workflow finishes.

## Testing strategy

Automated JVM unit tests cover all non-hardware behavior:

- `TextProcessorTest` — BOM removal, line endings, tab handling, whitespace, validation, size limits, binary detection, extension/MIME validation.
- `IntentParserTest` — selected text, shared text, shared file delegation, multiple-file rejection, unknown intents.
- `SettingsTest` — default values, read/write persistence, config mapping.

Hardware-specific behavior (`InputStickTransmitter`) is isolated behind the broadcast API and requires manual acceptance testing with a physical InputStick receiver and InputStickUtility.

## Build structure

```
InputStickMenu/
├── app/                      # Main Android application
│   ├── build.gradle.kts
│   ├── src/main/             # Kotlin sources, resources, manifest
│   │   └── java/com/inputstick/menu/
│   │       └── ui/           # Compose screens and theme
│   └── src/test/             # JVM unit tests
├── inputstickapi/            # Gradle wrapper module for the official API
│   ├── build.gradle.kts      # Points sourceSets to vendor/inputstick-api/InputStickAPI
│   └── src/main/AndroidManifest.xml
├── vendor/inputstick-api/    # Official InputStick API clone (commit 6f2056b)
├── docs/                     # Requirements and architecture docs
├── licenses/                 # Third-party licenses
├── README.md
├── PRIVACY.md
└── LICENSE
```

## Technology choices

- **Language:** Kotlin 2.0
- **UI framework:** Jetpack Compose with Material 3
- **Build system:** Gradle 8.9 with Android Gradle Plugin 8.7 and Compose Compiler 2.0
- **Target/min SDK:** compileSdk 35, targetSdk 35, minSdk 24
- **Preferences:** AndroidX Preference library
- **Testing:** JUnit 4, Google Truth, Robolectric

## Deviations and open items

1. **No Android SDK in the generation environment.** The project structure and source are complete, but the APK could not be built or installed here. Building requires a machine with the Android SDK.
2. **No hardware acceptance testing.** Criteria that require a physical InputStick receiver could not be verified in this environment.
3. **Typing speed/delay is not configurable.** The broadcast API delegates timing to InputStickUtility, so the app does not expose a delay setting that it cannot reliably enforce.
4. **Unicode warnings are limited.** The official broadcast API does not provide a practical way to enumerate untypeable characters, so the limitation is documented rather than warned per-character.
