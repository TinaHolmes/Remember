package com.example.remember.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME        = "RememberSession";
    private static final String KEY_USER_ID      = "user_id";
    private static final String KEY_USERNAME     = "username";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private static SessionManager instance;
    private final SharedPreferences pref;

    private SessionManager(Context context) {
        pref = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static SessionManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager(context);
                }
            }
        }
        return instance;
    }

    public void createLoginSession(String userId, String username) {
        pref.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserId() {
        try {
            return pref.getString(KEY_USER_ID, "");
        } catch (ClassCastException e) {
            // 如果旧版本存的是 int，则读取并转换为 String，同时更新存储
            int oldId = pref.getInt(KEY_USER_ID, -1);
            String newId = String.valueOf(oldId);
            pref.edit().putString(KEY_USER_ID, newId).apply();
            return newId;
        }
    }

    public String getUsername() {
        return pref.getString(KEY_USERNAME, "");
    }

    public void updateUsername(String newUsername) {
        pref.edit().putString(KEY_USERNAME, newUsername).apply();
    }

    public void logoutUser() {
        pref.edit().clear().apply();
    }
}