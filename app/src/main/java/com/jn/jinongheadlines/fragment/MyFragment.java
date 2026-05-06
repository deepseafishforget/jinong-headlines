package com.jn.jinongheadlines.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.UserHelper;
import com.jn.jinongheadlines.view.ArticleListActivity;
import com.jn.jinongheadlines.view.CartActivity;
import com.jn.jinongheadlines.view.OrderListActivity;
import com.jn.jinongheadlines.view.SettingsActivity;

public class MyFragment extends Fragment {

    private LinearLayout itemArticle, itemOrder, itemCart, itemSettings;
    private TextView tvUsername;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my, container, false);

        tvUsername = view.findViewById(R.id.tv_my_username);
        itemArticle = view.findViewById(R.id.item_my_article);
        itemOrder = view.findViewById(R.id.item_my_order);
        itemCart = view.findViewById(R.id.item_my_cart);
        itemSettings = view.findViewById(R.id.item_my_settings);

        // 显示当前登录用户的姓名
        String currentUser = UserHelper.getInstance(getContext()).getCurrentAccount();
        if (currentUser != null && !currentUser.isEmpty()) {
            UserHelper.AccountItem account = UserHelper.getInstance(getContext()).getAccount(currentUser);
            if (account != null && account.name != null && !account.name.isEmpty()) {
                tvUsername.setText(account.name);
            } else {
                tvUsername.setText(currentUser);
            }
        } else {
            tvUsername.setText("未登录");
        }

        // 我的文章 -> 跳转文章列表（普通模式，无删除）
        itemArticle.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), ArticleListActivity.class);
            intent.putExtra(ArticleListActivity.EXTRA_ADMIN_MODE, false);
            startActivity(intent);
        });

        // 我的订单 -> 跳转订单列表
        itemOrder.setOnClickListener(v ->
                startActivity(new Intent(getContext(), OrderListActivity.class)));

        // 购物车 -> 跳转购物车
        itemCart.setOnClickListener(v ->
                startActivity(new Intent(getContext(), CartActivity.class)));

        // 设置
        itemSettings.setOnClickListener(v ->
                startActivity(new Intent(getContext(), SettingsActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次返回页面刷新用户名（处理退出登录后场景）
        if (tvUsername != null) {
            String currentUser = UserHelper.getInstance(getContext()).getCurrentAccount();
            if (currentUser != null && !currentUser.isEmpty()) {
                UserHelper.AccountItem account = UserHelper.getInstance(getContext()).getAccount(currentUser);
                if (account != null && account.name != null && !account.name.isEmpty()) {
                    tvUsername.setText(account.name);
                } else {
                    tvUsername.setText(currentUser);
                }
            } else {
                tvUsername.setText("未登录");
            }
        }
    }
}
