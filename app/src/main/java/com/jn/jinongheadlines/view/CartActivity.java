package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.adapter.CartAdapter;
import com.jn.jinongheadlines.database.CartManager;
import com.jn.jinongheadlines.bean.Product;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartList;
    private LinearLayout emptyLayout;
    private CartAdapter adapter;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        rvCartList = findViewById(R.id.rv_cart_list);
        emptyLayout = findViewById(R.id.empty_layout);
        cartManager = CartManager.getInstance(this);

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCartList();
    }

    private void setupRecyclerView() {
        rvCartList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, cartManager.getCartProducts());
        rvCartList.setAdapter(adapter);
    }

    private void refreshCartList() {
        List<Product> products = cartManager.getCartProducts();
        if (products.isEmpty()) {
            rvCartList.setVisibility(View.GONE);
            if (emptyLayout != null) emptyLayout.setVisibility(View.VISIBLE);
        } else {
            rvCartList.setVisibility(View.VISIBLE);
            if (emptyLayout != null) emptyLayout.setVisibility(View.GONE);
            // 修复无效imageResId导致闪退
            for (Product p : products) {
                safeImageResId(p);
            }
            adapter = new CartAdapter(this, products);
            rvCartList.setAdapter(adapter);
        }
    }

    /**
     * 校验imageResId是否为有效drawable资源，无效则替换为默认图标
     */
    private void safeImageResId(Product product) {
        try {
            int resId = product.getImageResId();
            getResources().getDrawable(resId, getTheme());
        } catch (Exception e) {
            product.setImageResId(R.mipmap.ic_launcher);
        }
    }
}
