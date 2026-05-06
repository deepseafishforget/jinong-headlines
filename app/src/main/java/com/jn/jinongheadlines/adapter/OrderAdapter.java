package com.jn.jinongheadlines.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.bean.Order;
import com.jn.jinongheadlines.database.OrderDao;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnReturnListener returnListener;

    public interface OnReturnListener {
        void onReturn(int orderId, String productName);
    }

    public OrderAdapter(Context context, List<Order> orderList, OnReturnListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.returnListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.tvOrderId.setText("订单 #" + order.getId());
        holder.tvProductName.setText(order.getProductName());
        holder.tvQuantity.setText("x" + order.getQuantity());
        holder.tvPrice.setText(String.format("¥%.2f", order.getTotalPrice()));
        holder.tvTime.setText(order.getCreateTime());
        holder.tvStatus.setText(order.getStatusText());

        // 根据状态设置颜色
        int statusColor = getStatusColor(order.getStatus());
        holder.tvStatus.setTextColor(statusColor);

        // 退货按钮点击
        holder.btnReturn.setOnClickListener(v -> {
            if (returnListener != null) {
                returnListener.onReturn(order.getId(), order.getProductName());
            }
        });
    }

    @Override
    public int getItemCount() { return orderList.size(); }

    /**
     * 移除指定位置的订单（退货后调用）
     */
    public void removeOrder(int position) {
        orderList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, orderList.size());
    }

    private int getStatusColor(int status) {
        switch (status) {
            case 0: return 0xFFFF9800; // 橙色-待发货
            case 1: return 0xFF4CAF50; // 绿色-已发货
            case 2: return 0xFF757575; // 灰色-已完成
            default: return 0xFF757575;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId;
        TextView tvStatus;
        TextView tvProductName;
        TextView tvQuantity;
        TextView tvPrice;
        TextView tvTime;
        TextView btnReturn;

        ViewHolder(View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvStatus = itemView.findViewById(R.id.tv_order_status);
            tvProductName = itemView.findViewById(R.id.tv_order_product_name);
            tvQuantity = itemView.findViewById(R.id.tv_order_quantity);
            tvPrice = itemView.findViewById(R.id.tv_order_price);
            tvTime = itemView.findViewById(R.id.tv_order_time);
            btnReturn = itemView.findViewById(R.id.btn_return);
        }
    }
}
