package com.jn.jinongheadlines.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.fragment.MyFragment;
import com.jn.jinongheadlines.fragment.NewsFragment;
import com.jn.jinongheadlines.fragment.ShopFragment;

public class MainActivity extends AppCompatActivity {

    private Fragment currentFragment;
    private NewsFragment newsFragment;
    private ShopFragment shopFragment;
    private MyFragment myFragment;
    private LinearLayout nav1, nav2, nav3;
    private int currentNav = 1;

    // 未选中色 / 选中色
    private static final int COLOR_UNSELECTED = 0xFF666666;
    private static final int COLOR_SELECTED = 0xFF4CAF50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        nav1 = findViewById(R.id.nav_1);
        nav2 = findViewById(R.id.nav_2);
        nav3 = findViewById(R.id.nav_3);

        // 只创建默认的头条Fragment，其余按需懒加载
        newsFragment = new NewsFragment();

        nav1.setOnClickListener(v -> switchTab(1));
        nav2.setOnClickListener(v -> switchTab(2));
        nav3.setOnClickListener(v -> switchTab(3));

        // 登录后默认显示头条页
        switchTab(1);
    }

    /**
     * 切换Tab - 懒加载Fragment，避免启动卡顿
     */
    private void switchTab(int navIndex) {
        if (navIndex == currentNav && currentFragment != null) return;
        currentNav = navIndex;

        Fragment target;
        switch (navIndex) {
            case 2:
                if (shopFragment == null) shopFragment = new ShopFragment();
                target = shopFragment;
                break;
            case 3:
                if (myFragment == null) myFragment = new MyFragment();
                target = myFragment;
                break;
            default:
                target = newsFragment;
                break;
        }

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(R.anim.anim_fade_in, R.anim.anim_fade_out);
        transaction.replace(R.id.fragment_container, target);
        transaction.commitAllowingStateLoss();
        currentFragment = target;

        updateNavUI();
    }

    private void updateNavUI() {
        setNavSelected(nav1, R.id.tv_title1, currentNav == 1);
        setNavSelected(nav2, R.id.tv_title2, currentNav == 2);
        setNavSelected(nav3, R.id.tv_title3, currentNav == 3);
    }

    private void setNavSelected(LinearLayout navContainer, int tvId, boolean selected) {
        TextView tv = navContainer.findViewById(tvId);
        tv.setTextColor(selected ? COLOR_SELECTED : COLOR_UNSELECTED);
        tv.setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        tv.setTextSize(selected ? 12f : 11f);

        ImageView iv = null;
        for (int i = 0; i < navContainer.getChildCount(); i++) {
            View child = navContainer.getChildAt(i);
            if (child instanceof ImageView) {
                iv = (ImageView) child;
                break;
            }
        }
        if (iv != null) {
            iv.setAlpha(selected ? 1.0f : 0.5f);
        }
    }
}
