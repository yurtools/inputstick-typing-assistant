# InputStick Android Typing Assistant — Product Requirements

**Document type:** Codex implementation task / product requirements  
**Date:** 2026-07-14  
**Provisional app name:** InputStick Typing Assistant

## 1. Objective

Create an Android application that makes it easy to type text into another computer or USB host through an InputStick receiver.

The primary workflows are:

1. Select text in an Android application and choose **Send to InputStick** from the text-selection menu.
2. Share plain text from another Android application to **Send to InputStick**.
3. Share a text file from a file manager and type its contents through InputStick.
4. Open the app, type, paste, or dictate text, review it, and send it through InputStick.
5. Use an installed Android voice-input keyboard, including a Whisper-based keyboard, to dictate into the app.

The app is a text-entry and forwarding tool. It must not attempt to transfer files or modify the clipboard on the target computer. InputStick operates as a USB HID keyboard and types characters as simulated keystrokes.

---

## 2. Required InputStick dependency

The application must use the **official InputStick Android API** published by the InputStick vendor.

### Official sources

- Official Android API repository:  
  https://github.com/inputstick/InputStickAPI-Android

- Official InputStick GitHub organization:  
  https://github.com/inputstick

- Official InputStick API page:  
  https://www.inputstick.com/inputstick-api/

- Official InputStickUtility information:  
  https://www.inputstick.com/inputstickutility-android/

- Official downloads, including InputStickUtility APK:  
  https://www.inputstick.com/download/

### API acquisition requirements

The official Android API repository is the authoritative source. It contains:

- `InputStickAPI`
- `BroadcastDemo`
- `APIDemo`
- `com.inputstick.api.broadcast.InputStickBroadcast`
- Full InputStick connection and HID APIs

At the time this document was prepared, the official repository did not publish a Maven Central or Google Maven dependency. The agent must obtain the API from the official repository and integrate the latest official version into the Android project.

The agent must:

1. Use the latest compatible API source from the official `inputstick/InputStickAPI-Android` repository.
2. Review both `BroadcastDemo` and `APIDemo` before implementing the integration.
3. Avoid unofficial forks unless the official source is demonstrably incompatible and the deviation is documented.
4. Record the exact official commit used by the project.
5. Include attribution and the API's applicable license information in the project documentation.
6. Verify the current InputStick API and InputStickUtility compatibility requirements at implementation time.

The official API documentation recommends `InputStickBroadcast` as the simplest way to send text through InputStickUtility. The official example is equivalent to:

```java
InputStickBroadcast.type(context, "text to type", "en-US");
```

This example identifies the intended API but does not require the project to use a particular internal architecture. The agent may use the broadcast API or the fuller API, provided all requirements in this document are satisfied.

### InputStickUtility requirement

The initial release may depend on the official **InputStickUtility** Android application to manage:

- Device discovery and pairing
- Bluetooth connection
- InputStick device type
- Authentication and password protection
- Connection configuration

The application must detect when InputStickUtility is absent or incompatible and provide a clear, actionable message.

As of 2026-07-14, the official download page lists InputStickUtility **v2.12** as the recommended Android version. The agent must verify the current recommended version before finalizing the release rather than hard-coding this version as a permanent requirement.

---

## 3. Product scope

### 3.1 In scope for the initial release

- Android selected-text action
- Android share target for plain text
- Android share target for text files
- Manual text composition and editing
- Clipboard paste
- Dictation through any installed Android input method
- Compatibility with Whisper-based Android keyboards
- Keyboard-layout selection
- Optional Enter after sent text
- Basic text normalization
- Large-content warning
- Clear InputStick connection and transmission status
- Safe handling of malformed intents and unreadable files
- Local-only processing

### 3.2 Out of scope for the initial release

- Built-in Whisper model or direct speech-to-text service integration
- Cloud storage or synchronization
- Target-computer clipboard access
- File transfer to the target computer
- Remote screen viewing
- Mouse control
- General-purpose macro editor
- Password-manager functionality
- Background monitoring of the clipboard
- Automatic capture of text without an explicit user action
- Support for binary documents such as PDF, DOCX, images, archives, or executables
- Publishing to an app store unless separately requested

---

## 4. User workflows

## 4.1 Send selected text

The user must be able to:

1. Select text in a compatible Android application.
2. Open the standard Android text-selection menu.
3. Choose **Send to InputStick**.
4. Review or edit the selected text.
5. Send it through InputStick.

A setting may allow selected text to be sent immediately, but the default behavior should be review before sending.

The application must not replace or modify the selected text in the source application.

The feature is expected to work through Android's standard text-processing action. Some applications use custom selection menus and may not expose third-party actions. This platform limitation must be documented.

## 4.2 Share plain text

The user must be able to share plain text from another Android application and choose **Send to InputStick**.

The app must:

- Accept the shared text.
- Show it in the same editor used by other workflows.
- Allow review and editing.
- Send the final text through InputStick.

A setting may allow immediate sending of shared text, but review before sending should be the default.

## 4.3 Share a text file

The user must be able to select a text file in a compatible Android file manager and use:

**Share → Send to InputStick**

The app must read the content supplied by the file manager and show it in the editor before transmission.

At minimum, the app should recognize common text content and extensions, including:

- `.txt`
- `.md`
- `.csv`
- `.json`
- `.xml`
- `.yaml`
- `.yml`
- `.properties`
- `.java`
- `.kt`
- `.py`
- `.js`
- `.ts`
- `.sh`
- `.sql`
- `.log`

File handling must be based on the content URI and access granted by the sending application. The app must not request unrestricted access to device storage.

The app must not rely only on the MIME type supplied by the file manager. Some file managers share valid text files as `application/octet-stream` or another generic type. When the MIME type is missing or generic, the app must use the display name, extension, size, and a bounded content inspection to decide whether the file is acceptable text.

The initial release is required to process one shared file at a time. If Android supplies multiple files, the app must reject the operation safely with a clear message rather than silently choosing one.

The app must reject content that appears binary or cannot be decoded safely as text.

UTF-8 is the default expected encoding. UTF-8 files with a byte-order mark must be accepted. Other encodings may be supported, but are not required for the initial release.

## 4.4 Compose, paste, or dictate text

When opened directly, the app must provide a multiline text editor.

The user must be able to:

- Type using the Android keyboard.
- Paste from the Android clipboard.
- Edit the text before sending.
- Clear the editor.
- Dictate through the voice-input function of the active Android keyboard.
- Use a third-party Whisper-based keyboard as the active input method.
- Send the final text through InputStick.

The application must use a standard editable Android text field that works correctly with third-party input methods. It must not require a specific Whisper application.

## 4.5 Send text

Before sending, the user must be able to see:

- The text to be sent
- Character count
- Selected keyboard layout
- Whether an Enter key will be appended
- Any warning that applies to the text length or unsupported characters

During transmission, the user must see an understandable status such as:

- Preparing
- Connecting
- Sending
- Sent
- Failed

If the API exposes meaningful cancellation, the app should provide a Cancel action. If already-buffered HID keystrokes cannot be recalled, the UI and documentation must not imply that cancellation can undo them.

---

## 5. Functional requirements

### FR-1: Selected-text integration

The application must register as an Android text-processing action with the visible label:

**Send to InputStick**

It must accept non-empty plain text selected in another application.

### FR-2: Shared-text integration

The application must register as an Android share destination for plain text and accept text supplied by another application.

### FR-3: Shared-file integration

The application must register as an Android share destination for supported text files and read the file from the URI provided by the sender. It must tolerate missing or generic MIME types when the filename and bounded content inspection indicate that the file is valid text. The initial release must handle one file per operation and fail clearly when multiple files are supplied.

### FR-4: Unified editor

Selected text, shared text, shared file content, clipboard content, manually typed text, and dictated text must all open in the same editing and sending workflow.

### FR-5: InputStick transmission

The application must transmit the final text using the official InputStick Android API and an InputStick receiver.

### FR-6: InputStickUtility compatibility

When the chosen official API integration requires InputStickUtility, the app must:

- Detect whether it is installed.
- Detect or report an incompatible version when possible.
- Explain where the user can obtain it.
- Avoid crashing when it is unavailable.

### FR-7: Keyboard layout

The user must be able to choose the InputStick keyboard layout used for transmission.

The default layout should be `en-US`.

The selected layout must persist across sessions.

The app must explain that the InputStick layout must match the keyboard layout configured on the target USB host.

### FR-8: Enter behavior

The user must be able to choose whether the app sends an Enter key after the text.

The setting must be visible before transmission and persist across sessions.

### FR-9: Text normalization

The app must provide predictable handling for:

- UTF-8 byte-order mark removal
- CRLF, CR, and LF line endings
- Tabs
- Blank lines
- Leading and trailing whitespace

The app must not silently strip ordinary whitespace.

Tab replacement with a configurable number of spaces may be offered as a user option.

### FR-10: Empty content

The app must not initiate a transmission when the resulting text is empty.

### FR-11: Large content

The app must warn before sending unusually large content.

The initial warning threshold should be approximately 10,000 characters and may be configurable.

The app must also enforce a reasonable hard limit to prevent excessive memory use or accidental transmission. The exact limit should be selected after testing the official API and documented.

### FR-12: Binary and unsupported files

The app must reject:

- Files containing null bytes or other strong binary indicators
- Files that cannot be decoded as supported text
- Files larger than the configured hard limit
- Missing or inaccessible file URIs

The error must identify the reason in user-understandable language.

### FR-13: External-intent safety

Malformed, incomplete, duplicate, or unsupported external intents must not crash the app.

### FR-14: Status and errors

The app must communicate failures such as:

- InputStickUtility missing
- Incompatible InputStickUtility version
- No configured InputStick device
- Bluetooth unavailable or disabled
- Required Bluetooth permission denied
- Device connection failure
- InputStick authentication failure
- Connection lost
- File access denied
- Unsupported file
- Invalid or empty text
- Transmission failure

Messages must be actionable where possible.

### FR-15: Settings

At minimum, persist:

- Keyboard layout
- Append Enter
- Confirmation before selected-text transmission
- Confirmation before shared-text transmission
- Large-content warning threshold
- Tab handling
- Line-ending behavior, if exposed to the user

### FR-16: No target feedback assumption

The app must not claim that text was received correctly by the target application. InputStick acts as a USB HID keyboard and does not receive confirmation that the expected characters appeared on the target.

A successful result means that the app successfully submitted or transmitted the requested HID actions through the available InputStick API.

---

## 6. User-interface requirements

The main screen must include:

- A large multiline text editor
- A clear source indication when applicable, such as selected text, shared text, or filename
- Character count
- Paste action
- Clear action
- Send to InputStick action
- Keyboard-layout selection
- Append Enter control
- Current connection or transmission status
- Access to settings

The interface must remain usable with large text, screen rotation, system font scaling, and Android dark mode.

The app must not send text merely because an external intent opened it, unless the user explicitly enabled immediate-send behavior for that workflow.

Potentially destructive or surprising behavior must not be enabled by default.

---

## 7. InputStick-specific constraints

The implementation and documentation must account for these characteristics of InputStick:

1. InputStick presents itself to the target as a standard USB HID keyboard.
2. It types characters as key presses; it does not transfer the Android clipboard.
3. The target computer does not tell InputStick which keyboard layout it uses.
4. The user must choose a matching layout.
5. Some Unicode characters may not be representable through the selected HID keyboard layout.
6. Typing too quickly may cause some target systems or applications to miss characters.
7. InputStick does not confirm that the target application received or displayed the expected text.
8. Bluetooth connection time and reliability may vary.
9. The app must use the latest compatible official API because old API versions may not remain compatible with current InputStickUtility versions.

The app should warn about characters that the selected layout cannot type when the official API provides a practical way to determine this. At minimum, the limitation must be documented.

Typing speed or delay may be configurable if supported by the chosen official API path. It is not acceptable to promise a delay or progress feature that the API cannot reliably provide.

---

## 8. Privacy and security requirements

The app must:

- Process all text locally.
- Never upload text or file content.
- Include no analytics or advertising SDK.
- Avoid logging selected, shared, dictated, pasted, or transmitted text.
- Avoid retaining transient content after the workflow is finished.
- Avoid creating copies of shared files.
- Use only permissions necessary for Android and the official InputStick integration.
- Use URI permissions granted by the sending application rather than broad storage permissions.
- Clearly disclose any dependency on InputStickUtility.

Because users may send passwords or other sensitive information, logs, crash reports, screenshots, and debug output must not expose text content.

---

## 9. Compatibility requirements

- The app must target a currently supported Android SDK at implementation time.
- The minimum Android version must support the standard selected-text integration required by this product.
- The app must work with a currently supported InputStick receiver and the current official InputStickUtility.
- The target USB host may be Windows, Linux, macOS, an embedded system, or another device that accepts a generic USB HID keyboard.
- The app must not require software installation on the target USB host.
- The main editor must work with standard and third-party Android keyboards.

The final minimum Android version and tested device matrix must be documented.

---

## 10. Quality requirements

The project must include automated tests for behavior that can be tested without InputStick hardware, including:

- Selected-text input parsing
- Shared-text input parsing
- Shared-file URI handling
- Empty-content validation
- UTF-8 BOM removal
- Line-ending handling
- Tab handling
- Character-count and size thresholds
- Binary-content detection
- Unsupported or malformed intents
- Settings persistence

InputStick transmission must be isolated enough to test the rest of the application without physical hardware.

Manual acceptance testing must be performed with a real InputStick receiver before the task is considered complete.

---

## 11. Documentation requirements

The repository must contain a `README.md` that explains:

- What the app does
- Required InputStick hardware
- Required or recommended InputStickUtility version
- Where InputStickUtility can be downloaded
- Where the official InputStick API was obtained
- Exact InputStick API commit used
- How to build and install the app
- How to pair and configure InputStick
- How to use **Send to InputStick** from selected text
- How to share plain text
- How to share a text file
- How to dictate using an Android voice keyboard or Whisper-based keyboard
- Keyboard-layout limitations
- Unicode limitations
- Lack of target-side delivery confirmation
- Large-file limits
- Known compatibility limitations

The README must link only to official InputStick sources for the API and InputStickUtility unless a third-party source is explicitly identified as such.

---

## 12. Required deliverables

The Codex agent must produce:

1. A complete buildable Android project.
2. Source code implementing all in-scope workflows.
3. Integration with the latest compatible official InputStick Android API.
4. A record of the exact official InputStick API commit used.
5. Automated tests.
6. A comprehensive `README.md`.
7. A privacy statement suitable for a local-only utility.
8. A standard open-source license selected for the new application.
9. A concise list of any requirements that could not be implemented because of limitations in Android, InputStick, or InputStickUtility.

---

## 13. Acceptance criteria

The task is complete only when all of the following are true:

1. Selecting text in a compatible Android application offers **Send to InputStick**.
2. Choosing that action opens the app with the exact selected text.
3. The source application's text is not modified.
4. Plain text shared from another application opens in the same editor.
5. A supported UTF-8 text file shared from a file manager opens with its content loaded.
6. Binary, inaccessible, oversized, and malformed files fail safely with understandable errors.
7. The user can type, paste, edit, and clear text.
8. A third-party Whisper-based Android keyboard can dictate into the editor without app-specific integration.
9. The user can select a keyboard layout.
10. The user can enable or disable appending Enter.
11. The app sends text through a physical InputStick receiver using the official API.
12. The app handles a missing or incompatible InputStickUtility without crashing.
13. Large content produces a warning before transmission.
14. No text is uploaded, logged, or retained unexpectedly.
15. A failed transmission leaves the text available for correction or retry.
16. The README identifies the exact official API source and commit.
17. Automated tests cover the non-hardware behavior.
18. Manual testing confirms successful selected-text, shared-text, shared-file, and dictated-text transmission through InputStick.

---

## 14. Agent completion report

When implementation is complete, provide a report containing:

- Build status
- Test results
- Android versions tested
- InputStick model tested
- InputStickUtility version tested
- Official InputStick API commit used
- Supported entry points
- Known limitations
- Any deviations from these requirements and the reason for each deviation

Do not mark the task complete while any acceptance criterion is untested or known to be failing.
