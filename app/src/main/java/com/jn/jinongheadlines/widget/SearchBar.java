package com.jn.jinongheadlines.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jn.jinongheadlines.R;

/**
 * 自定义搜索栏组件
 * 包含搜索输入框 + 搜索按钮，支持监听搜索事件
 */
public class SearchBar extends LinearLayout {

    private EditText etInput;
    private TextView tvSearchBtn;
    private OnSearchListener searchListener;

    public SearchBar(Context context) {
        this(context, null);
    }

    public SearchBar(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SearchBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        LayoutInflater.from(context).inflate(R.layout.widget_search_bar, this, true);

        etInput = findViewById(R.id.et_search_input);
        tvSearchBtn = findViewById(R.id.tv_search_btn);

        initListeners();
    }

    private void initListeners() {
        // 点击搜索按钮
        tvSearchBtn.setOnClickListener(v -> performSearch());

        // 键盘搜索键
        etInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    /** 执行搜索回调 */
    private void performSearch() {
        String keyword = getSearchText();
        if (searchListener != null && !TextUtils.isEmpty(keyword)) {
            searchListener.onSearch(keyword);
        }
    }

    /** 获取当前输入的搜索关键词 */
    public String getSearchText() {
        return etInput.getText().toString().trim();
    }

    /** 设置提示文字 */
    public void setHint(String hint) {
        etInput.setHint(hint);
    }

    /** 设置搜索关键词 */
    public void setSearchText(String text) {
        etInput.setText(text);
    }

    /** 清空搜索内容 */
    public void clear() {
        etInput.setText("");
    }

    /** 获取输入框焦点 */
    public void requestFocusInput() {
        etInput.requestFocus();
    }

    /** 设置搜索监听 */
    public void setOnSearchListener(OnSearchListener listener) {
        this.searchListener = listener;
    }

    /** 搜索事件接口 */
    public interface OnSearchListener {
        void onSearch(String keyword);
    }
}
