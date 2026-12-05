package com.example.srhwears;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Simulated local "backend". Stores one user in SharedPreferences.
 * A demo account is created on first launch:
 *   email: ahmad@email.com   password: 123456
 */
public class SessionManager {

    private static final String PREF_NAME = "srhwear_prefs";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_LOGGED_IN = "logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (!prefs.contains(KEY_EMAIL)) {
            saveUser("Ahmad Khan", "ahmad@email.com", "123456");
        }
    }

    public void saveUser(String name, String email, String password) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email.toLowerCase())
                .putString(KEY_PASSWORD, password)
                .apply();
    }

    public boolean emailExists(String email) {
        return email.equalsIgnoreCase(prefs.getString(KEY_EMAIL, ""));
    }

    /** identifier can be the email or the full name (username). */
    public boolean login(String identifier, String password) {
        String savedEmail = prefs.getString(KEY_EMAIL, "");
        String savedName = prefs.getString(KEY_NAME, "");
        String savedPassword = prefs.getString(KEY_PASSWORD, "");

        boolean idMatches = identifier.equalsIgnoreCase(savedEmail)
                || identifier.equalsIgnoreCase(savedName);
        boolean ok = idMatches && password.equals(savedPassword);
        if (ok) {
            prefs.edit().putBoolean(KEY_LOGGED_IN, true).apply();
        }
        return ok;
    }

    public void updatePassword(String newPassword) {
        prefs.edit().putString(KEY_PASSWORD, newPassword).apply();
    }

    public void logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply();
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    /** "Ahmad Khan" -> "AK" */
    public String getInitials() {
        String[] parts = getName().trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }
}