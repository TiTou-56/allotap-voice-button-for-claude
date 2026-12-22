package io.github.titou_56.allotap;

import android.app.SearchManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.service.voice.VoiceInteractionService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Settings, log of the last presses, and state of the default assistant. */
final class Store {
    static final String CLAUDE = "com.anthropic.claude";
    /** Method 0 goes through SearchManager; the others use the public Activity.showAssist. */
    static final int SYSTEM = 0;
    static final int[] METHODS = {R.string.method_system, R.string.method_assist,
            R.string.method_side, R.string.method_home};
    /** Android's "invocation_type": 7 = assistant button, 6 = power button, 5 = Home button. */
    private static final int[] INVOCATION = {7, 7, 6, 5};

    private Store() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("allotap", Context.MODE_PRIVATE);
    }

    static int method(Context c) { return prefs(c).getInt("method", 0); }
    static void setMethod(Context c, int m) { prefs(c).edit().putInt("method", m).apply(); }
    static boolean ready(Context c) { return prefs(c).getBoolean("ready", false); }
    static void setReady(Context c) { prefs(c).edit().putBoolean("ready", true).apply(); }
    static String log(Context c) { return prefs(c).getString("log", ""); }

    /** Keeps the last 6 presses, newest first. */
    static void addLog(Context c, String line) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
        String[] old = log(c).split("\n");
        StringBuilder b = new StringBuilder(time + "  " + line);
        for (int i = 0; i < Math.min(5, old.length); i++) if (!old[i].isEmpty()) b.append('\n').append(old[i]);
        prefs(c).edit().putString("log", b.toString()).apply();
    }

    static Bundle args(int method) {
        Bundle b = new Bundle();
        b.putInt("invocation_type", INVOCATION[method]);
        b.putBoolean(Intent.EXTRA_ASSIST_INPUT_HINT_KEYBOARD, false);
        return b;
    }

    /** SearchManager.launchAssist isn't in the public SDK, hence the reflection. */
    static boolean systemAssist(Context c, int method) {
        try {
            SearchManager sm = (SearchManager) c.getSystemService(Context.SEARCH_SERVICE);
            SearchManager.class.getMethod("launchAssist", Bundle.class).invoke(sm, args(method));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean claudeInstalled(Context c) {
        try {
            c.getPackageManager().getPackageInfo(CLAUDE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** 1 = Claude is the assistant, 0 = another app is, -1 = the phone won't say. */
    static int claudeIsAssistant(Context c) {
        try {
            for (ResolveInfo r : c.getPackageManager().queryIntentServices(
                    new Intent(VoiceInteractionService.SERVICE_INTERFACE).setPackage(CLAUDE), 0)) {
                if (VoiceInteractionService.isActiveService(c,
                        new ComponentName(r.serviceInfo.packageName, r.serviceInfo.name))) return 1;
            }
        } catch (Throwable ignored) { }
        try {
            String s = Settings.Secure.getString(c.getContentResolver(), "assistant");
            if (s != null && !s.isEmpty()) return s.startsWith(CLAUDE + "/") ? 1 : 0;
        } catch (Throwable ignored) { }
        return -1;
    }
}
