package com.jn.jinongheadlines.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.adapter.NewsAdapter;
import com.jn.jinongheadlines.bean.Article;
import com.jn.jinongheadlines.database.ArticleDao;
import java.util.ArrayList;
import java.util.List;

/**
 * 文章列表页（支持两种模式）：
 * - 普通模式：从"我的"页面进入，只读查看
 * - 管理员模式：从设置页进入，支持删除文章
 */
public class ArticleListActivity extends AppCompatActivity {

    public static final String EXTRA_ADMIN_MODE = "admin_mode";

    private RecyclerView rvArticleList;
    private ArticleDao articleDao;
    private NewsAdapter newsAdapter;
    private List<Article> articleData = new ArrayList<>();
    private boolean isAdminMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_list);

        // 从 Intent 判断是否为管理员模式
        isAdminMode = getIntent().getBooleanExtra(EXTRA_ADMIN_MODE, false);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isAdminMode ? "文章管理" : "我的文章");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvArticleList = findViewById(R.id.rv_article_list);
        articleDao = new ArticleDao(this);
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        articleData = articleDao.getAllArticles();
        if (newsAdapter != null) {
            newsAdapter.updateData(articleData);
            newsAdapter.notifyDataSetChanged();
        }
    }

    private void setupRecyclerView() {
        rvArticleList.setLayoutManager(new LinearLayoutManager(this));
        articleData = articleDao.getAllArticles();

        // 根据来源决定是否显示删除按钮
        newsAdapter = new NewsAdapter(this, articleData);
        newsAdapter.setAdminMode(isAdminMode);

        newsAdapter.setOnItemClickListener((article, position) -> {
            Intent intent = new Intent(this, ArticleDetailActivity.class);
            intent.putExtra("article", article);
            startActivity(intent);
        });

        // 管理员模式才启用删除
        if (isAdminMode) {
            newsAdapter.setOnDeleteListener((article, position) -> {
            new AlertDialog.Builder(ArticleListActivity.this)
                    .setTitle("确认删除")
                    .setMessage("确定要删除文章「" + article.getTitle() + "」吗？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        boolean ok = articleDao.deleteArticle(article.getId());
                        if (ok) {
                            Toast.makeText(ArticleListActivity.this, "已删除", Toast.LENGTH_SHORT).show();
                            newsAdapter.removeItem(position);
                        } else {
                            Toast.makeText(ArticleListActivity.this, "删除失败", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
        } // end isAdminMode

        rvArticleList.setAdapter(newsAdapter);

        // 空状态提示
        if (articleData.isEmpty()) {
            View emptyView = findViewById(R.id.tv_empty_article);
            if (emptyView != null) emptyView.setVisibility(View.VISIBLE);
        } else {
            View emptyView = findViewById(R.id.tv_empty_article);
            if (emptyView != null) emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
