package com.example.ui.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScreen(repository: InstaRepository, onPostCreated: () -> Unit) {
    val currentUser = Firebase.auth.currentUser
    val scope = rememberCoroutineScope()

    var contentType by remember { mutableStateOf("Post") } // Post, Story, Reel
    var imageUrl by remember { mutableStateOf("https://picsum.photos/600/600") }
    var caption by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New $contentType", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(
                        onClick = {
                            if (currentUser != null) {
                                scope.launch {
                                    isLoading = true
                                    val username = currentUser.email?.substringBefore("@") ?: "user"
                                    val profileUrl = currentUser.photoUrl?.toString() ?: "https://picsum.photos/200"

                                    when (contentType) {
                                        "Post" -> {
                                            repository.createPost(
                                                Post(
                                                    userId = currentUser.uid,
                                                    username = username,
                                                    userProfileUrl = profileUrl,
                                                    imageUrl = imageUrl,
                                                    caption = caption
                                                )
                                            )
                                        }
                                        "Story" -> {
                                            repository.createStory(
                                                Story(
                                                    userId = currentUser.uid,
                                                    username = username,
                                                    userProfileUrl = profileUrl,
                                                    mediaUrl = imageUrl
                                                )
                                            )
                                        }
                                        "Reel" -> {
                                            repository.createReel(
                                                Reel(
                                                    userId = currentUser.uid,
                                                    username = username,
                                                    userProfileUrl = profileUrl,
                                                    videoUrl = imageUrl,
                                                    caption = caption
                                                )
                                            )
                                        }
                                    }
                                    isLoading = false
                                    onPostCreated()
                                }
                            }
                        }
                    ) {
                        Text("Share", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0095F6))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Type Selector Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Post", "Story", "Reel").forEach { type ->
                    FilterChip(
                        selected = contentType == type,
                        onClick = { contentType = type },
                        label = { Text(type) }
                    )
                }
            }

            // Image/Media Preview URL input
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Media Image/Video URL") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (contentType != "Story") {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Write a caption...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator()
            }
        }
    }
}
