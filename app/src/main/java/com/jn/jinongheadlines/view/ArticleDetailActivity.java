package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.bean.Article;

public class ArticleDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);

        Article article = (Article) getIntent().getSerializableExtra("article");
        if (article == null) {
            Toast.makeText(this, "文章信息加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvTitle = findViewById(R.id.tv_article_title);
        TextView tvAuthor = findViewById(R.id.tv_article_author);
        TextView tvTime = findViewById(R.id.tv_article_time);
        TextView tvContent = findViewById(R.id.tv_article_content);

        tvTitle.setText(article.getTitle());
        tvAuthor.setText(article.getAuthor());
        tvTime.setText(article.getPublishTime());
        tvContent.setText(article.getContent());
    }
}
