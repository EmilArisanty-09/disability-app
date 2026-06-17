package com.app.sindi.data.repository

import com.app.sindi.data.model.ChatMessage
import com.app.sindi.data.model.User
import com.google.firebase.firestore.FirebaseFirestore

class ChatRepository {
    private val firestore = FirebaseFirestore.getInstance()

    fun getUsers(onResult: (List<User>) -> Unit, onError: (Exception) -> Unit) {
        firestore.collection("users").get()
            .addOnSuccessListener { snapshot ->
                val userList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(User::class.java)
                }
                onResult(userList)
            }
            .addOnFailureListener { exception ->
                onError(exception)
            }
    }

    fun getChatMessages(
        currentUserId: String,
        otherUserId: String,
        onResult: (List<ChatMessage>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val chatRoomId = if (currentUserId < otherUserId) {
            "${currentUserId}_$otherUserId"
        } else {
            "${otherUserId}_$currentUserId"
        }
        firestore.collection("chatRooms")
            .document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    onError(exception)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(ChatMessage::class.java)
                    }
                    onResult(messages)
                }
            }
    }

    fun sendMessage(
        chatRoomId: String,
        message: ChatMessage,
        onComplete: (Boolean) -> Unit
    ) {
        firestore.collection("chatRooms")
            .document(chatRoomId)
            .collection("messages")
            .add(message)
            .addOnCompleteListener {
                onComplete(it.isSuccessful)
            }
    }
}