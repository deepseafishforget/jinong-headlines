package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;

public class AgreementActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agreement);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }
}
