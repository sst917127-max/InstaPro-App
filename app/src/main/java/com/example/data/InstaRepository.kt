package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class InstaRepository(context: Context) {
    private val dbId = context.getString(R.string.firestore_database_id)
    private val db = FirebaseFirestore.getInstance(dbId)

    // User Profile
    suspend fun getUserProfile(uid: String): Result<UserProfile?> = runCatching {
        val snapshot = db.collection("users").document(uid).get().await()
        snapshot.toObject(UserProfile::class.java)
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> = runCatching {
        db.collection("users").document(profile.uid).set(profile).await()
    }

    // Posts Feed
    fun observePosts(): Flow<List<Post>> = callbackFlow {
        val listener = db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("InstaRepo", "Error observing posts", error)
                    return@addSnapshotListener
                }
                val posts = snapshot?.documents?.mapNotNull { it.toObject(Post::class.java) } ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPost(post: Post): Result<Unit> = runCatching {
        db.collection("posts").add(post).await()
    }

    suspend fun likePost(postId: String, userId: String, isLiked: Boolean, currentLikes: Int, currentLikedBy: List<String>): Result<Unit> = runCatching {
        val newLikedBy = if (isLiked) currentLikedBy + userId else currentLikedBy - userId
        val newCount = if (isLiked) currentLikes + 1 else maxOf(0, currentLikes - 1)
        db.collection("posts").document(postId).update(
            mapOf(
                "likesCount" to newCount,
                "likedBy" to newLikedBy
            )
        ).await()
    }

    // Comments
    fun observeComments(postId: String): Flow<List<Comment>> = callbackFlow {
        val listener = db.collection("posts").document(postId).collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val comments = snapshot?.documents?.mapNotNull { it.toObject(Comment::class.java) } ?: emptyList()
                trySend(comments)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addComment(comment: Comment): Result<Unit> = runCatching {
        db.collection("posts").document(comment.postId).collection("comments").add(comment).await()
        // increment comment count
        val postRef = db.collection("posts").document(comment.postId)
        db.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val count = snapshot.getLong("commentsCount") ?: 0L
            transaction.update(postRef, "commentsCount", count + 1)
        }.await()
    }

    // Stories
    fun observeStories(): Flow<List<Story>> = callbackFlow {
        val listener = db.collection("stories")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val stories = snapshot?.documents?.mapNotNull { it.toObject(Story::class.java) } ?: emptyList()
                trySend(stories)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createStory(story: Story): Result<Unit> = runCatching {
        db.collection("stories").add(story).await()
    }

    // Reels
    fun observeReels(): Flow<List<Reel>> = callbackFlow {
        val listener = db.collection("reels")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val reels = snapshot?.documents?.mapNotNull { it.toObject(Reel::class.java) } ?: emptyList()
                trySend(reels)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createReel(reel: Reel): Result<Unit> = runCatching {
        db.collection("reels").add(reel).await()
    }

    // Chat / Messages
    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = db.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val msgs = snapshot?.documents?.mapNotNull { it.toObject(ChatMessage::class.java) } ?: emptyList()
                trySend(msgs)
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(chatId: String, message: ChatMessage): Result<Unit> = runCatching {
        db.collection("chats").document(chatId).collection("messages").add(message).await()
    }

    // Notifications
    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = callbackFlow {
        val listener = db.collection("notifications")
            .whereEqualTo("recipientId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val notifs = snapshot?.documents?.mapNotNull { it.toObject(NotificationItem::class.java) } ?: emptyList()
                trySend(notifs.sortedByDescending { it.timestamp })
            }
        awaitClose { listener.remove() }
    }

    suspend fun createNotification(notification: NotificationItem): Result<Unit> = runCatching {
        db.collection("notifications").add(notification).await()
    }
}
