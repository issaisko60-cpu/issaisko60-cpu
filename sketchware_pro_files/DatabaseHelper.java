package com.example.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.models.Post;
import com.example.models.Profile;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "sada_zumunta_local.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_PROFILE = "user_profiles";
    private static final String TABLE_POSTS = "posts";

    // Common column names
    private static final String KEY_ID = "id";

    // Profile columns
    private static final String KEY_USERNAME = "username";
    private static final String KEY_NAME = "name";
    private static final String KEY_BIO = "bio";
    private static final String KEY_AVATAR_URL = "avatar_url";
    private static final String KEY_COVER_COLOR = "cover_color_hex";
    private static final String KEY_FOLLOWERS = "followers_count";
    private static final String KEY_FOLLOWING = "following_count";

    // Posts columns
    private static final String KEY_AUTHOR_NAME = "author_name";
    private static final String KEY_AUTHOR_HANDLE = "author_handle";
    private static final String KEY_AUTHOR_AVATAR = "author_avatar_url";
    private static final String KEY_CONTENT = "content";
    private static final String KEY_IMAGE_URL = "image_url";
    private static final String KEY_IMAGE_BG_COLOR = "image_bg_color_hex";
    private static final String KEY_TIMESTAMP = "timestamp";
    private static final String KEY_LIKES = "likes_count";
    private static final String KEY_COMMENTS = "comments_count";
    private static final String KEY_IS_LIKED = "is_liked";
    private static final String KEY_GROUP_NAME = "group_name";
    private static final String KEY_IS_PINNED = "is_pinned";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create profile table
        String CREATE_PROFILE_TABLE = "CREATE TABLE " + TABLE_PROFILE + "("
                + KEY_ID + " INTEGER PRIMARY KEY,"
                + KEY_USERNAME + " TEXT,"
                + KEY_NAME + " TEXT,"
                + KEY_BIO + " TEXT,"
                + KEY_AVATAR_URL + " TEXT,"
                + KEY_COVER_COLOR + " TEXT,"
                + KEY_FOLLOWERS + " INTEGER,"
                + KEY_FOLLOWING + " INTEGER" + ")";

        // Create posts table
        String CREATE_POSTS_TABLE = "CREATE TABLE " + TABLE_POSTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_AUTHOR_NAME + " TEXT,"
                + KEY_AUTHOR_HANDLE + " TEXT,"
                + KEY_AUTHOR_AVATAR + " TEXT,"
                + KEY_CONTENT + " TEXT,"
                + KEY_IMAGE_URL + " TEXT,"
                + KEY_IMAGE_BG_COLOR + " TEXT,"
                + KEY_TIMESTAMP + " INTEGER,"
                + KEY_LIKES + " INTEGER,"
                + KEY_COMMENTS + " INTEGER,"
                + KEY_IS_LIKED + " INTEGER," // SQLite stores boolean as 0 or 1
                + KEY_GROUP_NAME + " TEXT,"
                + KEY_IS_PINNED + " INTEGER" + ")";

        db.execSQL(CREATE_PROFILE_TABLE);
        db.execSQL(CREATE_POSTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFILE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_POSTS);
        onCreate(db);
    }

    // Insert or Update Profile
    public void saveProfile(Profile profile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ID, 1); // Only 1 active local user
        values.put(KEY_USERNAME, profile.getUsername());
        values.put(KEY_NAME, profile.getName());
        values.put(KEY_BIO, profile.getBio());
        values.put(KEY_AVATAR_URL, profile.getAvatarUrl());
        values.put(KEY_COVER_COLOR, profile.getCoverColorHex());
        values.put(KEY_FOLLOWERS, profile.getFollowersCount());
        values.put(KEY_FOLLOWING, profile.getFollowingCount());

        db.insertWithOnConflict(TABLE_PROFILE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    // Get Profile
    public Profile getProfile() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PROFILE, null, KEY_ID + "=?", new String[]{"1"}, null, null, null);

        Profile profile = null;
        if (cursor != null && cursor.moveToFirst()) {
            profile = new Profile();
            profile.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
            profile.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME)));
            profile.setName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)));
            profile.setBio(cursor.getString(cursor.getColumnIndexOrThrow(KEY_BIO)));
            profile.setAvatarUrl(cursor.getString(cursor.getColumnIndexOrThrow(KEY_AVATAR_URL)));
            profile.setCoverColorHex(cursor.getString(cursor.getColumnIndexOrThrow(KEY_COVER_COLOR)));
            profile.setFollowersCount(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_FOLLOWERS)));
            profile.setFollowingCount(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_FOLLOWING)));
            cursor.close();
        }
        db.close();
        return profile;
    }

    // Add Post
    public void addPost(Post post) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_AUTHOR_NAME, post.getAuthorName());
        values.put(KEY_AUTHOR_HANDLE, post.getAuthorHandle());
        values.put(KEY_AUTHOR_AVATAR, post.getAuthorAvatarUrl());
        values.put(KEY_CONTENT, post.getContent());
        values.put(KEY_IMAGE_URL, post.getImageUrl());
        values.put(KEY_IMAGE_BG_COLOR, post.getImageBgColorHex());
        values.put(KEY_TIMESTAMP, post.getTimestamp());
        values.put(KEY_LIKES, post.getLikesCount());
        values.put(KEY_COMMENTS, post.getCommentsCount());
        values.put(KEY_IS_LIKED, post.isLiked() ? 1 : 0);
        values.put(KEY_GROUP_NAME, post.getGroupName());
        values.put(KEY_IS_PINNED, post.isPinned() ? 1 : 0);

        db.insert(TABLE_POSTS, null, values);
        db.close();
    }

    // Get All Posts ordered by pinned first, then newest timestamp
    public List<Post> getAllPosts() {
        List<Post> postList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_POSTS + " ORDER BY " + KEY_IS_PINNED + " DESC, " + KEY_TIMESTAMP + " DESC";
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Post post = new Post();
                post.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                post.setAuthorName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_AUTHOR_NAME)));
                post.setAuthorHandle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_AUTHOR_HANDLE)));
                post.setAuthorAvatarUrl(cursor.getString(cursor.getColumnIndexOrThrow(KEY_AUTHOR_AVATAR)));
                post.setContent(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTENT)));
                post.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_URL)));
                post.setImageBgColorHex(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_BG_COLOR)));
                post.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TIMESTAMP)));
                post.setLikesCount(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_LIKES)));
                post.setCommentsCount(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_COMMENTS)));
                post.setLiked(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_IS_LIKED)) == 1);
                post.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_GROUP_NAME)));
                post.setPinned(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_IS_PINNED)) == 1);

                postList.add(post);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return postList;
    }
}
