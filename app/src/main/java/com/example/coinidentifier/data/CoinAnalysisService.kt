package com.example.coinidentifier.data

import android.content.Context
import android.util.Log
import com.example.coinidentifier.PythonBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File

data class CoinPrediction(
    val coinType: String,
    val confidence: Float,
    val country: String? = "Philippines",
    val year: String? = "Current",
    val denomination: String? = null,
    val estimatedValue: String? = null
)

class CoinAnalysisService(context: Context) {

    private val TAG = "CoinAnalysisService"

    /**
     * Analyze coin using Python TensorFlow backend
     */
    suspend fun analyzeCoin(imagePath: String): CoinPrediction? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting coin analysis for: $imagePath")

                val file = File(imagePath)
                if (!file.exists()) {
                    Log.e(TAG, "Image file not found for analysis")
                    return@withContext null
                }

                // Create multipart request
                val requestFile = file.asRequestBody("image/jpeg".toMediaType())
                val body = MultipartBody.Part.createFormData(
                    "file",
                    file.name,
                    requestFile
                )

                // Call Python backend API
                Log.d(TAG, "Sending request to Python backend...")
                val response = try {
                    PythonBackend.api.predictCoin(body)
                } catch (e: HttpException) {
                    Log.e(TAG, "HTTP error: ${e.code()} - ${e.message()}")
                    return@withContext null
                } catch (e: Exception) {
                    Log.e(TAG, "Network error: ${e.message}")
                    return@withContext null
                }

                Log.d(TAG, "Backend response: ${response.coin_type} (${response.confidence})")

                // Convert to CoinPrediction with additional details
                val prediction = CoinPrediction(
                    coinType = response.coin_type,
                    confidence = response.confidence,
                    country = "Philippines",
                    year = getYearFromCoinType(response.coin_type),
                    denomination = response.coin_type,
                    estimatedValue = getEstimatedValue(response.coin_type, response.confidence)
                )

                return@withContext prediction

            } catch (e: Exception) {
                Log.e(TAG, "Analysis failed: ${e.message}", e)
                return@withContext null
            }
        }
    }

    /**
     * Mock analysis for testing when backend is unavailable
     */
    suspend fun analyzeCoinMock(imagePath: String): CoinPrediction {
        return withContext(Dispatchers.IO) {
            delay(1500) // Simulate analysis time

            val mockPredictions = listOf(
                CoinPrediction("1 Peso", 0.92f, "Philippines", "2023", "1 Peso", "₱1.00"),
                CoinPrediction("5 Peso", 0.87f, "Philippines", "2020", "5 Peso", "₱5.00"),
                CoinPrediction("10 Peso", 0.78f, "Philippines", "2021", "10 Peso", "₱10.00"),
                CoinPrediction("20 Peso", 0.65f, "Philippines", "2019", "20 Peso", "₱20.00")
            )

            // Return a random mock prediction
            val randomPrediction = mockPredictions.random()
            Log.d(TAG, "Mock analysis result: ${randomPrediction.coinType}")
            return@withContext randomPrediction
        }
    }

    /**
     * Check if Python backend is available
     */
    suspend fun isBackendAvailable(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Try a simple health check
                PythonBackend.api.healthCheck()
                true
            } catch (e: Exception) {
                Log.w(TAG, "Backend not available: ${e.message}")
                false
            }
        }
    }

    /**
     * Get estimated value based on coin type and confidence
     */
    private fun getEstimatedValue(coinType: String, confidence: Float): String {
        return when (coinType) {
            "1 Peso" -> "₱1.00"
            "5 Peso" -> "₱5.00"
            "10 Peso" -> "₱10.00"
            "20 Peso" -> "₱20.00"
            else -> "Unknown"
        }
    }

    /**
     * Extract year from coin type (mock implementation)
     */
    private fun getYearFromCoinType(coinType: String): String {
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        return when (coinType) {
            "1 Peso" -> "2023"
            "5 Peso" -> "2020"
            "10 Peso" -> "2021"
            "20 Peso" -> "2019"
            else -> currentYear.toString()
        }
    }

    companion object {
        // Health check endpoint
        suspend fun healthCheck(): Boolean {
            return try {
                val response = PythonBackend.api.healthCheck()
                response.status == "healthy"
            } catch (e: Exception) {
                false
            }
        }
    }
}