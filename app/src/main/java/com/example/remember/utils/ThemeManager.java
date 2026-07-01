package com.example.remember.utils;

import android.graphics.Color;

import java.util.Random;

/**
 * 每次 App 启动随机选一套颜色主题
 */
public class ThemeManager {

    // 预设好看的颜色方案 {主色, 深色}
    private static final String[][] SCHEMES = {
            {"#E8735A", "#C45A43"},  // 珊瑚橙
            {"#C4617A", "#A34D64"},  // 玫瑰粉
            {"#3A9E8F", "#2C7D71"},  // 松石绿
            {"#4A90D9", "#3272B8"},  // 天空蓝
            {"#8B7BB5", "#6E5F99"},  // 薰衣草
            {"#E09B3D", "#C07D28"},  // 暖橘金
            {"#5B8FA8", "#3D6E87"},  // 雾霾蓝
            {"#7BAE7F", "#5A8F5E"},  // 抹茶绿
    };

    private static int[] currentScheme = null; // {primary, primaryDark}

    /**
     * App 启动时调用一次，随机选一套
     */
    public static void randomize() {
        String[] scheme = SCHEMES[new Random().nextInt(SCHEMES.length)];
        currentScheme = new int[]{
                Color.parseColor(scheme[0]),
                Color.parseColor(scheme[1])
        };
    }

    public static int getPrimary() {
        return currentScheme != null ? currentScheme[0] : Color.parseColor("#8B9EB7");
    }

    public static int getPrimaryDark() {
        return currentScheme != null ? currentScheme[1] : Color.parseColor("#6B7F96");
    }
}