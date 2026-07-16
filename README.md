# Typing Assistant for InputStick

An Android text-entry and forwarding tool that sends text to a USB host through an [InputStick](https://www.inputstick.com/) receiver. It works like a remote clipboard you type with: select text in any app, share a text file, dictate with your favorite voice keyboard, or type directly in the app, then press **Send to InputStick** and the text is typed as HID keyboard keystrokes.

**Privacy-first:** all text is processed locally on your device. Nothing is uploaded, logged, or synchronized.

## What you need

- An Android device running **Android 7.0 (API 24)** or newer.
- An official **InputStick USB receiver**.
- The official **InputStickUtility** Android app installed and paired with your InputStick.
  - Download page: https://www.inputstick.com/download/
  - As of 2026-07-14 the recommended version is **InputStickUtility v2.12**; verify the current recommendation on the official download page.

No software installation is required on the target USB host.

## How it works

InputStick presents itself to the target computer as a standard USB HID keyboard. The Typing Assistant for InputStick does **not** transfer files or modify the target clipboard — it types the text as simulated keystrokes, exactly as if someone were typing at a USB keyboard.

## Sources and attribution

This app uses the official InputStick Android API:

- Repository: https://github.com/inputstick/InputStickAPI-Android
- Exact commit used: `6f2056b` ("added support for the latest InputStick hardware")
- License: MIT (see `licenses/InputStickAPI-LICENSE.txt`)

InputStick, InputStickUtility, and the InputStick API are trademarks or copyrights of their respective owner; please see the official website for details.

## Build and install

1. Open the project in **Android Studio** (Ladybug or newer recommended) or build from the command line.
2. Ensure the Android SDK is installed and `ANDROID_HOME` is set.
3. Run:

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

To install on a connected device:

```bash
./gradlew installDebug
```

## Pair and configure InputStick

1. Plug the InputStick receiver into a USB port on the target computer.
2. Open InputStickUtility on your Android device.
3. Follow the InputStickUtility pairing wizard to pair the receiver and set the keyboard layout to match the layout configured on the target computer.
4. Return to Typing Assistant for InputStick and verify the same keyboard layout is selected before sending text.

## Workflows

### Send selected text immediately

1. In a compatible Android app, select the text you want to type.
2. Tap the overflow or "⋮" menu in the selection bar.
3. Choose **Stick Type** to type it immediately, or **Stick Edit** to review it first.
4. If you chose **Stick Edit**, review the text, choose the keyboard layout, and tap **Send to InputStick**.

> Some apps use custom selection menus and may not expose third-party text actions. This is an Android platform limitation.

### Share plain text

1. In any app that supports Android sharing, select **Share**.
2. Choose **Stick Type** to send immediately, or **Stick Edit** to review first.
3. If editing, review the text and tap **Send to InputStick**.

### Share a text file

1. In a file manager, select a supported text file (`.txt`, `.md`, `.csv`, `.json`, `.xml`, `.yaml`, `.java`, `.kt`, `.py`, `.js`, `.sh`, `.sql`, `.log`, etc.).
2. Tap **Share → Stick Type** to send immediately, or **Share → Stick Edit** to review first.
3. If editing, review the file content and tap **Send to InputStick**.

Only **one file per share** is supported. Binary, inaccessible, oversized, or unsupported files are rejected with a clear message.

### Hide the menus

You can turn either menu off in **Settings → Menus**:

- **Show "Stick Type" menu** — the immediate-send entry.
- **Show "Stick Edit" menu** — the review-first entry.

Turning a menu off removes it from other apps' text-selection and share sheets. The launcher icon remains available so you can still open the app directly.

### Type, paste, or dictate text

1. Open Typing Assistant for InputStick directly.
2. Type, paste from the clipboard, or use your keyboard's voice-input key to dictate.
3. Whisper-based keyboards and other third-party input methods work automatically because the editor is a standard Android text field.
4. Review the text and tap **Send to InputStick**.

## Keyboard layout and Unicode limitations

- The selected InputStick keyboard layout **must match** the layout configured on the target USB host. InputStick cannot detect the host layout.
- Some Unicode characters cannot be represented through the selected HID keyboard layout and may not type correctly.
- The app does not confirm that the target application received or displayed the expected text. A successful result means the HID actions were submitted to InputStickUtility.

## Large-file limits

- Hard limit: approximately **100,000 characters** per send.
- Default warning threshold: **10,000 characters** (configurable in Settings).
- Binary files and files that cannot be decoded as UTF-8 are rejected.

## Settings

- **Keyboard layout** — layout used by the target USB host.
- **Append Enter** — press Enter after typing the text.
- **Immediate send** — send selected/shared text without review (off by default).
- **Tab handling** — replace tabs with spaces or keep them.
- **Normalize line endings** — convert CRLF/CR to LF.
- **Trim leading/trailing whitespace**.
- **Large-content warning threshold**.

## Known compatibility limitations

- Requires InputStickUtility to manage Bluetooth and device pairing.
- Selected-text action depends on the source app exposing Android `PROCESS_TEXT`.
- File sharing depends on the file manager granting read access to the content URI.
- Only UTF-8 (with or without BOM) text files are supported.
- Target-side delivery is not confirmed.

## License

The Typing Assistant for InputStick application is released under the MIT License (see `LICENSE`).

Third-party components used by this application remain subject to their own licenses, which are listed in `THIRD_PARTY_NOTICES.md`.
