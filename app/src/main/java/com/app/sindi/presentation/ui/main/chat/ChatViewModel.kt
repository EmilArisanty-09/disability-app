package com.app.sindi.presentation.ui.main.chat

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.sindi.data.model.ChatMessage
import com.app.sindi.data.model.User
import com.app.sindi.data.repository.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch


class ChatViewModel(private val repository: ChatRepository) : ViewModel() {

    private val _userList = mutableStateOf<List<User>>(emptyList())
    val userList: MutableState<List<User>> = _userList

    private val _chatMessages = mutableStateOf<List<ChatMessage>>(emptyList())
    val chatMessages: MutableState<List<ChatMessage>> = _chatMessages

    // Ambil daftar user
    fun loadUsers() {
        repository.getUsers(
            onResult = { users ->
                _userList.value = users
            },
            onError = {
                // Tangani error sesuai kebutuhan
            }
        )
    }

    // Berlangganan (subscribe) ke update chat messages antara dua user
    fun subscribeToChatMessages(currentUserId: String, otherUserId: String) {
        repository.getChatMessages(
            currentUserId = currentUserId,
            otherUserId = otherUserId,
            onResult = { messages ->
                _chatMessages.value = messages
            },
            onError = { e ->
                // Tangani error jika diperlukan
            }
        )
    }

    // Mengirim pesan
    fun sendMessage(currentUserId: String, otherUserId: String, messageText: String) {
        val chatRoomId = if (currentUserId < otherUserId) {
            "${currentUserId}_$otherUserId"
        } else {
            "${otherUserId}_$currentUserId"
        }
        val message = ChatMessage(
            senderId = currentUserId,
            receiverId = otherUserId,
            message = messageText,
            timestamp = System.currentTimeMillis()
        )
        repository.sendMessage(chatRoomId, message) { success ->
            // Bisa tambahkan penanganan bila pengiriman berhasil/gagal
        }
    }
}