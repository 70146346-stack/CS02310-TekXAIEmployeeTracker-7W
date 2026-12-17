package com.tekxai.tracker.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS = "tracker_session";
    private static final String KEY_USER = "user_id";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_REMINDERS = "reminders";

    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void login(int userId) {
        prefs.edit().putInt(KEY_USER, userId).apply();
    }

    public void logout() {
        prefs.edit().remove(KEY_USER).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getInt(KEY_USER, -1) != -1;
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER, -1);
    }

    public boolean isDark() {
        return prefs.getBoolean(KEY_DARK, false);
    }

    public void setDark(boolean dark) {
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
    }

    public boolean isRemindersEnabled() {
        return prefs.getBoolean(KEY_REMINDERS, true);
    }

    public void setRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDERS, enabled).apply();
    }
}
