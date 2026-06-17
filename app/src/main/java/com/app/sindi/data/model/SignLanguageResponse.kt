package com.app.sindi.data.model

import com.google.gson.annotations.SerializedName

data class SignLanguageResponse(
    @SerializedName("predictions") val predictions: List<Prediction>
)

data class Prediction(
    @SerializedName("class") val className: String
)