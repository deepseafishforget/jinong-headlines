package com.jn.jinongheadlines.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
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

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener {
    private TextView mBack;
    private TextView mBacktoLogin;
    private EditText mStudentID;
    private EditText mPassword;
    private EditText mConfimPassword;
    private Button mRegisterButton;
    private EditText mStudentName;
    private CheckBox cbAgreement;
    private TextView tvAgreement;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        mBack = findViewById(R.id.back);
        mBacktoLogin =findViewById(R.id.backtologin);
        mStudentID = findViewById(R.id.studentid);
        mPassword = findViewById(R.id.password);
        mConfimPassword = findViewById(R.id.confim_password);
        mRegisterButton = findViewById(R.id.register_btn);
        mStudentName = findViewById(R.id.student_name);
        cbAgreement = findViewById(R.id.cb_agreement);
        tvAgreement = findViewById(R.id.tv_agreement);

        // 设置用户协议超链接文本（"《用户协议》"可点击跳转）
        setupAgreementText();

        mBack.setOnClickListener(this);
        mBacktoLogin.setOnClickListener(this);
        mRegisterButton.setOnClickListener(this);
        tvAgreement.setOnClickListener(v -> startActivity(new Intent(RegisterActivity.this, AgreementActivity.class)));
    }

    /**
     * 设置用户协议超链接文本："《用户协议》"部分为可点击的绿色链接
     */
    private void setupAgreementText() {
        String fullText = "已阅读并同意《用户协议》";
        SpannableString span = new SpannableString(fullText);
        int start = fullText.indexOf("《用户协议》");
        int end = start + "《用户协议》".length();

        // 绿色高亮
        span.setSpan(new ForegroundColorSpan(0xFF4CAF50), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        // 点击跳转
        span.setSpan(new ClickableSpan() {
            @Override
            public void onClick(android.view.View widget) {
                startActivity(new Intent(RegisterActivity.this, AgreementActivity.class));
            }
        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        tvAgreement.setText(span);
        tvAgreement.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back || id == R.id.backtologin) {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(R.anim.anim_in_left, R.anim.anim_out_right);
        }else if (id == R.id.register_btn){
            // 获取输入框内容
            String studentId = mStudentID.getText().toString().trim();
            String studentName = mStudentName.getText().toString().trim();
            String password = mPassword.getText().toString().trim();
            String confirmPassword = mConfimPassword.getText().toString().trim();

            // 第一步：判断所有必填项是否为空
            if (studentId.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "学号不能为空！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (studentName.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "姓名不能为空！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "密码不能为空！", Toast.LENGTH_SHORT).show();
                return;
            }
            if (confirmPassword.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "确认密码不能为空！", Toast.LENGTH_SHORT).show();
                return;
            }

            // 第二步：判断密码长度
            if (password.length() < 6) {
                Toast.makeText(RegisterActivity.this, "密码至少6位！", Toast.LENGTH_SHORT).show();
                return;
            }

            // 第三步：判断两次密码是否一致
            if (!password.equals(confirmPassword)) {
                Toast.makeText(RegisterActivity.this, "两次密码输入不一致！", Toast.LENGTH_SHORT).show();
                return;
            }

            // 第四步：检查是否同意用户协议
            if (!cbAgreement.isChecked()) {
                Toast.makeText(RegisterActivity.this, "请先阅读并同意《用户协议》！", Toast.LENGTH_SHORT).show();
                return;
            }

            // 全部验证通过 → 保存账号，自动登录进入主页
            boolean saved = UserHelper.getInstance(this).addAccount(studentId, password, studentName, "");
            if (!saved) {
                Toast.makeText(RegisterActivity.this, "该学号已注册！", Toast.LENGTH_SHORT).show();
                return;
            }
            // 注册成功后自动登录：设置当前账号，直接进入主界面
            UserHelper.getInstance(this).setCurrentAccount(studentId);
            Toast.makeText(RegisterActivity.this, "注册成功！已自动登录", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }
}
