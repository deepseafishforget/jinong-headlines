package com.jn.jinongheadlines.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences 工具类 - 封装常用的 SP 操作
 */
public class SPUtils {

    private static final String DEFAULT_NAME = "jinong_prefs";
    private static SharedPreferences sPrefs;

    private SPUtils() {}

    /** 获取默认 SharedPreferences 实例 */
    public static SharedPreferences getPrefs(Context context) {
        if (sPrefs == null) {
            sPrefs = context.getSharedPreferences(DEFAULT_NAME, Context.MODE_PRIVATE);
        }
        return sPrefs;
    }

    // ========== 存取操作 ==========

    public static void putString(Context context, String key, String value) {
        getPrefs(context).edit().putString(key, value).apply();
    }

    public static String getString(Context context, String key, String defaultValue) {
        return getPrefs(context).getString(key, defaultValue);
    }

    public static void putInt(Context context, String key, int value) {
        getPrefs(context).edit().putInt(key, value).apply();
    }

    public static int getInt(Context context, String key, int defaultValue) {
        return getPrefs(context).getInt(key, defaultValue);
    }

    public static void putBoolean(Context context, String key, boolean value) {
        getPrefs(context).edit().putBoolean(key, value).apply();
    }

    public static boolean getBoolean(Context context, String key, boolean defaultValue) {
        return getPrefs(context).getBoolean(key, defaultValue);
    }

    public static void putFloat(Context context, String key, float value) {
        getPrefs(context).edit().putFloat(key, value).apply();
    }

    public static float getFloat(Context context, String key, float defaultValue) {
        return getPrefs(context).getFloat(key, defaultValue);
    }

    public static void putLong(Context context, String key, long value) {
        getPrefs(context).edit().putLong(key, value).apply();
    }

    public static long getLong(Context context, String key, long defaultValue) {
        return getPrefs(context).getLong(key, defaultValue);
    }

    // ========== 删除/判断 ==========

    /** 移除某个 key */
    public static void remove(Context context, String key) {
        getPrefs(context).edit().remove(key).apply();
    }

    /** 是否包含某个 key */
    public static boolean contains(Context context, String key) {
        return getPrefs(context).contains(key);
    }

    /** 清空所有数据 */
    public static void clear(Context context) {
        getPrefs(context).edit().clear().apply();
    }
}
