package com.jn.jinongheadlines.base;

import android.os.Bundle;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.jn.jinongheadlines.R;

/**
 * Activity 基类 - 统一初始化、Toast、状态栏样式
 * 所有 Activity 建议继承此类以获得统一的行为
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected BaseActivity self;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        self = this;

        // 设置状态栏颜色
        Window window = getWindow();
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.primary_green));
    }

    /**
     * 显示短 Toast
     */
    public void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /**
     * 显示长 Toast
     */
    public void showToastLong(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    /**
     * 显示确认对话框
     */
    public void showConfirmDialog(String title, String message,
                                   String positiveText, String negativeText,
                                   OnDialogClickListener listener) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positiveText, (dialog, which) -> {
                    if (listener != null) listener.onPositiveClick();
                })
                .setNegativeButton(negativeText, (dialog, which) -> {
                    if (listener != null) listener.onNegativeClick();
                })
                .show();
    }

    /**
     * 简化版确认对话框（默认"确定"/"取消"）
     */
    public void showConfirmDialog(String title, String message,
                                   OnDialogClickListener listener) {
        showConfirmDialog(title, message, "确定", "取消", listener);
    }

    /**
     * 对话框点击回调接口
     */
    public interface OnDialogClickListener {
        void onPositiveClick();

        default void onNegativeClick() {}
    }
}
