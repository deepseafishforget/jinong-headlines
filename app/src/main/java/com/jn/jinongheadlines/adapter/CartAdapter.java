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
import com.jn.jinongheadlines.database.CartManager;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private Context context;
    private List<Product> productList;
    private CartManager cartManager;

    public CartAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.cartManager = CartManager.getInstance(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);

        // 安全设置图片资源，防止无效resId导致崩溃
        try {
            holder.ivProductImage.setImageResource(product.getImageResId());
        } catch (Exception e) {
            holder.ivProductImage.setImageResource(R.mipmap.ic_launcher);
        }

        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText(String.format("¥%.2f", product.getPrice()));
        holder.tvQuantity.setText(String.valueOf(product.getQuantity()));

        final int pos = position;
        final int productId = product.getId();

        holder.btnDecrease.setOnClickListener(v -> {
            int newQty = product.getQuantity() - 1;
            if (newQty <= 0) {
                cartManager.removeProductFromCart(productId);
                productList.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, productList.size());
            } else {
                cartManager.updateQuantity(productId, newQty);
                product.setQuantity(newQty);
                holder.tvQuantity.setText(String.valueOf(newQty));
            }
        });

        holder.btnIncrease.setOnClickListener(v -> {
            int newQty = product.getQuantity() + 1;
            cartManager.updateQuantity(productId, newQty);
            product.setQuantity(newQty);
            holder.tvQuantity.setText(String.valueOf(newQty));
        });
    }

    @Override
    public int getItemCount() { return productList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvProductPrice;
        TextView tvQuantity;
        Button btnDecrease;
        Button btnIncrease;

        ViewHolder(View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.iv_product_image);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvProductPrice = itemView.findViewById(R.id.tv_product_price);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            btnDecrease = itemView.findViewById(R.id.btn_decrease);
            btnIncrease = itemView.findViewById(R.id.btn_increase);
        }
    }
}
