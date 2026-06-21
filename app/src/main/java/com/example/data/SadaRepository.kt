package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SadaRepository(private val dao: SocialDao) {

    val profile: Flow<ProfileEntity?> = dao.getProfile()
    val allPosts: Flow<List<PostEntity>> = dao.getAllPosts()
    val allStories: Flow<List<StoryEntity>> = dao.getAllStories()
    val allNotifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
    val allPreferences: Flow<List<PreferenceEntity>> = dao.getAllPreferences()

    fun getPostsByGroup(groupName: String): Flow<List<PostEntity>> = dao.getPostsByGroup(groupName)
    fun getPostById(postId: Int): Flow<PostEntity?> = dao.getPostById(postId)
    fun getCommentsForPost(postId: Int): Flow<List<CommentEntity>> = dao.getCommentsForPost(postId)

    init {
        // Run seed check in a background coroutine
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabaseIfEmpty()
        }
    }

    suspend fun insertPost(post: PostEntity) = dao.insertPost(post)
    suspend fun updatePost(post: PostEntity) = dao.updatePost(post)
    suspend fun deletePost(postId: Int) = dao.deletePostById(postId)

    suspend fun incrementInteractionScore(targetKey: String, displayName: String, delta: Int) {
        val existing = dao.getPreferenceByKey(targetKey)
        if (existing != null) {
            dao.insertOrUpdatePreference(existing.copy(
                interactionCount = existing.interactionCount + delta
            ))
        } else {
            dao.insertOrUpdatePreference(PreferenceEntity(
                targetKey = targetKey,
                displayName = displayName,
                isFollowed = true,
                interactionCount = delta
            ))
        }
    }

    suspend fun setPreferenceFollow(targetKey: String, displayName: String, isFollowed: Boolean) {
        val existing = dao.getPreferenceByKey(targetKey)
        if (existing != null) {
            dao.insertOrUpdatePreference(existing.copy(isFollowed = isFollowed))
        } else {
            dao.insertOrUpdatePreference(PreferenceEntity(
                targetKey = targetKey,
                displayName = displayName,
                isFollowed = isFollowed,
                interactionCount = 0
            ))
        }
    }

    suspend fun insertComment(postId: Int, author: String, content: String) {
        dao.insertComment(CommentEntity(postId = postId, authorName = author, content = content))
        // Increment commentsCount in post
        val posts = dao.getAllPosts().firstOrNull() ?: emptyList()
        posts.find { it.id == postId }?.let { post ->
            dao.updatePost(post.copy(commentsCount = post.commentsCount + 1))
            
            // Dynamic feed optimization: Boost weighting on commenting
            incrementInteractionScore("author:${post.authorHandle}", post.authorName, 12)
            if (post.groupName.isNotBlank()) {
                incrementInteractionScore("topic:${post.groupName}", post.groupName, 8)
            }
        }
    }

    suspend fun toggleLikePost(postId: Int) {
        val posts = dao.getAllPosts().firstOrNull() ?: emptyList()
        posts.find { it.id == postId }?.let { post ->
            val nowLiked = !post.isLiked
            val delta = if (nowLiked) 1 else -1
            dao.updatePost(post.copy(
                isLiked = nowLiked,
                likesCount = (post.likesCount + delta).coerceAtLeast(0)
            ))
            
            if (nowLiked) {
                // Dynamic feed optimization: Boost weighting on like
                incrementInteractionScore("author:${post.authorHandle}", post.authorName, 6)
                if (post.groupName.isNotBlank()) {
                    incrementInteractionScore("topic:${post.groupName}", post.groupName, 4)
                }

                dao.insertNotification(NotificationEntity(
                    title = "Sada zumunci 💖",
                    description = "Wani mamban kungiya ya danna alamar 'Ina so' a kan rubutunka.",
                    iconType = "like",
                    targetPostId = postId
                ))
            }
        }
    }

    suspend fun updateProfile(name: String, username: String, bio: String) {
        val current = dao.getProfile().firstOrNull() ?: ProfileEntity(id = 1, username = username, name = name, bio = bio)
        dao.insertOrUpdateProfile(current.copy(name = name, username = username, bio = bio))
    }

    suspend fun insertStory(story: StoryEntity) {
        dao.insertStory(story)
    }

    suspend fun insertNotification(notification: NotificationEntity) {
        dao.insertNotification(notification)
    }

    suspend fun markAllNotificationsAsRead() {
        dao.markAllNotificationsAsRead()
    }

    private suspend fun seedDatabaseIfEmpty() {
        // Check if profile exists; if not, seed the initial app data structures
        val existingProfile = dao.getProfile().firstOrNull()
        if (existingProfile == null) {
            // Seed profile
            dao.insertOrUpdateProfile(
                ProfileEntity(
                    id = 1,
                    username = "issaisko_sada",
                    name = "Issa Isko",
                    bio = "Hanyar sada zumunta ita ce mafi kyawun hanyar zama abokan juna. Maraba da dandali na SadaZumunta! 🌍✨"
                )
            )

            // Seed stories
            val now = System.currentTimeMillis()
            dao.insertStory(StoryEntity(authorName = "Aisha Bello", bgGradientStart = "#1877F2", bgGradientEnd = "#00F2FE", textContent = "Sannunku da asabar! 👋😊", timestamp = now - 600000))
            dao.insertStory(StoryEntity(authorName = "Ibrahim Yakubu", bgGradientStart = "#F3555BFF", bgGradientEnd = "#F3AB3EFF", textContent = "Alhamdulillah don farin ciki! 🌱", timestamp = now - 1200000))
            dao.insertStory(StoryEntity(authorName = "Fatima Umar", bgGradientStart = "#9B51E0", bgGradientEnd = "#E051B8", textContent = "Zango na uku! Sabon shiri.. 🎉", timestamp = now - 1800000))
            dao.insertStory(StoryEntity(authorName = "Haruna Ali", bgGradientStart = "#11998e", bgGradientEnd = "#38ef7d", textContent = "Katsina muna isowa 🛣️🚗", timestamp = now - 2400000))

            // Seed posts with custom features
            val post1Id = dao.insertPost(
                PostEntity(
                    authorName = "Aisha Bello",
                    authorHandle = "@aisha_bello",
                    content = "Assalamu alaikum 'yan uwa maza da mata! 🌸 Fatan kowa yana cikin koshin lafiya da nishadi a wannan rana ta asabar. Ya kuke jin garinku yau? Zafi ko sanyi?",
                    likesCount = 12,
                    commentsCount = 3,
                    isPinned = true,
                    timestamp = now - 3600000
                )
            ).toInt()

            val post2Id = dao.insertPost(
                PostEntity(
                    authorName = "Malam Ibrahim",
                    authorHandle = "@ibrahim_malam",
                    content = "Ilmi makamin yaƙi ne da jahilci. Kada mu gajiya wajen neman sani da ilimantar da kawunanmu da na iyalanmu a duk inda muke. Alla bamu nasara.",
                    imageBgColorHex = "LINEAR_DEEP_BLUE", // Styled background post!
                    likesCount = 28,
                    commentsCount = 2,
                    timestamp = now - 7200000
                )
            ).toInt()

            val post3Id = dao.insertPost(
                PostEntity(
                    authorName = "Tech Arena Hausa",
                    authorHandle = "@tech_hausa",
                    content = "Babban Labari na Fasaha! Masana fasaha sun fito da sabon tsari na musayar ra'ayoyi da koyon na'ura kai da kai a harshen Hausa. Me kuke gani game da makomar tasirin AI a makarantunmu?",
                    groupName = "Fasaha (Tech)",
                    likesCount = 34,
                    commentsCount = 1,
                    timestamp = now - 10800000
                )
            ).toInt()

            val post4Id = dao.insertPost(
                PostEntity(
                    authorName = "Kasuwancin Kano",
                    authorHandle = "@kano_trade",
                    content = "Sabbin kayan makaranta don yara masu inganci da tsawon kwanaki sun iso shagunanmu na Kasuwar Kwari. Farashin jumloli da ragi na musamman don sabuwar shekara ta karatu!",
                    groupName = "Kasuwanci (Market)",
                    likesCount = 8,
                    commentsCount = 0,
                    timestamp = now - 14400000
                )
            ).toInt()

            // Seed comments for some posts
            dao.insertComment(CommentEntity(postId = post1Id, authorName = "Ibrahim Yakubu", content = "Amin wa alaikumussalam! Muna lafiya ras dundun kudi, garin namu dumi-dumi.", timestamp = now - 3400000))
            dao.insertComment(CommentEntity(postId = post1Id, authorName = "Zainab Aliyu", content = "Amin ya rabbi, barkarku da asabar. Anan Kaduna sanyi muke ji gaskiya.", timestamp = now - 3000000))
            dao.insertComment(CommentEntity(postId = post1Id, authorName = "Sani Abdullahi", content = "Fatan alheri a gareki Aisha Bello. Allah ya nuna mana abubuwan alheri.", timestamp = now - 2600000))

            dao.insertComment(CommentEntity(postId = post2Id, authorName = "Habiba Sani", content = "Gaskiya ne malam, Allah ya sa muna amfani da abinda muka sani.", timestamp = now - 6800000))
            dao.insertComment(CommentEntity(postId = post2Id, authorName = "Aliyu Yusuf", content = "Kyakkyawan tunani Ibrahim, jinjina gareka.", timestamp = now - 6200000))

            dao.insertComment(CommentEntity(postId = post3Id, authorName = "Bello Umar", content = "Hakan yana da kyau sosai don inganta harshenmu ga matasa.", timestamp = now - 9800000))

            // Seed notifications
            dao.insertNotification(NotificationEntity(title = "Sada zumunci 💖", description = "Fatima Abubakar ta danna 'Ina so' a kan rubutunka.", iconType = "like", targetPostId = post1Id, timestamp = now - 180000))
            dao.insertNotification(NotificationEntity(title = "Sharhi Sabo 💬", description = "Zainab Aliyu ta yi sharhi a kan rubutun asabar dinka.", iconType = "comment", targetPostId = post1Id, timestamp = now - 300000))
            dao.insertNotification(NotificationEntity(title = "Kasancewa Taru 👥", description = "An amince da bukatarka ta shiga rukunin 'Kasuwanci'", iconType = "group", targetPostId = post4Id, timestamp = now - 600000))

            // Seed initial personalization Preferences (followed by default, with starting sample interaction values)
            dao.insertOrUpdatePreference(PreferenceEntity("author:@aisha_bello", "Aisha Bello", isFollowed = true, interactionCount = 12))
            dao.insertOrUpdatePreference(PreferenceEntity("author:@ibrahim_malam", "Malam Ibrahim", isFollowed = true, interactionCount = 8))
            dao.insertOrUpdatePreference(PreferenceEntity("author:@tech_hausa", "Tech Arena Hausa", isFollowed = true, interactionCount = 15))
            dao.insertOrUpdatePreference(PreferenceEntity("author:@kano_trade", "Kasuwancin Kano", isFollowed = true, interactionCount = 4))
            
            dao.insertOrUpdatePreference(PreferenceEntity("topic:Fasaha", "Fasaha (Tech)", isFollowed = true, interactionCount = 6))
            dao.insertOrUpdatePreference(PreferenceEntity("topic:Kasuwanci", "Kasuwanci (Market)", isFollowed = true, interactionCount = 3))
            dao.insertOrUpdatePreference(PreferenceEntity("topic:Barkwanci", "Barkwanci (Humor)", isFollowed = true, interactionCount = 1))
        }
    }
}
