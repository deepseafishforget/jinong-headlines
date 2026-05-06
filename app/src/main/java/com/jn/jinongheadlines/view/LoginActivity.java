package com.jn.jinongheadlines.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.UserHelper;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {
    private TextView mRegister;
    private EditText mStudentID;
    private EditText mPassword;
    private TextView mForgetPassword;
    private Button mLoginButton;
    private CheckBox mAutoLogin;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mRegister = findViewById(R.id.register);
        mStudentID  =findViewById(R.id.student_id_login);
        mPassword = findViewById(R.id.password_login);
        mForgetPassword = findViewById(R.id.forgetpassword);
        mLoginButton = findViewById(R.id.login_btn);
        mAutoLogin = findViewById(R.id.cb_auto_login);
        mLoginButton.setOnClickListener(this);
        mRegister.setOnClickListener(this);
        mForgetPassword.setOnClickListener(this);

        // 读取上次"自动登录"勾选状态
        boolean isAutoLoginEnabled = UserHelper.getInstance(this).isAutoLoginEnabled();
        mAutoLogin.setChecked(isAutoLoginEnabled);

        // 自动登录检测：只有勾选了"自动登录"且已有登录态 → 直接进入主页
        if (isAutoLoginEnabled) {
            String currentUser = UserHelper.getInstance(this).getCurrentAccount();
            if (currentUser != null && !currentUser.isEmpty()) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                return;
            }
        }

        Intent intent = getIntent();
        if (intent != null) {
            String studentid = intent.getStringExtra("studentid");
            String password = intent.getStringExtra("password");
            if (studentid != null) {
                mStudentID.setText(studentid);
            }
            if (password != null) {
                mPassword.setText(password);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id==R.id.register){
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.anim_in_right, R.anim.anim_out_left);
        }else if (id == R.id.forgetpassword){
            Intent intent = new Intent(LoginActivity.this,ForgetActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.anim_in_bottom, R.anim.anim_out_bottom);
        } else if (id == R.id.login_btn) {
            String studentId = mStudentID.getText().toString().trim();
            String password = mPassword.getText().toString().trim();

            // 非空校验
            if (studentId.isEmpty()) {
                Toast.makeText(LoginActivity.this, "请输入学号！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "请输入密码！", Toast.LENGTH_SHORT).show();
                return;
            }

            // 校验账号是否存在及密码是否正确
            UserHelper userHelper = UserHelper.getInstance(LoginActivity.this);
            UserHelper.AccountItem account = userHelper.getAccount(studentId);
            if (account == null) {
                Toast.makeText(LoginActivity.this, "该学号未注册！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!account.password.equals(password)) {
                Toast.makeText(LoginActivity.this, "密码错误，请重新输入！", Toast.LENGTH_SHORT).show();
                return;
            }

            // 登录成功
            userHelper.setCurrentAccount(studentId);
            // 保存"自动登录"勾选状态
            userHelper.setAutoLoginEnabled(mAutoLogin.isChecked());
            Toast.makeText(LoginActivity.this, "登录成功！", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }
}
