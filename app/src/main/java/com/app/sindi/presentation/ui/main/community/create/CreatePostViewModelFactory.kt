package com.app.sindi.presentation.ui.main.community.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.app.sindi.data.repository.CommunityRepository
import com.app.sindi.presentation.ui.main.community.CommunityViewModel

class CreatePostViewModelFactory(
    private val communityRepository: CommunityRepository,
    private val communityViewModel: CommunityViewModel
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreatePostViewModel::class.java)) {
            return CreatePostViewModel(communityRepository, communityViewModel) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
