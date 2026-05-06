package com.jn.jinongheadlines.bean;

import java.io.Serializable;

public class Article implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String title;
    private String summary;
    private String author;
    private String publishTime;
    private String content;

    public Article() {}

    public Article(int id, String title, String summary, String author, String publishTime, String content) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.author = author;
        this.publishTime = publishTime;
        this.content = content;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublishTime() { return publishTime; }
    public void setPublishTime(String publishTime) { this.publishTime = publishTime; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
