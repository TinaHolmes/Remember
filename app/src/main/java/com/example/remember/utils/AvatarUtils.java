package com.example.remember.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class AvatarUtils {
    private static final String PREF_NAME = "avatar_pref";
    private static final String KEY_AVATAR_PATH = "avatar_path";

    // 保存头像路径
    public static void saveAvatarPath(Context context, String path) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_AVATAR_PATH, path).apply();
    }

    // 读取头像路径
    public static String getAvatarPath(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_AVATAR_PATH, null);
    }

    // 清除头像路径（退出登录时调用）
    public static void clearAvatarPath(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_AVATAR_PATH).apply();
    }
}