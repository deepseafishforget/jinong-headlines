package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.adapter.OrderAdapter;
import com.jn.jinongheadlines.bean.Order;
import com.jn.jinongheadlines.database.OrderDao;

import java.util.List;

public class OrderListActivity extends AppCompatActivity {

    private RecyclerView rvOrderList;
    private LinearLayout emptyLayout;
    private OrderAdapter adapter;
    private OrderDao orderDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_list);

        rvOrderList = findViewById(R.id.rv_order_list);
        emptyLayout = findViewById(R.id.empty_layout);
        orderDao = new OrderDao(this);

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshOrders();
    }

    private void setupRecyclerView() {
        rvOrderList.setLayoutManager(new LinearLayoutManager(this));
        List<Order> orders = orderDao.getAllOrders();

        // 退货回调：删除订单并刷新列表
        adapter = new OrderAdapter(this, orders, (orderId, productName) -> {
            boolean success = orderDao.deleteOrder(orderId);
            if (success) {
                Toast.makeText(this, "已退货：" + productName, Toast.LENGTH_SHORT).show();
                refreshOrders();
            } else {
                Toast.makeText(this, "退货失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });

        rvOrderList.setAdapter(adapter);

        // 更新空状态显示
        updateEmptyState(orders.isEmpty());
    }

    private void refreshOrders() {
        List<Order> orders = orderDao.getAllOrders();
        adapter = new OrderAdapter(this, orders, (orderId, productName) -> {
            boolean success = orderDao.deleteOrder(orderId);
            if (success) {
                Toast.makeText(this, "已退货：" + productName, Toast.LENGTH_SHORT).show();
                refreshOrders();
            } else {
                Toast.makeText(this, "退货失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
        rvOrderList.setAdapter(adapter);
        updateEmptyState(orders.isEmpty());
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            rvOrderList.setVisibility(View.GONE);
            if (emptyLayout != null) emptyLayout.setVisibility(View.VISIBLE);
        } else {
            rvOrderList.setVisibility(View.VISIBLE);
            if (emptyLayout != null) emptyLayout.setVisibility(View.GONE);
        }
    }
}
