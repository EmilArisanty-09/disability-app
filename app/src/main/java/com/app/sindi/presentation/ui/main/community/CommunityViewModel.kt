package com.app.sindi.presentation.ui.main.community

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.sindi.data.model.Community
import com.app.sindi.data.model.CommunityWithUser
import com.app.sindi.data.repository.CommunityRepository
import com.app.sindi.data.repository.UserRepository
import kotlinx.coroutines.launch

class CommunityViewModel(
    private val communityRepository: CommunityRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _communityPosts = MutableLiveData<List<CommunityWithUser>>()
    val communityPosts: LiveData<List<CommunityWithUser>> get() = _communityPosts

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    init {
        loadCommunityPosts()
    }

    fun loadCommunityPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val posts = communityRepository.getCommunityPosts()
                val postsWithUser = posts.map { post ->
                    val user = userRepository.getUserById(post.userId)
                    CommunityWithUser(post = post, user = user)
                }
                _communityPosts.value = postsWithUser
            } catch (e: Exception) {
                Log.e("CommunityViewModel", "Error loading community posts", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
