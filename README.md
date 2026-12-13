# SafeClipboard

An Android app that receives shared text and displays a floating **Paste** button with **Cancel** beside it. Either button removes the overlay and clears the pending text. Sharing again displays it again; a new share replaces any previous pending text.

![SafeClipboard](SafeClipboard.png)

## Why avoid the system clipboard?

The system clipboard is shared across apps, so copying passwords or other sensitive text can expose them beyond the intended destination. Before Android 10, background apps could read it. On newer versions, apps with input focus and the default keyboard can still read clipboard contents. Android 13 and newer clear the clipboard automatically after a while, but that cannot undo an earlier read. See [Android clipboard access restrictions](https://source.android.com/docs/whatsnew/android-10-release#restrict-app-clipboard-access) and [secure clipboard handling](https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling).

SafeClipboard avoids placing shared text on the system clipboard. It holds pending text only in memory and inserts it when you tap **Paste**. **Paste** or **Cancel** clears the pending text. It has no Internet permission. The destination app still receives what you insert.

## Use

1. Install `app/build/outputs/apk/debug/app-debug.apk` (Android 5.1 or newer).
2. Open SafeClipboard, read its access explanation, tap **Open accessibility settings**, and enable the SafeClipboard service.
3. Tap **Open app settings** below the battery instructions, then open **Battery** or **Battery usage**. Choose **Unrestricted** or **Don't optimize**, and allow background activity/autostart if your phone offers those options. Also check your phone brand's management app (such as **Phone Manager**, **Security**, or **Battery Manager**): its cleanup or power-saving features may stop SafeClipboard even with these settings. Add SafeClipboard to its protected apps or exceptions list, and allow autostart/background activity there if available. Setting names vary by phone. If SafeClipboard stops running in the background, its accessibility service may also be disabled. Open **Accessibility settings** and enable **SafeClipboard** again if it is off. After **Force stop**, you need to enable it again.
4. Share text from any app and choose **SafeClipboard**.
5. Navigate to the destination app and focus a text field.
6. Tap floating **Paste** to insert, or **Cancel** to discard. Both dismiss the overlay, even if insertion fails. Share again to retry.

The overlay stays near the top of the screen so the keyboard remains accessible. It does not take keyboard focus. There is a sample text field in the app for trying insertion.

On some Android devices, sideloaded apps require allowing restricted settings in the app's system App info menu before enabling accessibility.

## How it works

- `ShareActivity` receives `ACTION_SEND` with a `text/*` MIME type and `EXTRA_TEXT`.
- `PasteAccessibilityService` provides a `TYPE_ACCESSIBILITY_OVERLAY`; a separate draw-over-other-apps permission is unnecessary.
- Android 13+ uses the accessibility input connection to commit the entire shared string at the cursor, replacing any selected text.
- Android 5.1–12, or editors without an accessibility input connection, use `ACTION_SET_TEXT` on the focused editable node. Existing text is preserved around the selection; if selection is unavailable, text is appended. Password fields are excluded from this fallback because their existing text may be masked.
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

- In **Try it here**, open the keyboard, long-press text, and verify the selection menu remains usable. Repeat with the keyboard initially hidden and check the field stays accessible above it.
- Share `hello`, focus an empty field, press Paste: the field receives `hello` and both buttons disappear.
- Share again, put the cursor inside existing text, press Paste: existing text surrounds the insertion.
- Select text before pressing Paste: only the selection is replaced.
- Share Unicode and multiline text and verify it is preserved.
- Press Cancel: destination text remains unchanged; controls disappear.
- Share twice without pressing a button: Paste inserts only the most recent share.
- Press Paste without a focused editor: controls disappear; fallback failure displays a message.
- Disable the service while controls are visible: controls and pending text are removed.
- Repeat on Android 5.1–12 to exercise the fallback and Android 13+ to exercise the input connection. Verify overlay creation, sharing, insertion, cancellation, and keyboard resizing on API 22 in particular; build and lint checks do not replace testing on that Android version.

The APK build, JVM unit tests and Android lint can run on the development machine; device interactions are not covered by those checks.
