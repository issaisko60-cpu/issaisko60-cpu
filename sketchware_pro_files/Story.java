package com.example.models;

public class Story {
    private int id;
    private String authorName;
    private String avatarUrl;
    private boolean isLive;

    public Story() {
    }

    public Story(int id, String authorName, String avatarUrl, boolean isLive) {
        this.id = id;
        this.authorName = authorName;
        this.avatarUrl = avatarUrl;
        this.isLive = isLive;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public boolean isLive() { return isLive; }
    public void setLive(boolean live) { isLive = live; }
}
