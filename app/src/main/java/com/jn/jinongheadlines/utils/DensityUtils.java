package com.jn.jinongheadlines.utils;

import android.content.Context;

/**
 * 尺寸密度工具类 - dp/sp 与 px 的相互转换
 */
public class DensityUtils {

    private DensityUtils() {}

    /** dp 转 px */
    public static int dp2px(Context context, float dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** px 转 dp */
    public static int px2dp(Context context, float px) {
        return (int) (px / context.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** sp 转 px */
    public static int sp2px(Context context, float sp) {
        return (int) (sp * context.getResources().getDisplayMetrics().scaledDensity + 0.5f);
    }

    /** px 转 sp */
    public static int px2sp(Context context, float px) {
        return (int) (px / context.getResources().getDisplayMetrics().scaledDensity + 0.5f);
    }

    /** 获取屏幕宽度(px) */
    public static int getScreenWidth(Context context) {
        return context.getResources().getDisplayMetrics().widthPixels;
    }

    /** 获取屏幕高度(px) */
    public static int getScreenHeight(Context context) {
        return context.getResources().getDisplayMetrics().heightPixels;
    }
}
