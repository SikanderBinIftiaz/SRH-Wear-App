package com.example.srhwear;

import android.app.Application;

/** Runs once when the app process starts: applies the saved theme and creates the notification channel. */
public class SRHApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppPrefs.get(this).applyTheme();
        NotificationHelper.createChannel(this);
    }
}