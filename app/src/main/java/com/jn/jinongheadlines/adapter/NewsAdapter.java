package com.jn.jinongheadlines.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.bean.Article;
import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.ViewHolder> {

    private Context context;
    private List<Article> articleList;
    private OnItemClickListener onItemClickListener;
    private OnDeleteListener onDeleteListener;
    private boolean isAdminMode = false; // 管理员模式

    public interface OnItemClickListener {
        void onItemClick(Article article, int position);
    }

    public interface OnDeleteListener {
        void onDelete(Article article, int position);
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

    public NewsAdapter(Context context, List<Article> articleList) {
        this.context = context;
        this.articleList = articleList;
    }

    /**
     * 更新数据列表（用于搜索过滤等场景）
     */
    public void updateData(List<Article> newList) {
        this.articleList = newList;
    }

    /**
     * 删除指定位置的数据
     */
    public void removeItem(int position) {
        if (position >= 0 && position < articleList.size()) {
            articleList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, articleList.size() - position);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Article article = articleList.get(position);
        holder.tvTitle.setText(article.getTitle());
        holder.tvSummary.setText(article.getSummary());

        // 管理员模式下显示/隐藏删除按钮
        if (isAdminMode) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> {
                if (onDeleteListener != null) {
                    onDeleteListener.onDelete(article, position);
                }
            });
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(article, position);
            }
        });
    }

    @Override
    public int getItemCount() { return articleList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvSummary;
        Button btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvSummary = itemView.findViewById(R.id.tv_summary);
            btnDelete = itemView.findViewById(R.id.btn_delete_article);
        }
    }
}
