package org.safeclipboard;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(24);
        content.setPadding(pad, pad, pad, pad);
        content.setBackgroundColor(Color.rgb(245, 247, 244));
        addText(content, "SafeClipboard", 30);
        addText(content, "Share text. Choose a field. Tap Paste.", 19);
        status = addText(content, "", 16);
        addText(content, getString(R.string.security_title), 20);
        addText(content, getString(R.string.security_explanation), 16);
        addText(content, getString(R.string.accessibility_step), 16);
        addText(content, getString(R.string.service_description), 14);
        Button enable = new Button(this);
        enable.setText("Open accessibility settings");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        content.addView(enable);
        addText(content, getString(R.string.battery_step), 16);
        Button battery = new Button(this);
        battery.setText(R.string.open_app_settings);
        battery.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null)));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, R.string.app_settings_unavailable, Toast.LENGTH_LONG).show();
            }
        });
        content.addView(battery);
        addText(content, getString(R.string.share_steps), 16);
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
        FrameLayout viewport = new FrameLayout(this);
        viewport.setBackgroundColor(Color.rgb(245, 247, 244));
        viewport.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            viewport.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets visibleArea = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars()
                                | android.view.WindowInsets.Type.ime());
                // Resize the scroll viewport so ScrollView can reveal its focused editor.
                // Unchanged insets must not disturb the text selection toolbar.
                if (view.getPaddingLeft() != visibleArea.left
                        || view.getPaddingTop() != visibleArea.top
                        || view.getPaddingRight() != visibleArea.right
                        || view.getPaddingBottom() != visibleArea.bottom) {
                    view.setPadding(visibleArea.left, visibleArea.top, visibleArea.right, visibleArea.bottom);
                }
                return insets;
            });
        } else {
            viewport.setFitsSystemWindows(true);
        }
        setContentView(viewport);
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
