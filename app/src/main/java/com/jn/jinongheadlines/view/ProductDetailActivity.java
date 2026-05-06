package com.jn.jinongheadlines.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.bean.Order;
import com.jn.jinongheadlines.bean.Product;
import com.jn.jinongheadlines.database.CartManager;
import com.jn.jinongheadlines.database.OrderDao;

public class ProductDetailActivity extends AppCompatActivity {

    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        product = (Product) getIntent().getSerializableExtra("product");
        if (product == null) {
            Toast.makeText(this, "商品信息加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView ivImage = findViewById(R.id.iv_product_image);
        TextView tvName = findViewById(R.id.tv_product_name);
        TextView tvPrice = findViewById(R.id.tv_product_price);
        TextView tvDesc = findViewById(R.id.tv_product_description);
        View btnAddCart = findViewById(R.id.btn_add_cart);
        View btnBuy = findViewById(R.id.btn_buy);
        View ivCartIcon = findViewById(R.id.iv_cart_icon);

        // 安全设置图片
        try {
            ivImage.setImageResource(product.getImageResId());
        } catch (Exception e) {
            ivImage.setImageResource(R.mipmap.ic_launcher);
        }

        tvName.setText(product.getName());
        tvDesc.setText(product.getDescription());
        tvPrice.setText(String.format("%.2f", product.getPrice()));

        btnAddCart.setOnClickListener(v -> {
            CartManager.getInstance(this).addProductToCart(product);
            Toast.makeText(this, "已加入购物车", Toast.LENGTH_SHORT).show();
        });

        // 立即购买 -> 生成订单
        btnBuy.setOnClickListener(v -> {
            OrderDao orderDao = new OrderDao(this);
            Order order = new Order(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    1,
                    product.getPrice(),
                    0, // 待发货
                    OrderDao.getCurrentTimeStr()
            );
            long result = orderDao.insertOrder(order);
            if (result > -1) {
                Toast.makeText(this, "下单成功！已加入我的订单", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "下单失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });

        ivCartIcon.setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
        });
    }
}
