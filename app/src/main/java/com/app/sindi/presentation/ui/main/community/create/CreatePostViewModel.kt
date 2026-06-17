package com.app.sindi.presentation.ui.main.community.create

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.sindi.data.model.Community
import com.app.sindi.data.repository.CommunityRepository
import com.app.sindi.presentation.ui.main.community.CommunityViewModel
import kotlinx.coroutines.launch

class CreatePostViewModel(
    private val communityRepository: CommunityRepository,
    private val communityViewModel: CommunityViewModel
) : ViewModel() {

    private val _postStatus = MutableLiveData<Boolean>()
    val postStatus: LiveData<Boolean> = _postStatus

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun createPost(post: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = communityRepository.getUserId()
                if (userId != null) {
                    val communityPost = Community(
                        post = post,
                        userId = userId,
                        isLiked = false
                    )

                    val success = communityRepository.createPost(communityPost)
                    if (success) {
                        _postStatus.postValue(true)
                        communityViewModel.loadCommunityPosts()
                    } else {
                        _postStatus.postValue(false)
                    }
                }
            } catch (e: Exception) {
                _postStatus.postValue(false)
                Log.e("CreatePostVM", "Error: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun resetPostStatus() {
        _postStatus.value = false
    }
}
