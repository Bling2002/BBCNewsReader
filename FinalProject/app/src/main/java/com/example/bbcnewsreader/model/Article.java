package com.example.bbcnewsreader.model;

/**
 * Article model for BBC RSS items.
 * Johny Dawahri - 041077284
 * Date: 2026-01-20
 */
public class Article {

    private long id;
    private String title;
    private String description;
    private String pubDate;
    private String link;

    public Article() {}

    public Article(String title, String description, String pubDate, String link) {
        this.title = title;
        this.description = description;
        this.pubDate = pubDate;
        this.link = link;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPubDate() { return pubDate; }
    public void setPubDate(String pubDate) { this.pubDate = pubDate; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    @Override
    public String toString() {
        return title; // ListView shows titles
    }
}
