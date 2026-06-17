package com.app.sindi.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


@Parcelize
data class Community(
    val post: String = "",
    val isLiked: Boolean? = null,
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis() // Tambahkan field timestamp
) : Parcelable

data class CommunityWithUser(
    val post: Community,
    val user: User
)
