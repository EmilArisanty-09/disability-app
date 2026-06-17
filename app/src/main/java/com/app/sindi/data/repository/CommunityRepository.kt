package com.app.sindi.data.repository

import android.util.Log
import com.app.sindi.data.model.Community
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class CommunityRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun createPost(post: Community): Boolean {
        return try {
            val postWithTimestamp = post.copy(timestamp = System.currentTimeMillis())
            db.collection("posts").document().set(postWithTimestamp).await()
            true
        } catch (e: Exception) {
            Log.e("Repo", "Error creating post", e)
            false
        }
    }

    suspend fun getCommunityPosts(): List<Community> {
        val snapshot = db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING) // Urutkan berdasarkan timestamp
            .get()
            .await()

        return snapshot.documents.map { document ->
            document.toObject(Community::class.java)!!
        }
    }

    fun getUserId(): String? {
        return auth.currentUser?.uid
    }
}