package com.example.coinidentifier

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface PythonApi {
    @Multipart
    @POST("/predict")
    suspend fun predictCoin(
        @Part file: MultipartBody.Part
    ): PredictionResponse
}

data class PredictionResponse(
    val coin_type: String,
    val confidence: Float
)