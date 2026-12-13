# SafeClipboard

An Android app that receives shared text and displays a floating **Paste** button with **Cancel** beside it. Either button removes the overlay and clears the pending text. Sharing again displays it again; a new share replaces any previous pending text.

![SafeClipboard](SafeClipboard.png)

## Use

1. Install `app/build/outputs/apk/debug/app-debug.apk` (Android 8.0 or newer).
2. Open SafeClipboard, read its access explanation, tap **Open accessibility settings**, and enable the SafeClipboard service.
3. Share text from any app and choose **SafeClipboard**.
4. Navigate to the destination app and focus a text field.
5. Tap floating **Paste** to insert, or **Cancel** to discard. Both dismiss the overlay, even if insertion fails. Share again to retry.

The overlay stays near the top of the screen so the keyboard remains accessible. It does not take keyboard focus. There is a sample text field in the app for trying insertion.

On some Android devices, sideloaded apps require allowing restricted settings in the app's system App info menu before enabling accessibility.

## How it works

- `ShareActivity` receives `ACTION_SEND` with a `text/*` MIME type and `EXTRA_TEXT`.
- `PasteAccessibilityService` provides a `TYPE_ACCESSIBILITY_OVERLAY`; a separate draw-over-other-apps permission is unnecessary.
- Android 13+ uses the accessibility input connection to commit the entire shared string at the cursor, replacing any selected text.
- Android 8–12, or editors without an accessibility input connection, use `ACTION_SET_TEXT` on the focused editable node. Existing text is preserved around the selection; if selection is unavailable, text is appended. Password fields are excluded from this fallback because their existing text may be masked.
- Apps with custom editors or restricted accessibility support may reject insertion. Input connection commits are asynchronous; Android does not provide a success acknowledgement for them. Text is inserted in one operation, not simulated character by character.
- Shared text is held only in process memory. It is never written to the Android clipboard, files, preferences, logs, or a network service. There is no Internet permission. The service reads the destination text only when fallback insertion is requested.
- Pending text is cleared on Paste, Cancel, service interruption/disconnection, or process death. It can remain in memory while you enable the service after sharing.

## Build and checks

Requires JDK 17 or newer and Android SDK platform 35. Set `sdk.dir` in a local `local.properties` file or configure `ANDROID_HOME`.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

Unit tests cover one-time consumption, cancellation, replacement by a newer share, insertion at the cursor, selected text replacement, Unicode, missing selection, and stale selection bounds.

## Device verification

These interactions require an Android device with the accessibility service enabled:

- Share `hello`, focus an empty field, press Paste: the field receives `hello` and both buttons disappear.
- Share again, put the cursor inside existing text, press Paste: existing text surrounds the insertion.
- Select text before pressing Paste: only the selection is replaced.
- Share Unicode and multiline text and verify it is preserved.
- Press Cancel: destination text remains unchanged; controls disappear.
- Share twice without pressing a button: Paste inserts only the most recent share.
- Press Paste without a focused editor: controls disappear; fallback failure displays a message.
- Disable the service while controls are visible: controls and pending text are removed.
- Repeat on Android 8–12 to exercise the fallback and Android 13+ to exercise the input connection.

The APK build, JVM unit tests and Android lint can run on the development machine; device interactions are not covered by those checks.
