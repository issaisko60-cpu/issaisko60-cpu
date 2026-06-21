package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SadaMainScreen(
    viewModel: SocialViewModel,
    modifier: Modifier = Modifier
) {
    val isHausa by viewModel.isHausa.collectAsStateWithLifecycle()
    val authScreen by viewModel.authScreen.collectAsStateWithLifecycle()

    if (authScreen != AuthScreen.LoggedIn) {
        Crossfade(targetState = authScreen, label = "auth_flow") { screen ->
            when (screen) {
                AuthScreen.CheckingNetwork -> CheckingNetworkView(isHausa = isHausa)
                AuthScreen.Offline -> OfflineView(
                    isHausa = isHausa,
                    onRetry = { viewModel.performNetworkCheck() },
                    onBypass = { viewModel.performNetworkCheck(forceBypass = true) }
                )
                AuthScreen.SignUp -> SignUpView(
                    isHausa = isHausa,
                    onSignUp = { name, email, age, gender, pass ->
                        viewModel.performSignUp(name, email, age, gender, pass)
                    },
                    onGoToLogin = { viewModel.goToLogin() },
                    viewModel = viewModel
                )
                AuthScreen.Login -> LoginView(
                    isHausa = isHausa,
                    onLogin = { email, pass ->
                        viewModel.performLogin(email, pass)
                    },
                    onGoToSignUp = { viewModel.goToSignUp() },
                    viewModel = viewModel
                )
                else -> {}
            }
        }
        return
    }

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()

    var selectedPostForComments by remember { mutableStateOf<PostEntity?>(null) }
    var showCreateStoryDialog by remember { mutableStateOf(false) }

    // Translations Dictionary
    val textFeed = if (isHausa) "Zaman Labari" else "News Feed"
    val textGroups = if (isHausa) "Rukunoni" else "Groups"
    val textNotifs = if (isHausa) "Sanarwa" else "Notifications"
    val textProfile = if (isHausa) "Asusu" else "Profile"
    val appTitle = "Sada Zumunta"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = appTitle,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 25.sp,
                        letterSpacing = (-0.5).sp
                    )
                },
                actions = {
                    // Search Action button styled exactly like design HTML circular bg-[#E1E2E8]
                    IconButton(
                        onClick = { /* Soft visual trigger */ },
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Settings / Language indicator styled similarly (rounded-full primaryContainer)
                    IconButton(
                        onClick = { viewModel.toggleLanguage() },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .testTag("language_toggle")
                    ) {
                        Text(
                            text = if (isHausa) "HA" else "EN",
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                listOf(
                    Triple(0, Icons.Filled.Home, Icons.Outlined.Home) to textFeed,
                    Triple(1, Icons.Filled.Groups, Icons.Outlined.Groups) to textGroups,
                    Triple(2, Icons.Filled.Notifications, Icons.Outlined.Notifications) to textNotifs,
                    Triple(3, Icons.Filled.Person, Icons.Outlined.Person) to textProfile
                ).forEach { (tabInfo, label) ->
                    val (index, filledIcon, outlinedIcon) = tabInfo
                    val isSelected = activeTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.setActiveTab(index) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) filledIcon else outlinedIcon,
                                contentDescription = label
                            )
                        },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = activeTab, label = "tab_transitions") { tabIndex ->
                when (tabIndex) {
                    0 -> FeedTab(
                        viewModel = viewModel,
                        posts = posts,
                        stories = stories,
                        profile = profile,
                        isHausa = isHausa,
                        onCommentClick = { selectedPostForComments = it },
                        onAddStoryClick = { showCreateStoryDialog = true }
                    )
                    1 -> GroupsTab(
                        viewModel = viewModel,
                        posts = posts,
                        isHausa = isHausa,
                        onCommentClick = { selectedPostForComments = it }
                    )
                    2 -> NotificationsTab(
                        viewModel = viewModel,
                        notifications = notifications,
                        posts = posts,
                        isHausa = isHausa,
                        onNotificationClick = { postId ->
                            val post = posts.find { it.id == postId }
                            if (post != null) {
                                selectedPostForComments = post
                            }
                        }
                    )
                    3 -> ProfileTab(
                        viewModel = viewModel,
                        profile = profile,
                        isHausa = isHausa
                    )
                }
            }

            // Bottom comments section slide-up sheet or dialog (Room-backed)
            if (selectedPostForComments != null) {
                CommentsDialog(
                    post = selectedPostForComments!!,
                    viewModel = viewModel,
                    isHausa = isHausa,
                    onDismiss = { selectedPostForComments = null }
                )
            }

            // Create story dialog
            if (showCreateStoryDialog) {
                CreateStoryDialog(
                    viewModel = viewModel,
                    isHausa = isHausa,
                    onDismiss = { showCreateStoryDialog = false }
                )
            }
        }
    }
}

// ==================== PROFILE QUICK ACCESS WIDGET ====================
@Composable
fun ProfileQuickAccessWidget(
    profile: ProfileEntity?,
    isHausa: Boolean,
    onProfileClick: () -> Unit
) {
    val dubaBayanai = if (isHausa) "Duba bayananka daki-daki" else "View your profile details"
    val defaultName = "Aliyu Usman"
    val displayName = profile?.name ?: defaultName

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clickable { onProfileClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Avatar matching HTML
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName.take(2).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = dubaBayanai,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // Arrow down indicator circle matching HTML bg-slate-100
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ==================== FEED SCREEN (Tab 0) ====================
@Composable
fun FeedTab(
    viewModel: SocialViewModel,
    posts: List<PostEntity>,
    stories: List<StoryEntity>,
    profile: ProfileEntity?,
    isHausa: Boolean,
    onCommentClick: (PostEntity) -> Unit,
    onAddStoryClick: () -> Unit
) {
    val postDraft by viewModel.postDraft.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val usePersonalizedFeedState = viewModel.usePersonalizedFeed.collectAsStateWithLifecycle()
    val usePersonalizedFeed = usePersonalizedFeedState.value
    val prefsState = viewModel.preferences.collectAsStateWithLifecycle()
    val prefs = prefsState.value
    var selectedColorStyle by remember { mutableStateOf("") }
    var showAiAssistSheet by remember { mutableStateOf(false) }

    val placeholderText = if (isHausa) "Me ke zuciyarka, ${profile?.name ?: "Mamba"}?" else "What's on your mind, ${profile?.name ?: "Member"}?"
    val textYada = if (isHausa) "Yada Rubutu" else "Share Post"
    val textCustomBg = if (isHausa) "Launin Rubutu" else "Post Color"
    val textNormalStyle = if (isHausa) "Fari" else "Plain"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("feed_column"),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // High Density Profile Quick Access Widget
        item {
            ProfileQuickAccessWidget(
                profile = profile,
                isHausa = isHausa,
                onProfileClick = { viewModel.setActiveTab(3) }
            )
        }

        // Facebook-style stories carousel header
        item {
            StoriesHeader(
                stories = stories,
                isHausa = isHausa,
                onAddStoryClick = onAddStoryClick
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Post Composer card with "Gyara da AI" integration
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatarCircle(
                            name = profile?.name ?: "Bako",
                            size = 40.dp,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = profile?.name ?: "Mamba",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "@" + (profile?.username ?: "bako"),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Input Text
                    val hasColoredBg = selectedColorStyle.isNotBlank()
                    val bgBrush = if (hasColoredBg) getGradientStyle(selectedColorStyle) else null

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (hasColoredBg) 140.dp else 90.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (hasColoredBg) {
                                    Modifier.background(brush = getGradientStyle(selectedColorStyle))
                                } else {
                                    Modifier.background(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                }
                            )
                            .padding(8.dp)
                    ) {
                        TextField(
                            value = postDraft,
                            onValueChange = { viewModel.setPostDraft(it) },
                            placeholder = {
                                Text(
                                    placeholderText,
                                    color = if (hasColoredBg) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outline,
                                    fontSize = if (hasColoredBg) 18.sp else 14.sp,
                                    textAlign = if (hasColoredBg) TextAlign.Center else TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = if (hasColoredBg) Color.White else MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = if (hasColoredBg) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = if (hasColoredBg) 18.sp else 15.sp,
                                fontWeight = if (hasColoredBg) FontWeight.Bold else FontWeight.Normal,
                                textAlign = if (hasColoredBg) TextAlign.Center else TextAlign.Start
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("composer_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Background color styling presets (resembling Facebook bg content)
                    Text(
                        text = textCustomBg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Plain option
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    if (selectedColorStyle.isBlank()) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
                                    CircleShape
                                )
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { selectedColorStyle = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        }

                        // Gradient 1 (Blue)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    if (selectedColorStyle == "LINEAR_DEEP_BLUE") MaterialTheme.colorScheme.primary else Color.Transparent,
                                    CircleShape
                                )
                                .background(getGradientStyle("LINEAR_DEEP_BLUE"))
                                .clickable { selectedColorStyle = "LINEAR_DEEP_BLUE" }
                        )
                        // Gradient 2 (Sunset)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    if (selectedColorStyle == "LINEAR_SUNSET") MaterialTheme.colorScheme.primary else Color.Transparent,
                                    CircleShape
                                )
                                .background(getGradientStyle("LINEAR_SUNSET"))
                                .clickable { selectedColorStyle = "LINEAR_SUNSET" }
                        )
                        // Gradient 3 (Magic Pink)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    if (selectedColorStyle == "LINEAR_MAGIC") MaterialTheme.colorScheme.primary else Color.Transparent,
                                    CircleShape
                                )
                                .background(getGradientStyle("LINEAR_MAGIC"))
                                .clickable { selectedColorStyle = "LINEAR_MAGIC" }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // AI ASSISTANT BUTTON
                        Button(
                            onClick = { showAiAssistSheet = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("ai_assist_button")
                        ) {
                            if (aiLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.tertiary, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                            } else {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = "AI",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (isHausa) "Gyara da AI" else "Polish with AI",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // SUBMIT POST
                        Button(
                            onClick = {
                                if (postDraft.isNotBlank()) {
                                    viewModel.submitPost(postDraft, bgStyle = selectedColorStyle)
                                    selectedColorStyle = ""
                                }
                            },
                            enabled = postDraft.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("submit_post_button")
                        ) {
                            Text(textYada, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Filter out group specific posts for the global feed, unless they are pinned
        val feedPosts = posts.filter { post ->
            val passesGroupConstraint = post.groupName.isBlank() || post.isPinned
            if (!passesGroupConstraint) return@filter false
            
            if (usePersonalizedFeed) {
                val score = viewModel.calculatePostScore(post, prefs)
                score > -500 // Exclude unfollowed author or topic (which yields score < -500)
            } else {
                true
            }
        }

        if (feedPosts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.CloudQueue,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isHausa) "Babu rubututtuka a halin yanzu." else "No posts found in the timeline.",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        } else {
            items(feedPosts, key = { it.id }) { post ->
                val score = if (usePersonalizedFeed) viewModel.calculatePostScore(post, prefs) else 0
                PostCardItem(
                    post = post,
                    scoreWeight = score,
                    isHausa = isHausa,
                    onLikeToggle = { viewModel.toggleLike(post.id) },
                    onCommentClick = { onCommentClick(post) }
                )
            }
        }
    }

    // AI Assist Dialog/Bottom sheet
    if (showAiAssistSheet) {
        Dialog(onDismissRequest = { showAiAssistSheet = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHausa) "Bakin AI Abokin Rubutu" else "Magic Writer AI Assist",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isHausa) "Zabi wani salon rubutu don inganta ko fassara ra'ayoyinka dake ciki." else "Select a writing vibe or let AI expand your draft beautifully.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    val options = listOf(
                        Triple("polish", if (isHausa) "Salo na Zamani (Modern)" else "Social Polish", Icons.Filled.StarHalf),
                        Triple("humor", if (isHausa) "Wasan Barkwanci (Funny)" else "Add Humor", Icons.Filled.TagFaces),
                        Triple("formal" , if (isHausa) "Cikin Girmamawa (Formal)" else "Professional Style", Icons.Filled.AccountBalance)
                    )

                    options.forEach { (optionKey, label, icon) ->
                        Button(
                            onClick = {
                                showAiAssistSheet = false
                                viewModel.enhanceContentWithAI(postDraft, optionKey) { enhanced ->
                                    viewModel.setPostDraft(enhanced)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { showAiAssistSheet = false }) {
                        Text(if (isHausa) "Soke" else "Cancel", color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

// ==================== STORIES HEADER CAROUSEL ====================
@Composable
fun StoriesHeader(
    stories: List<StoryEntity>,
    isHausa: Boolean,
    onAddStoryClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
                text = if (isHausa) "Labaran Mambobi" else "Member Stories",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // "Create Story" Card element
                item {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onAddStoryClick() }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (isHausa) "Yada Labari" else "Add Story",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp).padding(horizontal = 4.dp),
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Render seeded stories
                items(stories, key = { it.id }) { story ->
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(android.graphics.Color.parseColor(story.bgGradientStart)),
                                        Color(android.graphics.Color.parseColor(story.bgGradientEnd))
                                    )
                                )
                            )
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Mini Profile Initial
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White, CircleShape)
                                    .background(Color.White.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = story.authorName.take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }

                            // Story Message
                            Text(
                                text = story.textContent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Author Name
                            Text(
                                text = story.authorName,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== POST CARD COMPONENT ====================
@Composable
fun PostCardItem(
    post: PostEntity,
    isHausa: Boolean,
    onLikeToggle: () -> Unit,
    onCommentClick: () -> Unit,
    scoreWeight: Int = 0
) {
    val dateStr = SimpleDateFormat("h:mm a, d MMM", Locale.getDefault()).format(Date(post.timestamp))
    val likeBtnText = if (isHausa) "Ina so" else "Like"
    val commentBtnText = if (isHausa) "Sharhi" else "Comment"
    val isColored = post.imageBgColorHex.isNotBlank()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatarCircle(name = post.authorName, size = 42.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (post.groupName.isNotBlank()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "► ${post.groupName}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorHandle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "•", color = MaterialTheme.colorScheme.outline, fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = dateStr,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (post.isPinned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isHausa) "Gaba" else "Pinned",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    if (scoreWeight > 0) {
                        val badgeLabel = if (isHausa) "Zababbe" else "Prioritized"
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "$badgeLabel (+$scoreWeight)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // Body Content
            if (isColored) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(getGradientStyle(post.imageBgColorHex))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.content,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = post.content,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(horizontal = 14.dp).padding(bottom = 14.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Statistics Counts Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = Color(0xFFF3545D)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${post.likesCount}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Text(
                    text = "${post.commentsCount} $commentBtnText",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.clickable { onCommentClick() }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            // Interaction buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // LIKE ACTION
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onLikeToggle() }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLiked) Color(0xFFF3545D) else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = likeBtnText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (post.isLiked) Color(0xFFF3545D) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // COMMENT ACTION
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCommentClick() }
                        .padding(vertical = 12.dp)
                        .testTag("post_comment_trigger_${post.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = commentBtnText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ==================== GROUPS TAB (Tab 1) ====================
@Composable
fun GroupsTab(
    viewModel: SocialViewModel,
    posts: List<PostEntity>,
    isHausa: Boolean,
    onCommentClick: (PostEntity) -> Unit
) {
    val groups = listOf(
        "Kasuwanci (Market)" to "Siyayya da siyarwa a fadin kasar",
        "Fasaha (Tech)" to "Duk labaran sabuwar fasahar AI da wayoyi",
        "Barkwanci (Humor)" to "Tattaunawa da barkwanci na yau da kullum",
        "Kowa da Kowa" to "Bakin gaba daya na labaran gida"
    )

    var activeGroupFilter by remember { mutableStateOf("Kasuwanci (Market)") }
    val showDraftPostDialog = remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isHausa) "Rukunonin Zumunci" else "Special Interest Groups",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isHausa) "Shiga rukunoni don tattaunawa ta musamman" else "Join specialized spaces for specific threads",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Gorgeous High Density 2-column Grid Menu styling directly from HTML spec
                val gridItems = listOf(
                    Triple("Kasuwanci (Market)", "🛒", if (isHausa) "Siyayya & Siyarwa" else "Buy & Sell"),
                    Triple("Fasaha (Tech)", "💻", if (isHausa) "Fasaha & AI" else "Tech & AI"),
                    Triple("Barkwanci (Humor)", "🏘️", if (isHausa) "Barkwanci na Yau" else "Daily Humor"),
                    Triple("Kowa da Kowa", "👥", if (isHausa) "Duk Labarai" else "General Board")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gridItems.take(2).forEach { (groupName, emoji, description) ->
                            val isSelected = activeGroupFilter == groupName
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary 
                                                else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable { activeGroupFilter = groupName }
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(text = emoji, fontSize = 24.sp)
                                    Column {
                                        Text(
                                            text = groupName.substringBefore(" ("),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                                    else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = description,
                                            fontSize = 11.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) 
                                                    else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gridItems.drop(2).forEach { (groupName, emoji, description) ->
                            val isSelected = activeGroupFilter == groupName
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary 
                                                else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable { activeGroupFilter = groupName }
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(text = emoji, fontSize = 24.sp)
                                    Column {
                                        Text(
                                            text = groupName.substringBefore(" ("),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                                                    else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = description,
                                            fontSize = 11.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f) 
                                                    else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sub feed
        val groupSpecificPosts = if (activeGroupFilter == "Kowa da Kowa") {
            posts
        } else {
            posts.filter { it.groupName.startsWith(activeGroupFilter.substringBefore(" (")) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Group Banner Call-Action
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = activeGroupFilter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = groups.find { it.first == activeGroupFilter }?.second ?: "Tattaunawa a fadi daya",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showDraftPostDialog.value = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (isHausa) "Aiko Rubutu a Nan" else "Submit Inside Group",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (groupSpecificPosts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isHausa) "Babu rubutu tukuna a cikin wannan rukunin." else "No posts inside this group yet.",
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(groupSpecificPosts, key = { it.id }) { post ->
                    PostCardItem(
                        post = post,
                        isHausa = isHausa,
                        onLikeToggle = { viewModel.toggleLike(post.id) },
                        onCommentClick = { onCommentClick(post) }
                    )
                }
            }
        }
    }

    if (showDraftPostDialog.value) {
        var groupPostText by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showDraftPostDialog.value = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (isHausa) "Yi Rubutu a Rukunin $activeGroupFilter" else "Post In Group $activeGroupFilter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = groupPostText,
                        onValueChange = { groupPostText = it },
                        placeholder = { Text(if (isHausa) "Rubuta ra'ayinka a nan..." else "Type something...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showDraftPostDialog.value = false }) {
                            Text(if (isHausa) "Soke" else "Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (groupPostText.isNotBlank()) {
                                    viewModel.submitPost(groupPostText, groupName = activeGroupFilter.substringBefore(" ("))
                                    showDraftPostDialog.value = false
                                }
                            }
                        ) {
                            Text(if (isHausa) "Aika" else "Send")
                        }
                    }
                }
            }
        }
    }
}

// ==================== NOTIFICATIONS TAB (Tab 2) ====================
@Composable
fun NotificationsTab(
    viewModel: SocialViewModel,
    notifications: List<NotificationEntity>,
    posts: List<PostEntity>,
    isHausa: Boolean,
    onNotificationClick: (Int) -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.markNotificationsAsRead()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHausa) "Sanarwarku" else "Notifications Log",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isHausa) "Babu sabuwar sanarwa." else "You are all caught up!",
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(notifications, key = { it.id }) { notif ->
                    val dateStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(notif.timestamp))
                    val iconVector = when (notif.iconType) {
                        "like" -> Icons.Filled.Favorite
                        "comment" -> Icons.Filled.ChatBubble
                        "group" -> Icons.Filled.Groups
                        else -> Icons.Filled.Notifications
                    }
                    val iconColor = when (notif.iconType) {
                        "like" -> Color(0xFFF3545D)
                        "comment" -> Color(0xFF1877F2)
                        "group" -> Color(0xFF00A896)
                        else -> MaterialTheme.colorScheme.outline
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (notif.isRead) Color.Transparent else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
                            .clickable { onNotificationClick(notif.targetPostId) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(iconColor.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(iconVector, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = notif.description,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dateStr,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                }
            }
        }
    }
}

// ==================== PROFILE TAB (Tab 3) ====================
@Composable
fun ProfileTab(
    viewModel: SocialViewModel,
    profile: ProfileEntity?,
    isHausa: Boolean
) {
    var editMode by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf("") }
    var inputHandle by remember { mutableStateOf("") }
    var inputBio by remember { mutableStateOf("") }

    LaunchedEffect(profile) {
        profile?.let {
            inputName = it.name
            inputHandle = it.username
            inputBio = it.bio
        }
    }

    val textBiye = if (isHausa) "Masu Biye" else "Followers"
    val textBiyan = if (isHausa) "Masu Biya" else "Following"
    val textGyaraAsusu = if (isHausa) "Gyara Asusu" else "Edit Profile"
    val textAjiye = if (isHausa) "Ajiye Bayani" else "Save Changes"

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                // Background cover banner color
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF1877F2), Color(0xFF00A896))
                            )
                        )
                )

                // Overlapping Avatar center
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (0).dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .border(4.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (profile?.name ?: "B").take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!editMode) {
                    Text(
                        text = profile?.name ?: "Saminu Bello",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "@" + (profile?.username ?: "saminu_bello"),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = profile?.bio ?: "Babu bio tukuna.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Dynamic Stats Box
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${profile?.followersCount ?: 248}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(text = textBiye, fontSize = 12.sp, color = Color.Gray)
                        }
                        Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.LightGray))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${profile?.followingCount ?: 180}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(text = textBiyan, fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { editMode = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("edit_profile_btn")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(textGyaraAsusu)
                        }

                        OutlinedButton(
                            onClick = { viewModel.performLogout() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHausa) "Fita" else "Log Out")
                        }
                    }
                } else {
                    // Editable Sheet Form fields
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text(if (isHausa) "Cikakken Suna" else "Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = inputHandle,
                        onValueChange = { inputHandle = it },
                        label = { Text(if (isHausa) "Sunan Shiga (@)" else "Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = inputBio,
                        onValueChange = { inputBio = it },
                        label = { Text(if (isHausa) "Takaitaccen Labarinka" else "Biography") },
                        modifier = Modifier.fillMaxWidth().height(90.dp).padding(bottom = 16.dp)
                    )

                    Row {
                        TextButton(onClick = { editMode = false }) {
                            Text(if (isHausa) "Soke" else "Cancel")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = {
                                viewModel.saveProfile(inputName, inputHandle, inputBio)
                                editMode = false
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(textAjiye)
                        }
                    }
                }
            }
        }
    }
}

// ==================== SEED AVATAR CIRCLE AND GRADIENTS ====================
@Composable
fun ProfileAvatarCircle(
    name: String,
    size: androidx.compose.ui.unit.Dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp
) {
    val char = name.take(1).uppercase()
    val bgColors = listOf(
        Color(0xFF1877F2), // Blue
        Color(0xFF00A896), // Teal
        Color(0xFFF3545D), // Pink/Red
        Color(0xFF9B51E0), // Purple
        Color(0xFFF2994A)  // Orange
    )
    val colorIndex = name.length % bgColors.size
    val color = bgColors[colorIndex]

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = fontSize
        )
    }
}

fun getGradientStyle(styleName: String): Brush {
    return when (styleName) {
        "LINEAR_DEEP_BLUE" -> Brush.linearGradient(colors = listOf(Color(0xFF1877F2), Color(0xFF00A896)))
        "LINEAR_SUNSET" -> Brush.linearGradient(colors = listOf(Color(0xFFF857A6), Color(0xFFFF5858)))
        "LINEAR_MAGIC" -> Brush.linearGradient(colors = listOf(Color(0xFF92FE9D), Color(0xFF00C9FF)))
        else -> Brush.linearGradient(colors = listOf(Color(0xFF333333), Color(0xFF4f4f4f)))
    }
}

// ==================== COMMENTS MODAL SHEET (ROOM PERSISTED) ====================
@Composable
fun CommentsDialog(
    post: PostEntity,
    viewModel: SocialViewModel,
    isHausa: Boolean,
    onDismiss: () -> Unit
) {
    val commentsFlow = remember(post.id) { viewModel.getComments(post.id) }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var commentText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val titleText = if (isHausa) "Shashin Sharhi" else "Comments Section"
    val placeholderText = if (isHausa) "Rubuta sharhinka a nan..." else "Write a comment..."

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .padding(vertical = 12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header of comment dialog
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = titleText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("comments_dismiss_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                // Reference post content mini representation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            post.content,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Comments scroll list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("comments_list_container"),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    if (comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isHausa) "Babu sharhi tukuna. Ka zama na farko da zai fada!" else "No comments yet. Start the conversation!",
                                    color = Color.Gray,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(comments) { comment ->
                            val commDate = SimpleDateFormat("h:mm a, d MMM", Locale.getDefault()).format(Date(comment.timestamp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                    ProfileAvatarCircle(name = comment.authorName, size = 28.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(comment.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(commDate, fontSize = 10.sp, color = Color.Gray)
                                        }
                                        Text(
                                            comment.content,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Comment input box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text(placeholderText, fontSize = 14.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .testTag("comment_input_box"),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                viewModel.addComment(post.id, commentText)
                                commentText = ""
                                focusManager.clearFocus()
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("comment_submit_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

// ==================== STORY CREATION MODAL ====================
@Composable
fun CreateStoryDialog(
    viewModel: SocialViewModel,
    isHausa: Boolean,
    onDismiss: () -> Unit
) {
    var storyText by remember { mutableStateOf("") }
    val gradients = listOf(
        "#1877F2" to "#00F2FE", // Blue teal
        "#F3555B" to "#F3AB3E", // Sunset peach
        "#9B51E0" to "#E051B8", // Purple pink
        "#11998E" to "#38EF7D"  // Green emerald
    )
    var selectedGradIndex by remember { mutableStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = if (isHausa) "Raba Sabon Labari" else "Publish New Story",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Text body input inside story preview box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(android.graphics.Color.parseColor(gradients[selectedGradIndex].first)),
                                    Color(android.graphics.Color.parseColor(gradients[selectedGradIndex].second))
                                )
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TextField(
                        value = storyText,
                        onValueChange = { if (it.length <= 80) storyText = it },
                        placeholder = {
                            Text(
                                if (isHausa) "Me kake yi a yau?" else "What's happening?",
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Vibe colors
                Text(
                    text = if (isHausa) "Zabi Kalar Vibe" else "Select Accent Vibe",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gradients.forEachIndexed { i, gradientColors ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(
                                    2.dp,
                                    if (selectedGradIndex == i) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    CircleShape
                                )
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(android.graphics.Color.parseColor(gradientColors.first)),
                                            Color(android.graphics.Color.parseColor(gradientColors.second))
                                        )
                                    )
                                )
                                .clickable { selectedGradIndex = i }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isHausa) "Soke" else "Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (storyText.isNotBlank()) {
                                viewModel.createStory(
                                    storyText,
                                    gradients[selectedGradIndex].first,
                                    gradients[selectedGradIndex].second
                                )
                                onDismiss()
                            }
                        }
                    ) {
                        Text(if (isHausa) "Yada Labarin" else "Share Story")
                    }
                }
            }
        }
    }
}

// ==================== ALGORITHM SETTINGS PANEL ====================
@Composable
fun AlgorithmSettingsCard(
    viewModel: SocialViewModel,
    prefs: List<PreferenceEntity>,
    usePersonalizedFeed: Boolean,
    isHausa: Boolean
) {
    var isExpanded by remember { mutableStateOf(false) }
    
    val titleText = if (isHausa) "Daidaita Algorithm na Sada" else "Configure Feed Algorithm"
    val subtitleText = if (isHausa) "Zaba mambobi da rukunai don fifita rubutu a wajenka" else "Prioritize friends & topics in your personalized timeline"
    val enableLabel = if (isHausa) "Kunna Algorithm na Zababbu" else "Enable Smart Personalization"
    val sectionFriends = if (isHausa) "Abokanai (Friends)" else "Authors & Friends"
    val sectionGroups = if (isHausa) "Rukunoni (Topics)" else "Topics & Categories"
    val resetLabel = if (isHausa) "Sake Tsari" else "Reset Preferences"
    val boostLabel = if (isHausa) "Yawaita Hulda" else "Engage Score"
    val followLabel = if (isHausa) "Bi" else "Follow"
    val unfollowLabel = if (isHausa) "Cire" else "Unfollow"
    val activeLabel = if (isHausa) "Algorithmic Smart Feed na aiki!" else "Algorithmic Smart Feed is enabled!"

    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("algorithm_settings_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (usePersonalizedFeed) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (usePersonalizedFeed) primaryColor.copy(alpha = 0.4f) else Color(0xFFDEE2EB)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row with Switch to turn Personalization ON/OFF
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Algorithm",
                        tint = if (usePersonalizedFeed) primaryColor else Color.Gray,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (usePersonalizedFeed) activeLabel else subtitleText,
                            fontSize = 11.sp,
                            color = if (usePersonalizedFeed) primaryColor else MaterialTheme.colorScheme.outline
                        )
                    }
                }
                
                Switch(
                    checked = usePersonalizedFeed,
                    onCheckedChange = { viewModel.toggleFeedPersonalization() },
                    modifier = Modifier.testTag("personalization_switch")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Expand / Collapse trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isExpanded) {
                        if (isHausa) "Boye Tsari e-Daki ▴" else "Hide Detailed Weights ▴"
                    } else {
                        if (isHausa) "Gyara Musamman na Wayar Tarho ▾" else "Show Detailed Weights ▾"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFDEE2EB))
                Spacer(modifier = Modifier.height(8.dp))

                // Explain how interactions are automatically tracked
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (isHausa) {
                            "💡 Mu'amala kamar Like (+6) da Comments (+12) suna gina matsayin abokin nan da nan a kan dandalinka. Kuna iya dada kima anan."
                        } else {
                            "💡 Actions like Likes (+6) and Comments (+12) boost personalization weight dynamically. Engage manually below."
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 1. FRIENDS / AUTHORS SECTION
                Text(
                    text = sectionFriends,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                val defaultAuthors = listOf(
                    "@aisha_bello" to "Aisha Bello",
                    "@ibrahim_malam" to "Malam Ibrahim",
                    "@tech_hausa" to "Tech Arena Hausa",
                    "@kano_trade" to "Kasuwancin Kano"
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    defaultAuthors.forEach { (handle, name) ->
                        val authorKey = "author:$handle"
                        val match = prefs.find { it.targetKey == authorKey }
                        val isFollowed = match?.isFollowed ?: true
                        val intVal = match?.interactionCount ?: 0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProfileAvatarCircle(
                                        name = name,
                                        size = 24.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isFollowed) MaterialTheme.colorScheme.onSurface else Color.Gray
                                    )
                                }
                                Text(
                                    text = "$handle • " + (if (isHausa) "Hulda: " else "Interactions: ") + "$intVal",
                                    fontSize = 11.sp,
                                    color = if (isFollowed) primaryColor else Color.LightGray
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Boost interaction score manually
                                IconButton(
                                    onClick = { viewModel.boostInteractionManually(authorKey, name) },
                                    modifier = Modifier.size(28.dp),
                                    enabled = isFollowed
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TrendingUp,
                                        contentDescription = "Boost",
                                        tint = if (isFollowed) Color(0xFF00A896) else Color.LightGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Follow / Unfollow explicit Toggle
                                Button(
                                    onClick = { viewModel.toggleFollowStatus(authorKey, name, isFollowed) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                        contentColor = if (isFollowed) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (isFollowed) unfollowLabel else followLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. TOPICS / GROUPS SECTION
                Text(
                    text = sectionGroups,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                val defaultTopics = listOf(
                    "Fasaha" to "Fasaha (Tech/Science)",
                    "Kasuwanci" to "Kasuwanci (Business/Market)",
                    "Barkwanci" to "Barkwanci (Humor/Entertainment)"
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    defaultTopics.forEach { (key, title) ->
                        val topicKey = "topic:$key"
                        val match = prefs.find { it.targetKey == topicKey }
                        val isFollowed = match?.isFollowed ?: true
                        val intVal = match?.interactionCount ?: 0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isFollowed) MaterialTheme.colorScheme.onSurface else Color.Gray
                                )
                                Text(
                                    text = (if (isHausa) "Hulda: " else "Interaction Score: ") + "$intVal",
                                    fontSize = 11.sp,
                                    color = if (isFollowed) primaryColor else Color.LightGray
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Boost topic weight
                                IconButton(
                                    onClick = { viewModel.boostInteractionManually(topicKey, title) },
                                    modifier = Modifier.size(28.dp),
                                    enabled = isFollowed
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TrendingUp,
                                        contentDescription = "Boost Topic",
                                        tint = if (isFollowed) Color(0xFF00A896) else Color.LightGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Follow / Unfollow Toggle
                                Button(
                                    onClick = { viewModel.toggleFollowStatus(topicKey, title, isFollowed) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                        contentColor = if (isFollowed) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (isFollowed) unfollowLabel else followLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Reset Preferences button
                OutlinedButton(
                    onClick = { viewModel.resetPreferences() },
                    modifier = Modifier.fillMaxWidth().testTag("reset_algorithm_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f))
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Red)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(resetLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== AUTH & NETWORK SCREENS ====================

@Composable
fun CheckingNetworkView(isHausa: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 4.dp,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Sada Zumunta",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isHausa) "Muna duba haɗin yanar gizo..." else "Checking internet connection...",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun OfflineView(
    isHausa: Boolean,
    onRetry: () -> Unit,
    onBypass: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 450.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SignalWifiOff,
                        contentDescription = "No Internet",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isHausa) "Babu Haɗin Intanet" else "No Internet Connection",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isHausa) {
                        "Sada Zumunta yana buƙatar haɗin intanet domin gudanar da aiki yadda ya kamata. Da Allah duba saitunanka na intanet sannan ka sake gwadawa."
                    } else {
                        "Sada Zumunta requires an internet connection to work properly. Please check your data settings and try again."
                    },
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("retry_connection_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHausa) "Sake Gwada Haɗi" else "Retry Connection")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBypass,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("bypass_connection_btn")
                ) {
                    Icon(Icons.Filled.OfflinePin, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isHausa) "Fara a Haka (Offline)" else "Skip and Start Offline")
                }
            }
        }
    }
}

@Composable
fun SignUpView(
    isHausa: Boolean,
    onSignUp: (String, String, String, String, String) -> String?,
    onGoToLogin: () -> Unit,
    viewModel: SocialViewModel
) {
    var suna by remember { mutableStateOf("") }
    var lambaOrImel by remember { mutableStateOf("") }
    var shekaru by remember { mutableStateOf("") }
    var jinsi by remember { mutableStateOf(if (isHausa) "Namiji" else "Male") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Text(
                    text = "Sada Zumunta",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isHausa) "Buɗe Sabon Asusu" else "Create a New Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        // Suna (Name)
                        OutlinedTextField(
                            value = suna,
                            onValueChange = { suna = it },
                            label = { Text(if (isHausa) "Suna" else "Full Name") },
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_name_field")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Lamba da Imel (Email or Phone)
                        OutlinedTextField(
                            value = lambaOrImel,
                            onValueChange = { lambaOrImel = it },
                            label = { Text(if (isHausa) "Lambar Waya ko Imel" else "Phone Number or Email") },
                            leadingIcon = { Icon(Icons.Filled.ContactMail, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_contact_field")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Shekaru (Age)
                        OutlinedTextField(
                            value = shekaru,
                            onValueChange = { shekaru = it },
                            label = { Text(if (isHausa) "Shekaru" else "Age") },
                            leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_age_field")
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Jinsi (Gender - Namiji / Mace Selection cards)
                        Text(
                            text = if (isHausa) "Zaɓi Jinsi" else "Select Gender",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf(
                                if (isHausa) "Namiji" else "Male",
                                if (isHausa) "Mace" else "Female"
                            ).forEach { option ->
                                val isSelected = jinsi == option
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { jinsi = option }
                                        .testTag("gender_option_$option"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Password
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(if (isHausa) "Kalmar Sirri" else "Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            trailingIcon = {
                                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                                val description = if (passwordVisible) "Hide password" else "Show password"
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(imageVector = image, contentDescription = description)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_password_field")
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        // Sign Up button
                        Button(
                            onClick = {
                                val err = onSignUp(suna, lambaOrImel, shekaru, jinsi, password)
                                errorMessage = err
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("signup_submit_btn")
                        ) {
                            Text(
                                if (isHausa) "Uƙaza da Buɗe Asusu 🚀" else "Register and Join 🚀",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Footer link to Login
                        TextButton(
                            onClick = onGoToLogin,
                            modifier = Modifier.testTag("go_to_login_btn")
                        ) {
                            Text(
                                if (isHausa) "Kuna da asusu riga? Shiga asusunka" else "Already have an account? Log In",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginView(
    isHausa: Boolean,
    onLogin: (String, String) -> String?,
    onGoToSignUp: () -> Unit,
    viewModel: SocialViewModel
) {
    var lambaOrImel by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Text(
                    text = "Sada Zumunta",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isHausa) "Shiga cikin Asusu" else "Log In to Your Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        // Lamba da Imel (Email or Phone)
                        OutlinedTextField(
                            value = lambaOrImel,
                            onValueChange = { lambaOrImel = it },
                            label = { Text(if (isHausa) "Lambar Waya ko Imel" else "Phone Number or Email") },
                            leadingIcon = { Icon(Icons.Filled.ContactMail, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_contact_field")
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Password
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(if (isHausa) "Kalmar Sirri" else "Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            trailingIcon = {
                                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                                val description = if (passwordVisible) "Hide password" else "Show password"
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(imageVector = image, contentDescription = description)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_field")
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        // Login button
                        Button(
                            onClick = {
                                val err = onLogin(lambaOrImel, password)
                                errorMessage = err
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit_btn")
                        ) {
                            Text(
                                if (isHausa) "Shiga Yanzu 🔑" else "Log In Now 🔑",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Footer link to SignUp
                        TextButton(
                            onClick = onGoToSignUp,
                            modifier = Modifier.testTag("go_to_signup_btn")
                        ) {
                            Text(
                                if (isHausa) "Babu asusu? Buɗe sabon asusu" else "Don't have an account? Create one",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

