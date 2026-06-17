package com.app.sindi.presentation.ui.main.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.app.sindi.data.repository.CommunityRepository
import com.app.sindi.data.repository.UserRepository

class CommunityViewModelFactory(
    private val communityRepository: CommunityRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommunityViewModel::class.java)) {
            return CommunityViewModel(communityRepository, userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
