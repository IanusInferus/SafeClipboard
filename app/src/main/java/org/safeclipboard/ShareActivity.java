package org.safeclipboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

public final class ShareActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Intent intent = getIntent();
        CharSequence text = Intent.ACTION_SEND.equals(intent.getAction())
                ? intent.getCharSequenceExtra(Intent.EXTRA_TEXT) : null;
        if (text == null || text.length() == 0) {
            Toast.makeText(this, "No text was shared", Toast.LENGTH_SHORT).show();
        } else {
            PendingShare.replace(text);
            if (!PasteAccessibilityService.showPending()) {
                startActivity(new Intent(this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
            }
        }
        finish();
    }
}
