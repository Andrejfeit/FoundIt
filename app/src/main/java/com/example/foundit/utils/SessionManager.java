package com.example.foundit.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/**
 * Remembers the logged-in username in SharedPreferences.
 */
public final class SessionManager {

    private static final String PREFS_NAME = "foundit_session";
    private static final String KEY_USERNAME = "logged_in_username";

    private SessionManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void login(Context context, String username) {
        prefs(context).edit().putString(KEY_USERNAME, username).apply();
    }

    public static void logout(Context context) {
        prefs(context).edit().remove(KEY_USERNAME).apply();
    }

    @Nullable
    public static String getUsername(Context context) {
        return prefs(context).getString(KEY_USERNAME, null);
    }

    public static boolean isLoggedIn(Context context) {
        return getUsername(context) != null;
    }
}
