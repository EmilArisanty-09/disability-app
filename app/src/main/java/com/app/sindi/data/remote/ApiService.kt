package com.app.sindi.data.remote

import com.app.sindi.data.model.SignLanguageResponse
import okhttp3.MultipartBody
import retrofit2.http.POST
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.Part

interface ApiService {
    @Multipart
    @POST("api/detect")
    suspend fun detectSignLanguage(
        @Part image: MultipartBody.Part
    ): Response<SignLanguageResponse>
}
