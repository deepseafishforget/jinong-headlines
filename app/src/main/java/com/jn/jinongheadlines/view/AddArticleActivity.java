package com.jn.jinongheadlines.view;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.database.ArticleDao;
import com.jn.jinongheadlines.database.DatabaseHelper;

import java.util.Locale;

public class AddArticleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_article);

        EditText etTitle = findViewById(R.id.et_article_title);
        EditText etAuthor = findViewById(R.id.et_article_author);
        EditText etSummary = findViewById(R.id.et_article_summary);
        EditText etContent = findViewById(R.id.et_article_content);
        Button btnPublish = findViewById(R.id.btn_publish_article);

        findViewById(R.id.btn_back).setOnClickListener(v -> onBackPressed());

        btnPublish.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String summary = etSummary.getText().toString().trim();
            String content = etContent.getText().toString().trim();

            if (TextUtils.isEmpty(title)) {
                Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(author)) {
                author = "管理员";
            }
            if (TextUtils.isEmpty(content)) {
                Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(summary)) {
                summary = content.length() > 60 ? content.substring(0, 60) + "..." : content;
            }

            ArticleDao dao = new ArticleDao(this);
            long id = dao.insertArticle(title, summary, author, content);

            if (id > -1) {
                Toast.makeText(this, "发布成功！", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "发布失败，请重试", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
