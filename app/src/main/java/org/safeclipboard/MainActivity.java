package org.safeclipboard;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(24);
        content.setPadding(pad, pad, pad, pad);
        content.setBackgroundColor(Color.rgb(245, 247, 244));
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            content.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars());
                view.setPadding(pad + bars.left, pad + bars.top, pad + bars.right, pad + bars.bottom);
                return insets;
            });
        } else {
            content.setFitsSystemWindows(true);
        }
        addText(content, "SafeClipboard", 30);
        addText(content, "Share text. Choose a field. Tap Paste.", 19);
        status = addText(content, "", 16);
        addText(content, "1. Enable SafeClipboard in Accessibility settings.\n\n"
                + "2. In another app, share text and choose SafeClipboard.\n\n"
                + "3. Open the destination and tap its text field. Use the floating Paste button to insert the shared text.\n\n"
                + "Paste and Cancel both remove the controls until you share again.", 16);
        addText(content, getString(R.string.service_description), 14);
        Button enable = new Button(this);
        enable.setText("Open accessibility settings");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        content.addView(enable);
        Button cancel = new Button(this);
        cancel.setText("Clear pending text");
        cancel.setOnClickListener(v -> {
            PasteAccessibilityService.cancelPending();
            updateStatus();
        });
        content.addView(cancel);
        addText(content, "Try it here", 20);
        EditText field = new EditText(this);
        field.setHint("Tap here before pressing the floating Paste button");
        field.setMinLines(3);
        field.setGravity(android.view.Gravity.TOP);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        content.addView(field, new LinearLayout.LayoutParams(-1, dp(140)));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        setContentView(scroll);
    }

    @Override protected void onResume() { super.onResume(); updateStatus(); }

    private void updateStatus() {
        status.setText(PasteAccessibilityService.isConnected()
                ? "● Service ready" + (PendingShare.hasText() ? " · Text waiting" : " · Share text to begin")
                : "○ Enable the accessibility service to begin");
    }

    private TextView addText(LinearLayout parent, String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.rgb(27, 49, 43));
        text.setPadding(0, dp(10), 0, dp(14));
        parent.addView(text);
        return text;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
