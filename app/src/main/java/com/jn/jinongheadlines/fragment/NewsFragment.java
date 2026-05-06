package com.jn.jinongheadlines.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.adapter.NewsAdapter;
import com.jn.jinongheadlines.bean.Article;
import com.jn.jinongheadlines.database.ArticleDao;
import com.jn.jinongheadlines.database.DatabaseHelper;
import com.jn.jinongheadlines.view.ArticleDetailActivity;
import com.jn.jinongheadlines.widget.EmptyView;

import java.util.ArrayList;
import java.util.List;

public class NewsFragment extends Fragment {

    private static final String TAG = "NewsFragment";
    private RecyclerView rvNewsList;
    private EditText etSearch;
    private Button btnSearch;
    private EmptyView emptyView;
    private List<Article> articleList = new ArrayList<>();
    private List<Article> allArticleList = new ArrayList<>(); // 保存全部数据用于搜索
    private NewsAdapter newsAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news, container, false);
        rvNewsList = view.findViewById(R.id.rv_news_list);
        etSearch = view.findViewById(R.id.et_search_news);
        btnSearch = view.findViewById(R.id.btn_search_news);
        emptyView = view.findViewById(R.id.ev_news_empty);

        // 搜索按钮点击事件
        btnSearch.setOnClickListener(v -> performSearch());

        // 搜索框回车触发搜索
        etSearch.setOnEditorActionListener((v2, actionId, event) -> {
            performSearch();
            return true;
        });

        loadData();
        return view;
    }

    /**
     * 执行搜索过滤
     */
    private void performSearch() {
        String keyword = etSearch.getText().toString().trim();

        List<Article> result;
        if (TextUtils.isEmpty(keyword)) {
            // 关键词为空 → 显示全部数据
            result = allArticleList;
        } else {
            // 按关键词过滤：匹配标题或内容
            result = new ArrayList<>();
            for (Article article : allArticleList) {
                if ((article.getTitle() != null && article.getTitle().contains(keyword))
                        || (article.getContent() != null && article.getContent().contains(keyword))) {
                    result.add(article);
                }
            }
            Log.i(TAG, "搜索 \"" + keyword + "\" 匹配到 " + result.size() + " 条结果");
        }

        // 更新列表并控制空视图显示
        if (newsAdapter != null) {
            newsAdapter.updateData(result);
            newsAdapter.notifyDataSetChanged();
        }
        checkEmptyState(result, keyword);
    }

    /**
     * 检查列表是否为空，控制 EmptyView 的显示/隐藏
     */
    private void checkEmptyState(List<Article> data, String keyword) {
        if (data.isEmpty()) {
            String msg = TextUtils.isEmpty(keyword) ? "暂无文章" : "未找到与「" + keyword + "」相关的内容";
            emptyView.showNoData(msg);
            rvNewsList.setVisibility(View.GONE);
        } else {
            emptyView.hide();
            rvNewsList.setVisibility(View.VISIBLE);
        }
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

            ArticleDao articleDao = new ArticleDao(ctx);
            allArticleList = articleDao.getAllArticles(); // 保存全部数据
            articleList = new ArrayList<>(allArticleList); // 当前显示的数据
            Log.i(TAG, "加载到 " + articleList.size() + " 篇文章");
        } catch (Exception e) {
            Log.e(TAG, "加载文章数据失败", e);
        }

        setupRecyclerView();
    }

    private void setupRecyclerView() {
        Context ctx = getContext();
        if (ctx == null || rvNewsList == null) return;

        rvNewsList.setLayoutManager(new LinearLayoutManager(ctx));
        newsAdapter = new NewsAdapter(ctx, articleList);
        newsAdapter.setOnItemClickListener((article, position) -> {
            Intent intent = new Intent(ctx, ArticleDetailActivity.class);
            intent.putExtra("article", article);
            startActivity(intent);
        });
        rvNewsList.setAdapter(newsAdapter);

        // 初始化时也检查空状态
        checkEmptyState(articleList, "");
    }
}
