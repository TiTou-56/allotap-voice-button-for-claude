package io.github.titou_56.allotap;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/** Invisible screen: asks Android to open the default assistant, then closes. */
public class TriggerActivity extends Activity {
    static final String EXTRA_TEST = "test";
    private static final long RETRY_MS = 120, MAX_TRIES = 8, CLOSE_MS = 200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean done, running;
    private int tries;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // So a headset press is still handled on the lock screen.
        setShowWhenLocked(true);
        begin();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        begin();
    }

    private void begin() {
        handler.removeCallbacksAndMessages(null);
        done = false;
        running = false;
        tries = 0;
        boolean fromIcon = Intent.ACTION_MAIN.equals(getIntent().getAction())
                && !getIntent().getBooleanExtra(EXTRA_TEST, false);
        if (fromIcon && !Store.ready(this)) {
            done = true;
            startActivity(new Intent(this, SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
        }
    }

    // showAssist is only accepted while this screen is in front, hence the wait and the retries.
    @Override protected void onPostResume() {
        super.onPostResume();
        if (!done && !running) {
            running = true;
            handler.post(this::attempt);
        }
    }

    private void attempt() {
        if (done || isFinishing()) return;
        int m = Store.method(this);
        boolean ok = m == Store.SYSTEM ? Store.systemAssist(this, m) : safeShowAssist(m);
        if (ok) {
            end(getString(R.string.result_sent, m + 1));
        } else if (++tries < MAX_TRIES) {
            handler.postDelayed(this::attempt, RETRY_MS);
        } else if (m == Store.SYSTEM ? safeShowAssist(1) : Store.systemAssist(this, m)) {
            end(getString(R.string.result_backup));
        } else {
            Toast.makeText(this, R.string.toast_failed, Toast.LENGTH_LONG).show();
            end(getString(R.string.result_failed, m + 1));
        }
    }

    private boolean safeShowAssist(int m) {
        try {
            return showAssist(Store.args(m));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private void end(String result) {
        done = true;
        Store.addLog(this, getString(source()) + ": " + result);
        handler.postDelayed(this::finish, CLOSE_MS);
    }

    private int source() {
        String a = String.valueOf(getIntent().getAction());
        if (getIntent().getBooleanExtra(EXTRA_TEST, false)) return R.string.source_test;
        if (a.equals(Intent.ACTION_VOICE_COMMAND)) return R.string.source_command;
        if (a.startsWith("android.speech.action.")) return R.string.source_search;
        return R.string.source_icon;
    }

    @Override public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
