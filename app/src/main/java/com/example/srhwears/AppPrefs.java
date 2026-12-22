package com.example.srhwear;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * SharedPreferences storage for small app settings and the offline order queue.
 * (Products live in SQLite, settings and pending uploads live here.)
 */
public class AppPrefs {

    private static final String PREF_NAME = "srhwear_settings";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_ORDER_NOTIF = "order_notifications";
    private static final String KEY_LAST_SYNC = "last_sync";
    private static final String KEY_PENDING_ORDERS = "pending_orders";

    private final SharedPreferences prefs;

    private AppPrefs(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static AppPrefs get(Context context) {
        return new AppPrefs(context);
    }

    // ----- theme -----
    public void setDarkMode(boolean dark) {
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
        applyTheme();
    }

    /** If the user never chose, follow the system theme. */
    public void applyTheme() {
        if (!prefs.contains(KEY_DARK)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } else {
            AppCompatDelegate.setDefaultNightMode(prefs.getBoolean(KEY_DARK, false)
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    // ----- notifications -----
    public boolean isOrderNotificationsEnabled() {
        return prefs.getBoolean(KEY_ORDER_NOTIF, true);
    }

    public void setOrderNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ORDER_NOTIF, enabled).apply();
    }

    // ----- sync time -----
    public long getLastSync() {
        return prefs.getLong(KEY_LAST_SYNC, 0L);
    }

    public void setLastSync(long millis) {
        prefs.edit().putLong(KEY_LAST_SYNC, millis).apply();
    }

    // ----- offline order queue -----
    public synchronized List<String> getPendingOrders() {
        List<String> list = new ArrayList<>();
        String raw = prefs.getString(KEY_PENDING_ORDERS, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                list.add(array.getString(i));
            }
        } catch (JSONException ignored) {
            // corrupted data: start with an empty queue
        }
        return list;
    }

    public synchronized void setPendingOrders(List<String> orders) {
        JSONArray array = new JSONArray();
        for (String order : orders) {
            array.put(order);
        }
        prefs.edit().putString(KEY_PENDING_ORDERS, array.toString()).apply();
    }

    public synchronized void addPendingOrder(String orderJson) {
        List<String> list = getPendingOrders();
        list.add(orderJson);
        setPendingOrders(list);
    }
}