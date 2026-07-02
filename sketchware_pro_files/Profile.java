package com.example.models;

public class Profile {
    private int id;
    private String username;
    private String name;
    private String bio;
    private String avatarUrl;
    private String coverColorHex;
    private int followersCount;
    private int followingCount;

    public Profile() {
    }

    public Profile(int id, String username, String name, String bio) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.bio = bio;
        this.avatarUrl = "";
        this.coverColorHex = "#1877F2";
        this.followersCount = 248;
        this.followingCount = 180;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getCoverColorHex() { return coverColorHex; }
    public void setCoverColorHex(String coverColorHex) { this.coverColorHex = coverColorHex; }

    public int getFollowersCount() { return followersCount; }
    public void setFollowersCount(int followersCount) { this.followersCount = followersCount; }

    public int getFollowingCount() { return followingCount; }
    public void setFollowingCount(int followingCount) { this.followingCount = followingCount; }
}
