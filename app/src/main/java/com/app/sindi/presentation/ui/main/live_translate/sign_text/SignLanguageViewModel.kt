package com.app.sindi.presentation.ui.main.live_translate.sign_text

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.sindi.data.repository.SignLanguageRepository
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.ByteArrayOutputStream

class SignLanguageViewModel(private val repository: SignLanguageRepository) : ViewModel() {

    var prediction = mutableStateOf("")

    fun detectSignLanguage(image: Bitmap) {
        viewModelScope.launch {
            try {
                val filePart = createMultipartFromBitmap(image)
                Log.d("SignLanguageViewModel", "Multipart created successfully")
                val response = repository.detectSignLanguage(filePart)
                if (response.isSuccessful) {
                    val predictions = response.body()?.predictions
                    if (!predictions.isNullOrEmpty()) {
                        val predictedClass = predictions[0].className
                        Log.d("SignLanguageViewModel", "Prediction successful: $predictedClass")
                        prediction.value = predictedClass
                    } else {
                        Log.e("SignLanguageViewModel", "Predictions list is empty or null")
                        prediction.value = "No Prediction"
                    }
                } else {
                    Log.e("SignLanguageViewModel", "API request failed: ${response.errorBody()?.string()}")
                    prediction.value = "Error"
                }
            } catch (e: Exception) {
                Log.e("SignLanguageViewModel", "Exception during API request", e)
                prediction.value = "Error"
            }
        }
    }

    private fun createMultipartFromBitmap(bitmap: Bitmap): MultipartBody.Part {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val requestBody = RequestBody.create("image/jpeg".toMediaTypeOrNull(), byteArrayOutputStream.toByteArray())
        return MultipartBody.Part.createFormData("image", "image.jpg", requestBody)
    }
}