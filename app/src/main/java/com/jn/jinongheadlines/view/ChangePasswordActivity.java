package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.UserHelper;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etOldPwd, etNewPwd, etConfirmNewPwd;
    private Button btnSubmit;
    private UserHelper userHelper;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        etOldPwd = findViewById(R.id.et_old_password);
        etNewPwd = findViewById(R.id.et_new_password);
        etConfirmNewPwd = findViewById(R.id.et_confirm_new_password);
        btnSubmit = findViewById(R.id.btn_submit_change_pwd);

        userHelper = UserHelper.getInstance(this);
        studentId = getIntent().getStringExtra("studentId");

        findViewById(R.id.btn_back).setOnClickListener(v -> onBackPressed());

        btnSubmit.setOnClickListener(v -> {
            String oldPwd = etOldPwd.getText().toString().trim();
            String newPwd = etNewPwd.getText().toString().trim();
            String confirmPwd = etConfirmNewPwd.getText().toString().trim();

            if (TextUtils.isEmpty(oldPwd)) {
                Toast.makeText(this, "请输入原密码", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(newPwd) || newPwd.length() < 6) {
                Toast.makeText(this, "新密码至少6位", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPwd.equals(confirmPwd)) {
                Toast.makeText(this, "两次密码不一致", Toast.LENGTH_SHORT).show();
                return;
            }

            // 验证旧密码是否正确
            if (!userHelper.verifyPassword(studentId, oldPwd)) {
                Toast.makeText(this, "原密码错误", Toast.LENGTH_SHORT).show();
                return;
            }

            // 修改密码
            boolean success = userHelper.changePassword(studentId, newPwd);
            if (success) {
                Toast.makeText(this, "密码修改成功", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "修改失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
