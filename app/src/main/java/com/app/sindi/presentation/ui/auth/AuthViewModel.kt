package com.app.sindi.presentation.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.sindi.data.store.DataStoreManager
import com.app.sindi.data.model.User
import com.app.sindi.data.repository.UserAuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.app.sindi.utils.Result

class AuthViewModel(
    private val userAuthRepository: UserAuthRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        viewModelScope.launch {
            dataStoreManager.userIdFlow.collect { userId ->
                _isLoading.value = true
                if (userId != null) {
                    userAuthRepository.getCurrentUser()?.let { user ->
                        _currentUser.value = user
                        _isUserLoggedIn.value = true
                    } ?: run {
                        logout()
                    }
                } else {
                    _isUserLoggedIn.value = false
                }
                _isLoading.value = false
            }
        }
    }


    fun register(email: String, password: String, user: User) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = userAuthRepository.registerUser(email, password, user)) {
                is Result.Success -> {
                    // DataStore akan menyimpan ID pengguna secara otomatis
                    // Status login akan diupdate melalui checkLoginStatus
                }
                is Result.Failure -> {
                    _errorMessage.value = result.exception.message
                }
            }
            _isLoading.value = false
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            // Validasi input kosong
            if (email.isBlank() || password.isBlank()) {
                _errorMessage.value = "Email dan password harus diisi"
                _isLoading.value = false
                return@launch
            }

            when (val result = userAuthRepository.loginUser(email, password)) {
                is Result.Success -> {
                    _currentUser.value = result.data
                    _errorMessage.value = null // Reset error message
                }
                is Result.Failure -> {
                    _errorMessage.value = result.exception.message ?: "Login gagal"
                }
            }
            _isLoading.value = false
        }
    }

    // Reset error message setelah Toast ditampilkan
    fun resetErrorMessage() {
        _errorMessage.value = null
    }

//    fun login(email: String, password: String) {
//        viewModelScope.launch {
//            _isLoading.value = true
//            when (val result = userAuthRepository.loginUser(email, password)) {
//                is Result.Success -> {
//                    _currentUser.value = result.data
//                    _errorMessage.value = null
//                }
//                is Result.Failure -> {
//                    _errorMessage.value = result.exception.message
//                }
//            }
//            _isLoading.value = false
//        }
//    }

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            userAuthRepository.logout()
            _currentUser.value = null
            _isUserLoggedIn.value = false
            _isLoading.value = false
        }
    }

    private val _isUpdatingBlind = MutableStateFlow(false)
    val isUpdatingBlind: StateFlow<Boolean> = _isUpdatingBlind.asStateFlow()

    fun updateBlindStatus(userId: String, isBlind: Boolean) {
        viewModelScope.launch {
            _isUpdatingBlind.value = true
            try {
                userAuthRepository.updateBlindStatus(userId, isBlind)
                _currentUser.value = _currentUser.value?.copy(blind = isBlind)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isUpdatingBlind.value = false
        }
    }
}
