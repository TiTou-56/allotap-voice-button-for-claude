package io.github.titou_56.allotap;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup.LayoutParams;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private static final int YELLOW = 0xFFF5B800, TEXT = 0xFFF2F2F2, SOFT = 0xFFB8B8B8, DARK = 0xFF111111;
    private LinearLayout list;
    private TextView status, log;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(24), dp(20), dp(32));

        text(R.string.app_name, 28, YELLOW, true, 0);
        text(R.string.intro, 15, SOFT, false, 4);

        text(R.string.step_assistant, 19, TEXT, true, 28);
        status = text(0, 16, TEXT, false, 6);
        button(R.string.open_setting, this::openAssistantSettings);

        text(R.string.step_test, 19, TEXT, true, 28);
        text(R.string.test_hint, 16, SOFT, false, 6);
        button(R.string.test_now, () -> {
            Store.setReady(this);
            startActivity(new Intent(this, TriggerActivity.class).setAction(Intent.ACTION_MAIN)
                    .putExtra(TriggerActivity.EXTRA_TEST, true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });

        text(R.string.method_hint, 16, SOFT, false, 18);
        RadioGroup group = new RadioGroup(this);
        for (int i = 0; i < Store.METHODS.length; i++) {
            RadioButton r = new RadioButton(this);
            r.setId(i + 1);
            r.setText(Store.METHODS[i]);
            r.setTextSize(16);
            r.setTextColor(TEXT);
            r.setButtonTintList(ColorStateList.valueOf(YELLOW));
            r.setMinHeight(dp(48));
            group.addView(r, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }
        group.check(Store.method(this) + 1);
        group.setOnCheckedChangeListener((g, id) -> { if (id > 0) Store.setMethod(this, id - 1); });
        list.addView(group);

        text(R.string.step_headset, 19, TEXT, true, 28);
        text(R.string.headset_hint, 16, SOFT, false, 6);

        text(R.string.step_side, 19, TEXT, true, 28);
        text(R.string.side_hint, 16, SOFT, false, 6);

        text(R.string.recent, 19, TEXT, true, 28);
        log = text(0, 15, SOFT, false, 6);

        text(R.string.made_by, 16, TEXT, true, 36);
        text(R.string.made_by_hint, 15, SOFT, false, 4);
        TextView site = text(R.string.site_link, 16, YELLOW, false, 0);
        site.setPaintFlags(site.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        site.setGravity(Gravity.CENTER_VERTICAL);
        site.setMinHeight(dp(48));
        site.setOnClickListener(v -> openSite());

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        setContentView(scroll);
    }

    @Override protected void onResume() {
        super.onResume();
        int s = Store.claudeIsAssistant(this);
        if (!Store.claudeInstalled(this)) {
            status.setText(R.string.status_missing);
        } else if (s == 1) {
            status.setText(R.string.status_yes);
        } else if (s == 0) {
            status.setText(R.string.status_no);
        } else {
            status.setText(R.string.status_unknown);
        }
        status.setTextColor(s == 1 ? 0xFF7ED492 : YELLOW);
        String l = Store.log(this);
        log.setText(l.isEmpty() ? getString(R.string.recent_empty) : l);
    }

    private void openAssistantSettings() {
        for (String a : new String[]{Settings.ACTION_VOICE_INPUT_SETTINGS,
                Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, Settings.ACTION_SETTINGS}) {
            try {
                startActivity(new Intent(a));
                return;
            } catch (RuntimeException ignored) { }
        }
        Toast.makeText(this, R.string.toast_settings, Toast.LENGTH_LONG).show();
    }

    /** Hands the link to the browser: AlloTap itself has no internet access. */
    private void openSite() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://titoumesh34.com")));
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.toast_site, Toast.LENGTH_LONG).show();
        }
    }

    private TextView text(int s, int size, int color, boolean bold, int top) {
        TextView t = new TextView(this);
        if (s != 0) t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.15f);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        add(t, top);
        return t;
    }

    private void button(int s, Runnable action) {
        TextView b = new TextView(this);
        b.setText(s);
        b.setTextSize(18);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(DARK);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(56));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(YELLOW);
        bg.setCornerRadius(dp(12));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40000000), bg, null));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> action.run());
        add(b, 12);
    }

    private void add(TextView v, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(top);
        list.addView(v, p);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
