package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

enum class AuthScreen {
    CheckingNetwork,
    Offline,
    Login,
    SignUp,
    LoggedIn
}

class SocialViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SadaDatabase.getDatabase(application)
    private val repository = SadaRepository(db.dao())

    private val sharedPrefsByContext = application.getSharedPreferences("sada_auth_prefs", Context.MODE_PRIVATE)

    private val _authScreen = MutableStateFlow(AuthScreen.CheckingNetwork)
    val authScreen: StateFlow<AuthScreen> = _authScreen.asStateFlow()

    init {
        performNetworkCheck()
    }

    fun checkInternetConnection(): Boolean {
        return try {
            val connectivityManager = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }

    fun performNetworkCheck(forceBypass: Boolean = false) {
        _authScreen.value = AuthScreen.CheckingNetwork
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000) // beautiful fluid transition delay
            val isConnected = forceBypass || checkInternetConnection()
            if (isConnected) {
                val registeredEmailOrPhone = sharedPrefsByContext.getString("reg_email_or_phone", null)
                val isLoggedIn = sharedPrefsByContext.getBoolean("is_logged_in", false)
                if (isLoggedIn) {
                    _authScreen.value = AuthScreen.LoggedIn
                } else if (registeredEmailOrPhone == null) {
                    _authScreen.value = AuthScreen.SignUp
                } else {
                    _authScreen.value = AuthScreen.Login
                }
            } else {
                _authScreen.value = AuthScreen.Offline
            }
        }
    }

    fun performSignUp(name: String, emailOrPhone: String, age: String, gender: String, pass: String): String? {
        if (name.isBlank() || emailOrPhone.isBlank() || age.isBlank() || gender.isBlank() || pass.isBlank()) {
            return if (isHausa.value) "Da Allah cika dukkan bayanan!" else "Please fill in all details!"
        }

        sharedPrefsByContext.edit()
            .putString("reg_email_or_phone", emailOrPhone)
            .putString("reg_password", pass)
            .putString("reg_name", name)
            .putString("reg_age", age)
            .putString("reg_gender", gender)
            .putBoolean("is_logged_in", true)
            .apply()

        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProfile(name = name, username = emailOrPhone.substringBefore("@"), bio = "Babban mamba na Sada Zumunta! 🌱")
        }

        _authScreen.value = AuthScreen.LoggedIn
        return null
    }

    fun performLogin(emailOrPhone: String, pass: String): String? {
        val regEmail = sharedPrefsByContext.getString("reg_email_or_phone", null)
        val regPass = sharedPrefsByContext.getString("reg_password", null)

        if (emailOrPhone.isBlank() || pass.isBlank()) {
            return if (isHausa.value) "Da Allah cika dukkan bayanan da ake buƙata!" else "Please fill in all required fields!"
        }
        if (emailOrPhone != regEmail || pass != regPass) {
            return if (isHausa.value) "Imel/Wayar tarho ko kalmar sirri ba daidai ba ce!" else "Incorrect email/phone number or password!"
        }

        sharedPrefsByContext.edit()
            .putBoolean("is_logged_in", true)
            .apply()

        _authScreen.value = AuthScreen.LoggedIn
        return null
    }

    fun performLogout() {
        sharedPrefsByContext.edit()
            .putBoolean("is_logged_in", false)
            .apply()
        _authScreen.value = AuthScreen.Login
    }

    fun goToSignUp() {
        _authScreen.value = AuthScreen.SignUp
    }

    fun goToLogin() {
        _authScreen.value = AuthScreen.Login
    }

    // Language state: true = Hausa, false = English
    private val _isHausa = MutableStateFlow(true)
    val isHausa: StateFlow<Boolean> = _isHausa.asStateFlow()

    // Active bottom tab: 0 = Feed, 1 = Groups, 2 = Notifications, 3 = Profile
    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    val profile = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val preferences = repository.allPreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _usePersonalizedFeed = MutableStateFlow(true)
    val usePersonalizedFeed = _usePersonalizedFeed.asStateFlow()

    val posts = combine(
        repository.allPosts,
        preferences,
        _usePersonalizedFeed
    ) { rawPosts, prefs, usePersonalization ->
        if (!usePersonalization) {
            rawPosts
        } else {
            rawPosts.sortedByDescending { post ->
                calculatePostScore(post, prefs)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val stories = repository.allStories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notifications = repository.allNotifications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current editing post draft text (to share across screens easily)
    private val _postDraft = MutableStateFlow("")
    val postDraft = _postDraft.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading = _aiLoading.asStateFlow()

    fun toggleFeedPersonalization() {
        _usePersonalizedFeed.value = !_usePersonalizedFeed.value
    }

    fun toggleFollowStatus(targetKey: String, displayName: String, currentlyFollowed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setPreferenceFollow(targetKey, displayName, !currentlyFollowed)
        }
    }

    fun boostInteractionManually(targetKey: String, displayName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.incrementInteractionScore(targetKey, displayName, 15)
        }
    }

    fun resetPreferences() {
        viewModelScope.launch(Dispatchers.IO) {
            val defaultAuthors = listOf(
                "@aisha_bello" to "Aisha Bello",
                "@ibrahim_malam" to "Malam Ibrahim",
                "@tech_hausa" to "Tech Arena Hausa",
                "@kano_trade" to "Kasuwancin Kano"
            )
            val defaultTopics = listOf(
                "Fasaha" to "Fasaha (Tech)",
                "Kasuwanci" to "Kasuwanci (Market)",
                "Barkwanci" to "Barkwanci (Humor)"
            )
            for ((handle, name) in defaultAuthors) {
                repository.setPreferenceFollow("author:$handle", name, true)
                val current = db.dao().getPreferenceByKey("author:$handle")
                if (current != null) {
                    db.dao().insertOrUpdatePreference(current.copy(interactionCount = 5, isFollowed = true))
                }
            }
            for ((key, name) in defaultTopics) {
                repository.setPreferenceFollow("topic:$key", name, true)
                val current = db.dao().getPreferenceByKey("topic:$key")
                if (current != null) {
                    db.dao().insertOrUpdatePreference(current.copy(interactionCount = 3, isFollowed = true))
                }
            }
        }
    }

    fun calculatePostScore(post: PostEntity, prefs: List<PreferenceEntity>): Int {
        var score = 0
        
        // Pinned posts get a massive baseline advantage
        if (post.isPinned) {
            score += 500
        }
        
        // Check Author Preference
        val authorKey = "author:${post.authorHandle}"
        val authorPref = prefs.find { it.targetKey == authorKey }
        if (authorPref != null) {
            if (!authorPref.isFollowed) {
                // Massive penalty or filter out
                score -= 2000
            } else {
                score += 150 // Explicitly followed author
                score += authorPref.interactionCount * 12 // scale up interactions
            }
        } else {
            // Unregistered author starts neutral
            score += 40
        }
        
        // Check Topic/Group Preference
        if (post.groupName.isNotBlank()) {
            val topicClean = post.groupName.substringBefore(" (").trim()
            val topicKey = "topic:$topicClean"
            val topicPref = prefs.find { it.targetKey == topicKey }
            if (topicPref != null) {
                if (!topicPref.isFollowed) {
                    score -= 1500 // Unfollowed topic
                } else {
                    score += 80 // Explicitly followed group
                    score += topicPref.interactionCount * 10
                }
            }
        }
        
        // Add a small component for timestamp freshness (Time decay)
        val ageHours = (System.currentTimeMillis() - post.timestamp).coerceAtLeast(0) / 3600000.0
        val freshBonus = (100 - ageHours * 3).coerceAtLeast(0.0).toInt()
        score += freshBonus
        
        return score
    }

    fun toggleLanguage() {
        _isHausa.value = !_isHausa.value
    }

    fun setActiveTab(index: Int) {
        _activeTab.value = index
    }

    fun setPostDraft(text: String) {
        _postDraft.value = text
    }

    fun submitPost(content: String, groupName: String = "", bgStyle: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val prof = profile.value
            val author = prof?.name ?: "Mamba na Biyu"
            val handle = "@" + (prof?.username ?: "bako")
            
            val post = PostEntity(
                authorName = author,
                authorHandle = handle,
                content = content,
                groupName = groupName,
                imageBgColorHex = bgStyle
            )
            repository.insertPost(post)
            _postDraft.value = "" // clear draft
        }
    }

    fun toggleLike(postId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleLikePost(postId)
        }
    }

    fun addComment(postId: Int, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val prof = profile.value
            val authorName = prof?.name ?: "Bako"
            repository.insertComment(postId = postId, author = authorName, content = content)
        }
    }

    fun createStory(text: String, startHex: String, endHex: String) {
        if (text.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val name = profile.value?.name ?: "Ziyara"
            repository.insertStory(
                StoryEntity(
                    authorName = name,
                    bgGradientStart = startHex,
                    bgGradientEnd = endHex,
                    textContent = text
                )
            )
        }
    }

    fun saveProfile(name: String, username: String, bio: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProfile(name, username, bio)
        }
    }

    fun markNotificationsAsRead() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAllNotificationsAsRead()
        }
    }

    fun getComments(postId: Int): Flow<List<CommentEntity>> {
        return repository.getCommentsForPost(postId)
    }

    // Call Gemini to polish the text (Fassara ko Gyara da AI)
    fun enhanceContentWithAI(rawText: String, taskOption: String, onComplete: (String) -> Unit) {
        if (rawText.isBlank()) {
            onComplete("")
            return
        }

        _aiLoading.value = true
        viewModelScope.launch {
            val resolvedText = try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                // Check if API key is blank or matches placeholder
                if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                    // Fall back to local language processing
                    localSuggestiveEnhancement(rawText, taskOption)
                } else {
                    withContext(Dispatchers.IO) {
                        callGeminiApiRest(rawText, taskOption, apiKey)
                    }
                }
            } catch (e: Exception) {
                localSuggestiveEnhancement(rawText, taskOption)
            }
            _aiLoading.value = false
            onComplete(resolvedText)
        }
    }

    // Call the direct Gemini REST API
    private fun callGeminiApiRest(rawText: String, taskOption: String, apiKey: String): String {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        val systemInstruction = """
            You are a writing assistant inside "SadaZumunta", a beautiful Hausa and English social network application like Facebook.
            The user wants you to assist in writing or updating their social media post.
            
            Operation requested: '$taskOption' (could be 'polish' - translate and improve, 'humor' - add humor, 'formal' - make elegant).
            The language of input could be Hausa or English. You must reply fluently, matching the main language used or providing a highly natural bilingual touch.
            Make it sound like a natural, warm Facebook status post. Keep it concise, engaging, and friendly. 
            Do not write preambles, intros, explanations or quote wrappers. Output ONLY the rewritten text of the post itself.
        """.trimIndent()

        val rootJson = JSONObject()
        val contentsArray = JSONArray()
        val contentObject = JSONObject()
        val partsArray = JSONArray()
        val partObject = JSONObject()
        partObject.put("text", "Here is the post text I want you to assist with:\n\n$rawText")
        partsArray.put(partObject)
        contentObject.put("parts", partsArray)
        contentsArray.put(contentObject)
        rootJson.put("contents", contentsArray)

        // System Instruction Content
        val sysInstructObject = JSONObject()
        val sysPartsArray = JSONArray()
        val sysPartObject = JSONObject()
        sysPartObject.put("text", systemInstruction)
        sysPartsArray.put(sysPartObject)
        sysInstructObject.put("parts", sysPartsArray)
        rootJson.put("systemInstruction", sysInstructObject)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = rootJson.toString().toRequestBody(mediaType)

        // Use the recommended model: gemini-3.5-flash
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return "Error code: ${response.code}. Using fallback..."
                val responseBodyStr = response.body?.string() ?: return "No response"
                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    val partsArr = contentObj?.optJSONArray("parts")
                    if (partsArr != null && partsArr.length() > 0) {
                        return partsArr.getJSONObject(0).optString("text").trim()
                    }
                }
                return localSuggestiveEnhancement(rawText, taskOption)
            }
        } catch (e: IOException) {
            return localSuggestiveEnhancement(rawText, taskOption)
        }
    }

    // Local offline templates for robust support when key is not defined / network fails
    private fun localSuggestiveEnhancement(text: String, option: String): String {
        val emojis = listOf("✨", "🌟", "🔥", "🌍", "💖", "🙏", "🗣️")
        val emoji = emojis.random()
        val isHausaInput = text.contains("ka", ignoreCase = true) || 
                           text.contains("yana", ignoreCase = true) || 
                           text.contains("muna", ignoreCase = true) ||
                           text.contains("ku", ignoreCase = true) ||
                           text.contains("salamu", ignoreCase = true)

        return when (option) {
            "polish" -> {
                if (isHausaInput) {
                    "$text\n\n- Yanzu kwanan nan na fadada zumunci a kan wannan dandalin mai albarka! $emoji #SadaZumunta"
                } else {
                    "$text\n\n- Connecting and growing with beautiful minds here! $emoji #SadaZumunta"
                }
            }
            "humor" -> {
                if (isHausaInput) {
                    "$text 😂 (In ji tsohon zance wai 'in kaga rana, kace ga gaskiya!') $emoji #Barkwanci"
                } else {
                    "$text 😂 (Keep smiling, life is too short to worry about small bugs!) $emoji #GoodVibes"
                }
            }
            "formal" -> {
                if (isHausaInput) {
                    "Ina mika gaisuwa da girmamawa ga dukkan mambobi. Game da abinda nake tattaunawa:\n\n$text \n\nMadalla. Tag: #SadaZumunta"
                } else {
                    "Warm greetings to all members. Regarding my thoughts:\n\n$text\n\nSincerely. Tag: #SadaZumunta"
                }
            }
            else -> "$text $emoji"
        }
    }
}
