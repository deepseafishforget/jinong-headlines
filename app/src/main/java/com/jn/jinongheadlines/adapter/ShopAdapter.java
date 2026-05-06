package com.jn.jinongheadlines.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.bean.Product;
import java.util.List;

public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.ViewHolder> {

    private Context context;
    private List<Product> productList;
    private OnItemClickListener onItemClickListener;
    private OnDeleteListener onDeleteListener;
    private boolean isAdminMode = false; // 管理员模式

    public interface OnItemClickListener {
        void onItemClick(Product product, int position);
    }

    public interface OnDeleteListener {
        void onDelete(Product product, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void setOnDeleteListener(OnDeleteListener listener) {
        this.onDeleteListener = listener;
    }

    /**
     * 设置管理员模式（控制删除按钮显示）
     */
    public void setAdminMode(boolean adminMode) {
        this.isAdminMode = adminMode;
    }

    public ShopAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    /**
     * 更新数据列表
     */
    public void updateData(List<Product> newList) {
        this.productList = newList;
    }

    /**
     * 删除指定位置的数据
     */
    public void removeItem(int position) {
        if (position >= 0 && position < productList.size()) {
            productList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, productList.size() - position);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shop, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.ivProductImage.setImageResource(product.getImageResId());
        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText(String.format("¥%.2f", product.getPrice()));

        // 管理员模式下显示/隐藏删除按钮
        if (isAdminMode) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (onDeleteListener != null) {
                    onDeleteListener.onDelete(product, position);
                }
            });
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(product, position);
            }
        });
    }

    @Override
    public int getItemCount() { return productList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvProductPrice;
        Button btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.iv_product_image);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvProductPrice = itemView.findViewById(R.id.tv_product_price);
            btnDelete = itemView.findViewById(R.id.btn_delete_product);
        }
    }
}
