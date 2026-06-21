package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profiles")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val name: String,
    val bio: String,
    val avatarUrl: String = "", // empty means draw custom styled initials
    val coverColorHex: String = "#1877F2",
    val followersCount: Int = 248,
    val followingCount: Int = 180
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorHandle: String,
    val authorAvatarUrl: String = "",
    val content: String,
    val imageUrl: String = "", // Optional image attachment
    val imageBgColorHex: String = "", // Optional Facebook-style text background color
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val groupName: String = "", // If posted in a specific group
    val isPinned: Boolean = false
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val authorName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorAvatarUrl: String = "",
    val bgGradientStart: String = "#1877F2",
    val bgGradientEnd: String = "#00A896",
    val textContent: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val iconType: String = "like", // like, comment, follow, group
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val targetPostId: Int = 0
)

@Dao
interface SocialDao {
    // Profiling
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: ProfileEntity)

    // Posts
    @Query("SELECT * FROM posts ORDER BY isPinned DESC, timestamp DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE groupName = :groupName ORDER BY timestamp DESC")
    fun getPostsByGroup(groupName: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :postId LIMIT 1")
    fun getPostById(postId: Int): Flow<PostEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity): Long

    @Update
    suspend fun updatePost(post: PostEntity)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePostById(postId: Int)

    // Comments
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: Int): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    // Stories
    @Query("SELECT * FROM stories ORDER BY timestamp DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    // Personalization Preferences
    @Query("SELECT * FROM personalized_preferences")
    fun getAllPreferences(): Flow<List<PreferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePreference(pref: PreferenceEntity)

    @Query("SELECT * FROM personalized_preferences WHERE targetKey = :key LIMIT 1")
    suspend fun getPreferenceByKey(key: String): PreferenceEntity?
}

@Entity(tableName = "personalized_preferences")
data class PreferenceEntity(
    @PrimaryKey val targetKey: String, // format "author:<handle>" or "topic:<groupName>"
    val displayName: String,
    val isFollowed: Boolean = true,     // true = followed, false = unfollowed
    val interactionCount: Int = 0      // weight incremented from user views, likes, comments
)

