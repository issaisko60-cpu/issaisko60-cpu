package com.example.models;

public class Post {
    private int id;
    private String authorName;
    private String authorHandle;
    private String authorAvatarUrl;
    private String content;
    private String imageUrl;
    private String imageBgColorHex;
    private long timestamp;
    private int likesCount;
    private int commentsCount;
    private boolean isLiked;
    private String groupName;
    private boolean isPinned;

    public Post() {
    }

    public Post(int id, String authorName, String authorHandle, String content, long timestamp, int likesCount, int commentsCount) {
        this.id = id;
        this.authorName = authorName;
        this.authorHandle = authorHandle;
        this.content = content;
        this.timestamp = timestamp;
        this.likesCount = likesCount;
        this.commentsCount = commentsCount;
        this.imageUrl = "";
        this.imageBgColorHex = "";
        this.isLiked = false;
        this.groupName = "";
        this.isPinned = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorHandle() { return authorHandle; }
    public void setAuthorHandle(String authorHandle) { this.authorHandle = authorHandle; }

    public String getAuthorAvatarUrl() { return authorAvatarUrl; }
    public void setAuthorAvatarUrl(String authorAvatarUrl) { this.authorAvatarUrl = authorAvatarUrl; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getImageBgColorHex() { return imageBgColorHex; }
    public void setImageBgColorHex(String imageBgColorHex) { this.imageBgColorHex = imageBgColorHex; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public int getLikesCount() { return likesCount; }
    public void setLikesCount(int likesCount) { this.likesCount = likesCount; }

    public int getCommentsCount() { return commentsCount; }
    public void setCommentsCount(int commentsCount) { this.commentsCount = commentsCount; }

    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public boolean isPinned() { return isPinned; }
    public void setPinned(boolean pinned) { isPinned = pinned; }
}
