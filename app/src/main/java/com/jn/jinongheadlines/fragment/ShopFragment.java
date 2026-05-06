package com.jn.jinongheadlines.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.adapter.ShopAdapter;
import com.jn.jinongheadlines.bean.Product;
import com.jn.jinongheadlines.database.DatabaseHelper;
import com.jn.jinongheadlines.database.ProductDao;
import com.jn.jinongheadlines.view.ProductDetailActivity;
import com.jn.jinongheadlines.widget.EmptyView;

import java.util.ArrayList;
import java.util.List;

public class ShopFragment extends Fragment {

    private static final String TAG = "ShopFragment";
    private RecyclerView rvProductList;
    private EmptyView emptyView;
    private List<Product> productList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shop, container, false);
        rvProductList = view.findViewById(R.id.rv_product_list);
        emptyView = view.findViewById(R.id.ev_shop_empty);
        loadData();
        return view;
    }

    private void loadData() {
        Context ctx = getContext();
        if (ctx == null) {
            Log.e(TAG, "getContext() 返回 null");
            return;
        }

        try {
            DatabaseHelper dbHelper = DatabaseHelper.getInstance(ctx);
            dbHelper.getReadableDatabase();

            ProductDao productDao = new ProductDao(ctx);
            productList = productDao.getAllProducts();

            if (productList.isEmpty()) {
                Log.w(TAG, "商品列表为空");
            } else {
                Log.i(TAG, "加载到 " + productList.size() + " 个商品");
            }
        } catch (Exception e) {
            Log.e(TAG, "加载商品数据失败", e);
        }

        setupRecyclerView();
    }

    private void setupRecyclerView() {
        Context ctx = getContext();
        if (ctx == null || rvProductList == null) return;

        // 普通商城页面：不显示删除按钮
        ShopAdapter adapter = new ShopAdapter(ctx, productList);
        adapter.setAdminMode(false);

        adapter.setOnItemClickListener((product, position) -> {
            Intent intent = new Intent(ctx, ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });

        rvProductList.setLayoutManager(new GridLayoutManager(ctx, 2));
        rvProductList.setAdapter(adapter);

        // 检查空状态
        checkEmptyState(productList);
    }

    /**
     * 检查列表是否为空，控制 EmptyView 的显示/隐藏
     */
    private void checkEmptyState(List<Product> data) {
        if (data.isEmpty()) {
            emptyView.showNoData("暂无商品");
            rvProductList.setVisibility(View.GONE);
        } else {
            emptyView.hide();
            rvProductList.setVisibility(View.VISIBLE);
        }
    }
}
