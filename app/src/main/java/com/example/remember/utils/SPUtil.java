package com.example.remember.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SPUtil {

    private static final String TAG     = "SPUtil";
    private static final String SP_NAME = "user_data";
    private static SharedPreferences sp;

    public static void init(Context context) {
        if (sp == null) {
            sp = context.getApplicationContext()
                    .getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }
    }

    public static void putString(String key, String value) {
        checkInit();
        sp.edit().putString(key, value).apply();
    }

    public static String getString(String key) {
        return getString(key, "");
    }

    public static String getString(String key, String defaultValue) {
        checkInit();
        return sp.getString(key, defaultValue);
    }

    public static void putInt(String key, int value) {
        checkInit();
        sp.edit().putInt(key, value).apply();
    }

    public static int getInt(String key) {
        return getInt(key, 0);
    }

    public static int getInt(String key, int defaultValue) {
        checkInit();
        return sp.getInt(key, defaultValue);
    }

    public static void putBoolean(String key, boolean value) {
        checkInit();
        sp.edit().putBoolean(key, value).apply();
    }

    public static boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        checkInit();
        return sp.getBoolean(key, defaultValue);
    }

    public static void remove(String key) {
        checkInit();
        sp.edit().remove(key).apply();
    }

    public static void clearAll() {
        checkInit();
        sp.edit().clear().apply();
    }

    private static void checkInit() {
        if (sp == null) {
            Log.e(TAG, "SPUtil未初始化！请在App.onCreate()中调用SPUtil.init(context)");
        }
    }
}