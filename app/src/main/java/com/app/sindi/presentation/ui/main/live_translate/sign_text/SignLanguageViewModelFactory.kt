package com.app.sindi.presentation.ui.main.live_translate.sign_text

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.app.sindi.data.repository.SignLanguageRepository

class SignLanguageViewModelFactory(private val repository: SignLanguageRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SignLanguageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SignLanguageViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}