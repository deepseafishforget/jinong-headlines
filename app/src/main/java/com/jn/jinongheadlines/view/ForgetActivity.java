package com.jn.jinongheadlines.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.UserHelper;
import com.jn.jinongheadlines.database.UserHelper.AccountItem;

public class ForgetActivity extends AppCompatActivity implements View.OnClickListener {
    private TextView mBacktoLogin;
    private Button mResetPassword;
    private EditText mStudentID;
    private EditText mNewPassword;
    private EditText mConfirmPassword;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget);
        mBacktoLogin = findViewById(R.id.backtologin_forget);
        mResetPassword = findViewById(R.id.resetpassword);
        mStudentID = findViewById(R.id.studentid);
        mNewPassword = findViewById(R.id.newpassword);
        mConfirmPassword = findViewById(R.id.confim_password);
        mBacktoLogin.setOnClickListener(this);
        mResetPassword.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.backtologin_forget){
            Intent intent = new Intent(ForgetActivity.this,LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.anim_in_bottom, R.anim.anim_out_bottom);
        }else if (id == R.id.resetpassword){
            //获取输入框内容
            String studentId = mStudentID.getText().toString().trim();
            String newPwd = mNewPassword.getText().toString().trim();
            String confirmPwd = mConfirmPassword.getText().toString().trim();

            int flag = 0;

// 条件判断给flag赋值
            if (studentId.isEmpty()) {
                flag = 1;
            } else if (newPwd.isEmpty()) {
                flag = 2;
            } else if (confirmPwd.isEmpty()) {
                flag = 3;
            } else if (!newPwd.equals(confirmPwd)) {
                flag = 4;
            }

            // switch 多分支选择
            switch (flag) {
                case 1:
                    Toast.makeText(ForgetActivity.this, "学号不能为空！", Toast.LENGTH_SHORT).show();
                    break;
                case 2:
                    Toast.makeText(ForgetActivity.this, "新密码不能为空！", Toast.LENGTH_SHORT).show();
                    break;
                case 3:
                    Toast.makeText(ForgetActivity.this, "请确认新密码！", Toast.LENGTH_SHORT).show();
                    break;
                case 4:
                    Toast.makeText(ForgetActivity.this, "两次新密码输入不一致！", Toast.LENGTH_SHORT).show();
                    break;
                default:
                    // flag=0 全部校验通过 → 验证账号存在并重置密码
                    UserHelper userHelper = UserHelper.getInstance(ForgetActivity.this);
                    UserHelper.AccountItem account = userHelper.getAccount(studentId);
                    if (account == null) {
                        Toast.makeText(ForgetActivity.this, "该学号未注册，无法重置密码！", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    boolean ok = userHelper.updatePassword(studentId, newPwd);
                    if (ok) {
                        Toast.makeText(ForgetActivity.this, "密码重置成功，请重新登录！", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ForgetActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                        overridePendingTransition(R.anim.anim_in_bottom, R.anim.anim_out_bottom);
                    } else {
                        Toast.makeText(ForgetActivity.this, "密码重置失败，请稍后重试！", Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    }
}
