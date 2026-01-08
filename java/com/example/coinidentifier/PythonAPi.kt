package com.example.coinidentifier

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface PythonApi {
    @Multipart
    @POST("/predict")
    suspend fun predictCoin(
        @Part file: MultipartBody.Part
    ): PredictionResponse

    @GET("/health")
    suspend fun healthCheck(): HealthResponse
}

data class PredictionResponse(
    val coin_type: String,
    val confidence: Float,
    val error: String? = null
)

data class HealthResponse(
    val status: String,
    val model_loaded: Boolean,
    val model_exists: Boolean? = null
)