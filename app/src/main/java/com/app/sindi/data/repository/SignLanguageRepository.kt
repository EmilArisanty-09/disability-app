package com.app.sindi.data.repository

import com.app.sindi.data.model.SignLanguageResponse
import com.app.sindi.data.remote.ApiService
import okhttp3.MultipartBody
import retrofit2.Response

class SignLanguageRepository(private val apiService: ApiService) {
    suspend fun detectSignLanguage(image: MultipartBody.Part): Response<SignLanguageResponse> {
        return apiService.detectSignLanguage(image)
    }
}