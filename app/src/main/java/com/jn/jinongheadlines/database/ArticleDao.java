package com.jn.jinongheadlines.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.jn.jinongheadlines.bean.Article;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ArticleDao {

    private static final String TAG = "ArticleDao";
    private DatabaseHelper dbHelper;

    public ArticleDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Article> getAllArticles() {
        List<Article> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABLE_ARTICLE,
                    null, null, null, null, null,
                    DatabaseHelper.ARTICLE_PUBLISH_TIME + " DESC");

            while (cursor.moveToNext()) {
                Article article = new Article();
                article.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_ID)));
                article.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_TITLE)));
                article.setSummary(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_SUMMARY)));
                article.setAuthor(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_AUTHOR)));
                article.setPublishTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_PUBLISH_TIME)));
                article.setContent(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_CONTENT)));
                list.add(article);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取文章列表失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public Article getArticleById(int id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABLE_ARTICLE,
                    null,
                    DatabaseHelper.ARTICLE_ID + "=?",
                    new String[]{String.valueOf(id)},
                    null, null, null);

            if (cursor.moveToNext()) {
                Article article = new Article();
                article.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_ID)));
                article.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_TITLE)));
                article.setSummary(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_SUMMARY)));
                article.setAuthor(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_AUTHOR)));
                article.setPublishTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_PUBLISH_TIME)));
                article.setContent(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ARTICLE_CONTENT)));
                return article;
            }
        } catch (Exception e) {
            Log.e(TAG, "获取文章详情失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    /**
     * 发布新文章（管理员功能）
     */
    public long insertArticle(String title, String summary, String author, String content) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.ARTICLE_TITLE, title);
            values.put(DatabaseHelper.ARTICLE_SUMMARY, summary);
            values.put(DatabaseHelper.ARTICLE_AUTHOR, author);
            values.put(DatabaseHelper.ARTICLE_CONTENT, content);
            values.put(DatabaseHelper.ARTICLE_PUBLISH_TIME,
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new java.util.Date()));
            return db.insert(DatabaseHelper.TABLE_ARTICLE, null, values);
        } catch (Exception e) {
            Log.e(TAG, "发布文章失败", e);
            return -1;
        }
    }

    /**
     * 删除文章（管理员功能）
     */
    public boolean deleteArticle(int id) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rows = db.delete(DatabaseHelper.TABLE_ARTICLE,
                    DatabaseHelper.ARTICLE_ID + "=?",
                    new String[]{String.valueOf(id)});
            return rows > 0;
        } catch (Exception e) {
            Log.e(TAG, "删除文章失败", e);
            return false;
        }
    }
}
