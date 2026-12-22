package com.example.ui.home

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: InstaRepository) {
    val posts: Flow<List<Post>> = repository.observePosts()
    val stories: Flow<List<Story>> = repository.observeStories()

    suspend fun toggleLike(post: Post, userId: String) {
        val isLiked = post.likedBy.contains(userId)
        repository.likePost(post.id, userId, !isLiked, post.likesCount, post.likedBy)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: InstaRepository,
    onOpenChat: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val currentUser = Firebase.auth.currentUser
    val posts by repository.observePosts().collectAsState(initial = emptyList())
    val stories by repository.observeStories().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var selectedPostForComments by remember { mutableStateOf<Post?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "InstaPro",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Notifications")
                    }
                    IconButton(onClick = onOpenChat) {
                        Icon(Icons.Outlined.Send, contentDescription = "Direct Messages")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Stories Row
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Current user story add button
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Story", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Your Story", fontSize = 12.sp)
                        }
                    }
                    items(stories) { story ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF833AB4), Color(0xFFFD1D1D), Color(0xFFF77737))
                                        )
                                    )
                                    .padding(2.dp)
                            ) {
                                AsyncImage(
                                    model = story.userProfileUrl.ifEmpty { "https://picsum.photos/200" },
                                    contentDescription = "Story",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(story.username.ifEmpty { "user" }, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }

            // Posts Feed
            items(posts) { post ->
                PostItem(
                    post = post,
                    currentUserId = currentUser?.uid ?: "",
                    onLikeClick = {
                        scope.launch {
                            val isLiked = post.likedBy.contains(currentUser?.uid ?: "")
                            repository.likePost(post.id, currentUser?.uid ?: "", !isLiked, post.likesCount, post.likedBy)
                        }
                    },
                    onCommentClick = { selectedPostForComments = post }
                )
            }
        }

        // Comments Bottom Sheet
        if (selectedPostForComments != null) {
            CommentsBottomSheet(
                post = selectedPostForComments!!,
                repository = repository,
                onDismiss = { selectedPostForComments = null }
            )
        }
    }
}

@Composable
fun PostItem(
    post: Post,
    currentUserId: String,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit
) {
    val isLiked = post.likedBy.contains(currentUserId)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = post.userProfileUrl.ifEmpty { "https://picsum.photos/200" },
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = post.username.ifEmpty { "instagram_user" },
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Default.MoreVert, contentDescription = "More")
            }
        }

        // Image
        AsyncImage(
            model = post.imageUrl.ifEmpty { "https://picsum.photos/600/600" },
            contentDescription = "Post Image",
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp),
            contentScale = ContentScale.Crop
        )

        // Actions Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onLikeClick) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onCommentClick) {
                Icon(Icons.Outlined.ModeComment, contentDescription = "Comment")
            }
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.Send, contentDescription = "Share")
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Save")
            }
        }

        // Likes & Caption
        Column(
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = "${post.likesCount} likes",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row {
                Text(
                    text = post.username.ifEmpty { "user" } + " ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = post.caption,
                    fontSize = 13.sp
                )
            }
            if (post.commentsCount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "View all ${post.commentsCount} comments",
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable(onClick = onCommentClick)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: Post,
    repository: InstaRepository,
    onDismiss: () -> Unit
) {
    val currentUser = Firebase.auth.currentUser
    val comments by repository.observeComments(post.id).collectAsState(initial = emptyList())
    var commentText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .padding(16.dp)
        ) {
            Text("Comments", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(comments) { comment ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(text = comment.username, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = comment.text, fontSize = 13.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Add a comment...") },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (commentText.isNotBlank() && currentUser != null) {
                            scope.launch {
                                repository.addComment(
                                    Comment(
                                        postId = post.id,
                                        userId = currentUser.uid,
                                        username = currentUser.email?.substringBefore("@") ?: "user",
                                        text = commentText
                                    )
                                )
                                commentText = ""
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF0095F6))
                }
            }
        }
    }
}
