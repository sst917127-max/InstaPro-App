package com.example.data

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@Keep
data class UserProfile(
    @DocumentId val uid: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val profileImageUrl: String = "",
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val isPrivate: Boolean = false
)

@Keep
data class Post(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfileUrl: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    @ServerTimestamp val timestamp: Date? = null
)

@Keep
data class Comment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val text: String = "",
    @ServerTimestamp val timestamp: Date? = null
)

@Keep
data class Story(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfileUrl: String = "",
    val mediaUrl: String = "",
    @ServerTimestamp val timestamp: Date? = null,
    val expiresAt: Date? = null
)

@Keep
data class Reel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfileUrl: String = "",
    val videoUrl: String = "",
    val caption: String = "",
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val musicTitle: String = "Original Audio",
    @ServerTimestamp val timestamp: Date? = null
)

@Keep
data class ChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val text: String = "",
    @ServerTimestamp val timestamp: Date? = null
)

@Keep
data class NotificationItem(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: String = "like", // like, comment, follow, message
    val message: String = "",
    val targetId: String = "",
    @ServerTimestamp val timestamp: Date? = null,
    val isRead: Boolean = false
)
