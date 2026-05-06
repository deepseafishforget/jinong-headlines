package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.ProductDao;

public class AddProductActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        EditText etName = findViewById(R.id.et_product_name);
        EditText etPrice = findViewById(R.id.et_product_price);
        EditText etDesc = findViewById(R.id.et_product_desc);
        Button btnAdd = findViewById(R.id.btn_add_product);

        findViewById(R.id.btn_back).setOnClickListener(v -> onBackPressed());

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "请输入商品名称", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(priceStr)) {
                Toast.makeText(this, "请输入价格", Toast.LENGTH_SHORT).show();
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    Toast.makeText(this, "价格必须大于0", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "请输入有效的价格", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(desc)) {
                desc = "暂无描述";
            }

            ProductDao dao = new ProductDao(this);
            long id = dao.insertProduct(name, price, desc);

            if (id > -1) {
                Toast.makeText(this, "添加成功！", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "添加失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
