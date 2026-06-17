package com.app.sindi.data.repository

import android.util.Log
import com.app.sindi.data.store.DataStoreManager
import com.app.sindi.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import com.app.sindi.utils.Result

class UserAuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val dataStoreManager: DataStoreManager
) {

    suspend fun registerUser(
        email: String,
        password: String,
        user: User
    ): Result<Unit> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()

            val userId = authResult.user?.uid ?: throw Exception("User creation failed")
            firestore.collection("users").document(userId).set(user.copy(userId = userId)).await()

            dataStoreManager.saveUserId(userId)

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid ?: throw Exception("Login failed")

            val document = firestore.collection("users").document(userId).get().await()
            if (document.exists()) {
                val user = document.toObject(User::class.java)
                user?.let {
                    dataStoreManager.saveUserId(userId)
                    Result.Success(it)
                } ?: Result.Failure(Exception("User data not found"))
            } else {
                Result.Failure(Exception("User data not found"))
            }
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }
    suspend fun getCurrentUser(): User? {
        val userId = dataStoreManager.userIdFlow.firstOrNull() ?: return null
        return try {
            if (auth.currentUser == null) {
                dataStoreManager.clearUserId()
                return null
            }
            val document = firestore.collection("users").document(userId).get().await()
            document.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateBlindStatus(userId: String, isBlind: Boolean) {
        if (userId.isEmpty()) {
            Log.e("UserAuthRepository", "User ID is empty")
            throw IllegalArgumentException("User ID cannot be empty")
        }

        try {
            Log.d("UserAuthRepository", "Updating blind status for user: $userId")
            firestore.collection("users")
                .document(userId)
                .update("blind", isBlind)
                .await()

            dataStoreManager.saveUserId(userId)
            Log.d("UserAuthRepository", "Blind status updated successfully")
        } catch (e: Exception) {
            Log.e("UserAuthRepository", "Error updating blind status", e)
            throw e
        }
    }
    suspend fun logout() {
        auth.signOut()
        dataStoreManager.clearUserId()
    }
}
