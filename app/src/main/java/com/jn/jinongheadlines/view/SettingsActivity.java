package com.jn.jinongheadlines.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.UserHelper;
import com.jn.jinongheadlines.database.UserHelper.AccountItem;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private LinearLayout accountListContainer;
    private Switch switchAdminMode;
    private View itemAddArticle, itemAddProduct, itemManageArticle, itemManageProduct, itemUserManage;
    private View btnDeactivateAccount;
    private UserHelper userHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        accountListContainer = findViewById(R.id.settings_account_list);
        switchAdminMode = findViewById(R.id.switch_admin_mode);
        itemAddArticle = findViewById(R.id.item_add_article);
        itemAddProduct = findViewById(R.id.item_add_product);
        itemManageArticle = findViewById(R.id.item_manage_article);
        itemManageProduct = findViewById(R.id.item_manage_product);
        itemUserManage = findViewById(R.id.item_user_manage);
        btnDeactivateAccount = findViewById(R.id.btn_deactivate_account);

        userHelper = UserHelper.getInstance(this);

        // 只加载当前登录用户的账号信息（用户只能看到和修改自己的账号）
        loadCurrentAccount();

        // 管理员模式开关
        boolean isAdmin = userHelper.isAdminMode();
        switchAdminMode.setChecked(isAdmin);
        updateAdminItemsVisibility(isAdmin);

        switchAdminMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            userHelper.setAdminMode(isChecked);
            updateAdminItemsVisibility(isChecked);
        });

        // 修改密码按钮
        findViewById(R.id.btn_change_password).setOnClickListener(v -> {
            String currentUser = userHelper.getCurrentAccount();
            if (currentUser == null || currentUser.isEmpty()) {
                Toast.makeText(this, "当前未登录", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            intent.putExtra("studentId", currentUser);
            startActivity(intent);
        });

        // 退出登录
        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("退出登录")
                    .setMessage("确定要退出当前账号吗？")
                    .setPositiveButton("退出", (dialog, which) -> {
                        userHelper.setCurrentAccount(null);
                        // 跳转登录页并清空任务栈
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        // 管理员功能入口
        itemAddArticle.setOnClickListener(v ->
                startActivity(new Intent(this, AddArticleActivity.class)));
        itemAddProduct.setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));
        itemManageArticle.setOnClickListener(v -> {
            Intent intent = new Intent(this, ArticleListActivity.class);
            intent.putExtra(ArticleListActivity.EXTRA_ADMIN_MODE, true);
            startActivity(intent);
        });
        itemManageProduct.setOnClickListener(v ->
                startActivity(new Intent(this, ProductManageActivity.class)));

        // 用户管理（管理员模式）- 管理所有用户账号
        itemUserManage.setOnClickListener(v ->
                startActivity(new Intent(this, UserManageActivity.class)));

        // 注销当前用户账号（普通用户操作自己的账号，在账号管理区域）
        btnDeactivateAccount.setOnClickListener(v -> {
            String currentUser = userHelper.getCurrentAccount();
            if (currentUser == null || currentUser.isEmpty()) {
                Toast.makeText(this, "当前未登录", Toast.LENGTH_SHORT).show();
                return;
            }
            UserHelper.AccountItem account = userHelper.getAccount(currentUser);
            String displayName = (account != null && account.name != null) ? account.name : currentUser;

            new AlertDialog.Builder(this)
                    .setTitle("注销账号")
                    .setMessage("确定要注销账号「" + displayName + "」吗？\n\n注销后该账号将被永久删除，所有关联数据将无法恢复！")
                    .setPositiveButton("确认注销", (dialog, which) -> {
                        boolean ok = userHelper.removeAccount(currentUser);
                        if (ok) {
                            Toast.makeText(this, "账号已注销", Toast.LENGTH_SHORT).show();
                            // 清除登录状态并跳转到登录页
                            userHelper.setCurrentAccount(null);
                            userHelper.setAdminMode(false);
                            Intent intent = new Intent(this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "注销失败，请重试", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCurrentAccount();
    }

    /**
     * 只加载当前登录用户的账号信息
     * 用户只能看到和修改自己的账号密码，无法操作其他账号
     */
    private void loadCurrentAccount() {
        accountListContainer.removeAllViews();

        String currentUser = userHelper.getCurrentAccount();

        if (currentUser == null || currentUser.isEmpty()) {
            // 未登录提示
            TextView emptyTv = new TextView(this);
            emptyTv.setText("当前未登录");
            emptyTv.setTextSize(14f);
            emptyTv.setTextColor(Color.GRAY);
            emptyTv.setGravity(Gravity.CENTER);
            emptyTv.setPadding(0, 40, 0, 40);
            accountListContainer.addView(emptyTv);
            return;
        }

        UserHelper.AccountItem account = userHelper.getAccount(currentUser);

        if (account == null) {
            // 账号数据异常提示
            TextView errorTv = new TextView(this);
            errorTv.setText("账号数据异常，请重新登录");
            errorTv.setTextSize(14f);
            errorTv.setTextColor(Color.GRAY);
            errorTv.setGravity(Gravity.CENTER);
            errorTv.setPadding(0, 40, 0, 40);
            accountListContainer.addView(errorTv);
            return;
        }

        // 显示当前用户账号项（仅此一项）
        LayoutInflater inflater = LayoutInflater.from(this);
        View itemView = inflater.inflate(R.layout.item_account, accountListContainer, false);

        TextView tvName = itemView.findViewById(R.id.tv_account_name);
        tvName.setText(account.toString());

        accountListContainer.addView(itemView);
    }

    private void updateAdminItemsVisibility(boolean show) {
        if (show) {
            itemUserManage.setVisibility(View.VISIBLE);
            itemAddArticle.setVisibility(View.VISIBLE);
            itemAddProduct.setVisibility(View.VISIBLE);
            itemManageArticle.setVisibility(View.VISIBLE);
            itemManageProduct.setVisibility(View.VISIBLE);
        } else {
            itemUserManage.setVisibility(View.GONE);
            itemAddArticle.setVisibility(View.GONE);
            itemAddProduct.setVisibility(View.GONE);
            itemManageArticle.setVisibility(View.GONE);
            itemManageProduct.setVisibility(View.GONE);
        }
    }
}
