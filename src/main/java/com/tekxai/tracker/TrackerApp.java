package com.tekxai.tracker;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.tekxai.tracker.util.SessionManager;

public class TrackerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        boolean dark = new SessionManager(this).isDark();
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
