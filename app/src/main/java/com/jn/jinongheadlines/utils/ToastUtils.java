package com.jn.jinongheadlines.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.Toast;

/**
 * Toast 工具类 - 统一 Toast 样式，避免重复创建
 */
public class ToastUtils {

    private static Toast sToast;

    private ToastUtils() {}

    /** 显示短消息 */
    public static void show(Context context, String msg) {
        if (context == null || TextUtils.isEmpty(msg)) return;
        cancel();
        sToast = Toast.makeText(context.getApplicationContext(), msg, Toast.LENGTH_SHORT);
        sToast.show();
    }

    /** 显示长消息 */
    public static void showLong(Context context, String msg) {
        if (context == null || TextUtils.isEmpty(msg)) return;
        cancel();
        sToast = Toast.makeText(context.getApplicationContext(), msg, Toast.LENGTH_LONG);
        sToast.show();
    }

    /** 取消当前 Toast */
    public static void cancel() {
        if (sToast != null) {
            sToast.cancel();
            sToast = null;
        }
    }
}
