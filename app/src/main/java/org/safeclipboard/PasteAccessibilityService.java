package org.safeclipboard;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.InputMethod;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.lang.ref.WeakReference;

public final class PasteAccessibilityService extends AccessibilityService {
    private static WeakReference<PasteAccessibilityService> instance = new WeakReference<>(null);
    private View overlay;
    private WindowManager windowManager;

    static boolean isConnected() { return instance.get() != null; }

    static boolean showPending() {
        PasteAccessibilityService service = instance.get();
        return service != null && service.showOverlay();
    }

    static void cancelPending() {
        PendingShare.clear();
        PasteAccessibilityService service = instance.get();
        if (service != null) service.hideOverlay();
    }

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = new WeakReference<>(this);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        showOverlay();
    }

    private boolean showOverlay() {
        if (!PendingShare.hasText()) return true;
        if (overlay != null) return true;
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setPadding(dp(8), dp(4), dp(8), dp(4));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(23, 60, 50));
        background.setCornerRadius(dp(20));
        controls.setBackground(background);
        controls.setElevation(dp(8));
        Button paste = button("Paste");
        paste.setOnClickListener(v -> pasteAndDismiss());
        controls.addView(paste);
        Button cancel = button("Cancel");
        cancel.setOnClickListener(v -> cancelPending());
        controls.addView(cancel);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = dp(48);
        params.setTitle("SafeClipboard controls");
        try {
            windowManager.addView(controls, params);
            overlay = controls;
            return true;
        } catch (WindowManager.BadTokenException | IllegalStateException e) {
            Toast.makeText(this, "Unable to show controls. Re-enable SafeClipboard in Accessibility settings.",
                    Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private Button button(String title) {
        Button button = new Button(this);
        button.setText(title);
        button.setTextColor(Color.WHITE);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(23, 60, 50)));
        button.setMinHeight(dp(48));
        button.setMinimumWidth(dp(96));
        return button;
    }

    private void pasteAndDismiss() {
        String text = PendingShare.take();
        hideOverlay();
        if (text == null) return;
        boolean inserted = false;
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                InputMethod method = getInputMethod();
                InputMethod.AccessibilityInputConnection connection = method == null
                        ? null : method.getCurrentInputConnection();
                if (connection != null) {
                    connection.commitText(text, 1, null);
                    inserted = true;
                }
            }
            if (!inserted) inserted = insertUsingNode(text);
        } catch (IllegalStateException | SecurityException e) {
            // The destination may disappear or revoke access between focus and click.
        }
        if (!inserted) {
            Toast.makeText(this, "Could not insert text. Focus an editable field and share again.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private boolean insertUsingNode(String addition) {
        AccessibilityNodeInfo target = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (target == null) {
            for (AccessibilityWindowInfo window : getWindows()) {
                if (window.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue;
                AccessibilityNodeInfo root = window.getRoot();
                if (root != null) target = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
                if (target != null) break;
            }
        }
        if (target == null || !target.isEditable() || !target.isFocused() || !target.isEnabled()) return false;
        // Never reconstruct masked password content with ACTION_SET_TEXT.
        if (target.isPassword()) return false;
        CharSequence existing = target.getText();
        TextInsertion.Result result = TextInsertion.insert(existing == null ? "" : existing.toString(),
                target.getTextSelectionStart(), target.getTextSelectionEnd(), addition);
        Bundle arguments = new Bundle();
        arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, result.text());
        if (!target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) return false;
        Bundle selection = new Bundle();
        selection.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, result.cursor());
        selection.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, result.cursor());
        target.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, selection);
        return true;
    }

    private void hideOverlay() {
        if (overlay == null) return;
        try { windowManager.removeViewImmediate(overlay); }
        catch (IllegalArgumentException ignored) { /* Already removed by the window manager. */ }
        overlay = null;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        // Do not retain editor text or track typing. Read the destination only on Paste.
    }

    @Override public void onInterrupt() { cancelPending(); }

    @Override public boolean onUnbind(Intent intent) {
        cleanUp();
        return super.onUnbind(intent);
    }

    @Override public void onDestroy() {
        cleanUp();
        super.onDestroy();
    }

    private void cleanUp() {
        hideOverlay();
        PendingShare.clear();
        if (instance.get() == this) instance.clear();
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
