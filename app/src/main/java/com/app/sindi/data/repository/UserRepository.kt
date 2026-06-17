package com.app.sindi.data.repository

import com.app.sindi.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val db = FirebaseFirestore.getInstance()

    suspend fun getUserById(userId: String): User {
        return try {
            val document = db.collection("users").document(userId).get().await()
            document.toObject(User::class.java) ?: throw Exception("User not found")
        } catch (e: Exception) {
            throw e
        }
    }
}