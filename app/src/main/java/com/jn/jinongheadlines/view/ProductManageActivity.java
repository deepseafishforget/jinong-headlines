package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.adapter.ShopAdapter;
import com.jn.jinongheadlines.bean.Product;
import com.jn.jinongheadlines.database.ProductDao;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理员商品管理页（从设置→管理员模式→商品管理 进入）
 * 支持查看和删除商品
 */
public class ProductManageActivity extends AppCompatActivity {

    private RecyclerView rvProductList;
    private ProductDao productDao;
    private ShopAdapter shopAdapter;
    private List<Product> productList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_manage);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("商品管理");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvProductList = findViewById(R.id.rv_manage_product_list);
        productDao = new ProductDao(this);
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        productList = productDao.getAllProducts();
        if (shopAdapter != null) {
            shopAdapter.updateData(productList);
            shopAdapter.notifyDataSetChanged();
        }
    }

    private void setupRecyclerView() {
        rvProductList.setLayoutManager(new GridLayoutManager(this, 2));
        productList = productDao.getAllProducts();

        // 管理员模式始终开启，显示删除按钮
        shopAdapter = new ShopAdapter(this, productList);
        shopAdapter.setAdminMode(true);

        shopAdapter.setOnItemClickListener((product, position) -> {
            // 管理员模式下点击不跳转详情（可选：也可以跳转）
            Toast.makeText(ProductManageActivity.this, "点击了：" + product.getName(), Toast.LENGTH_SHORT).show();
        });

        // 删除回调
        shopAdapter.setOnDeleteListener((product, position) -> {
            new AlertDialog.Builder(ProductManageActivity.this)
                    .setTitle("确认删除")
                    .setMessage("确定要删除商品「" + product.getName() + "」吗？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        boolean ok = productDao.deleteProduct(product.getId());
                        if (ok) {
                            Toast.makeText(ProductManageActivity.this, "已删除", Toast.LENGTH_SHORT).show();
                            shopAdapter.removeItem(position);
                        } else {
                            Toast.makeText(ProductManageActivity.this, "删除失败", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        rvProductList.setAdapter(shopAdapter);

        // 空状态提示
        if (productList.isEmpty()) {
            View emptyView = findViewById(R.id.tv_empty_manage);
            if (emptyView != null) emptyView.setVisibility(View.VISIBLE);
        } else {
            View emptyView = findViewById(R.id.tv_empty_manage);
            if (emptyView != null) emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
