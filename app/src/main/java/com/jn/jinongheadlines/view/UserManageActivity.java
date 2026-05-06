package com.jn.jinongheadlines.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.UserHelper;
import com.jn.jinongheadlines.database.UserHelper.AccountItem;

import java.util.List;

/**
 * 管理员用户管理页面 - 管理所有注册用户账号
 * 管理员可以查看、重置密码、删除任意用户的账号
 */
public class UserManageActivity extends AppCompatActivity {

    private LinearLayout userListContainer;
    private UserHelper userHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_manage);

        userListContainer = findViewById(R.id.user_manage_list);
        userHelper = UserHelper.getInstance(this);

        findViewById(R.id.btn_back).setOnClickListener(v -> onBackPressed());

        loadUserList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserList();
    }

    /**
     * 加载所有用户账号列表
     */
    private void loadUserList() {
        userListContainer.removeAllViews();

        List<AccountItem> accounts = userHelper.getAccountList();

        if (accounts.isEmpty()) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText("暂无注册用户");
            emptyTv.setTextSize(14f);
            emptyTv.setTextColor(Color.GRAY);
            emptyTv.setGravity(Gravity.CENTER);
            emptyTv.setPadding(0, 60, 0, 60);
            userListContainer.addView(emptyTv);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < accounts.size(); i++) {
            AccountItem acc = accounts.get(i);
            View itemView = inflater.inflate(R.layout.item_account, userListContainer, false);

            TextView tvName = itemView.findViewById(R.id.tv_account_name);
            tvName.setText(acc.toString());

            final String studentId = acc.studentId;
            final String displayName = acc.toString();
            String currentUser = userHelper.getCurrentAccount();
            final boolean isSelf = studentId.equals(currentUser);

            // 短按 → 修改该用户的密码
            itemView.setOnClickListener(v ->
                    showResetPasswordDialog(studentId, displayName));

            // 长按 → 删除/注销该用户账号
            itemView.setOnLongClickListener(v -> {
                if (isSelf) {
                    confirmDeactivateAccount(studentId, displayName);
                } else {
                    confirmDeleteAccount(studentId, displayName);
                }
                return true;
            });

            userListContainer.addView(itemView);

            // 分隔线（最后一项不加）
            if (i < accounts.size() - 1) {
                View divider = new View(this);
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(0xFFEEEEEE);
                LinearLayout.LayoutParams dp = (LinearLayout.LayoutParams) divider.getLayoutParams();
                dp.setMarginStart(54);
                divider.setLayoutParams(dp);
                userListContainer.addView(divider);
            }
        }
    }

    /**
     * 重置指定用户密码的对话框
     */
    private void showResetPasswordDialog(String studentId, String displayName) {
        // 使用简单的输入框让管理员输入新密码
        android.widget.EditText etNewPwd = new android.widget.EditText(this);
        etNewPwd.setHint("请输入新密码（至少6位）");
        etNewPwd.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        androidx.appcompat.app.AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("重置密码")
                .setMessage("为用户「" + displayName + "」设置新密码")
                .setView(etNewPwd)
                .setPositiveButton("确定", null)
                .setNegativeButton("取消", null);

        androidx.appcompat.app.AlertDialog dialog = builder.create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String newPwd = etNewPwd.getText().toString().trim();

                if (newPwd.length() < 6) {
                    Toast.makeText(UserManageActivity.this, "密码至少6位", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean ok = userHelper.changePassword(studentId, newPwd);
                if (ok) {
                    Toast.makeText(UserManageActivity.this,
                            "「" + displayName + "」的密码已重置", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(UserManageActivity.this, "重置失败，请重试", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    /**
     * 管理员确认注销自己的账号
     */
    private void confirmDeactivateAccount(String studentId, String displayName) {
        new AlertDialog.Builder(this)
                .setTitle("注销账号")
                .setMessage("确定要注销您的账号「" + displayName + "」吗？\n\n注销后该账号将被永久删除！")
                .setPositiveButton("确认注销", (d, w) -> {
                    boolean ok = userHelper.removeAccount(studentId);
                    if (ok) {
                        Toast.makeText(this, "账号已注销", Toast.LENGTH_SHORT).show();
                        userHelper.setCurrentAccount(null);
                        userHelper.setAdminMode(false);
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "注销失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 管理员确认删除其他用户账号
     */
    private void confirmDeleteAccount(String studentId, String displayName) {
        new AlertDialog.Builder(this)
                .setTitle("删除账号")
                .setMessage("确定要删除用户「" + displayName + "」吗？此操作不可恢复！")
                .setPositiveButton("删除", (d, w) -> {
                    boolean ok = userHelper.removeAccount(studentId);
                    if (ok) {
                        Toast.makeText(this, "已删除用户「" + displayName + "」", Toast.LENGTH_SHORT).show();
                        loadUserList(); // 刷新列表
                    } else {
                        Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
