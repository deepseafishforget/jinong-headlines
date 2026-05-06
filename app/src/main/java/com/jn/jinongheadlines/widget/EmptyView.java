package com.jn.jinongheadlines.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jn.jinongheadlines.R;

/**
 * 空状态/占位视图组件
 * 用于列表无数据、加载失败等场景的统一展示
 * 支持设置图标、文案和重试按钮
 */
public class EmptyView extends LinearLayout {

    private ImageView ivIcon;
    private TextView tvMessage;
    private View btnRetry;
    private TextView tvRetryText;

    public EmptyView(Context context) {
        this(context, null);
    }

    public EmptyView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public EmptyView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        setOrientation(VERTICAL);
        setGravity(android.view.Gravity.CENTER);
        setPadding(0, 80, 0, 80);

        LayoutInflater.from(context).inflate(R.layout.widget_empty_view, this, true);

        ivIcon = findViewById(R.id.ev_icon);
        tvMessage = findViewById(R.id.ev_message);
        btnRetry = findViewById(R.id.ev_retry_btn);
        tvRetryText = findViewById(R.id.ev_retry_text);

        // 默认隐藏
        setVisibility(GONE);
    }

    /** 显示空状态（仅图标+文案）*/
    public void showEmpty(int iconRes, String message) {
        ivIcon.setImageResource(iconRes);
        tvMessage.setText(message);
        btnRetry.setVisibility(GONE);
        setVisibility(VISIBLE);
    }

    /** 显示空状态（带重试按钮）*/
    public void showError(int iconRes, String message,
                           String retryText, OnClickListener listener) {
        ivIcon.setImageResource(iconRes);
        tvMessage.setText(message);
        if (retryText != null) {
            tvRetryText.setText(retryText);
        }
        btnRetry.setVisibility(VISIBLE);
        btnRetry.setOnClickListener(listener);
        setVisibility(VISIBLE);
    }

    /** 使用默认空数据图标显示 */
    public void showNoData(String message) {
        showEmpty(R.drawable.ic_empty_data, message);
    }

    /** 使用默认错误图标显示（带重试）*/
    public void showNetworkError(String retryText, OnClickListener listener) {
        showError(R.drawable.ic_error_network, "网络异常，请检查连接", retryText, listener);
    }

    /** 隐藏空状态视图 */
    public void hide() {
        setVisibility(GONE);
    }

    /** 是否正在展示 */
    public boolean isShowing() {
        return getVisibility() == VISIBLE;
    }

    @Override
    public void setVisibility(int visibility) {
        super.setVisibility(visibility);
    }
}
