package com.example.coinidentifier.data

import android.content.Context
import android.util.Log
import com.example.coinidentifier.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializer

@Serializable
data class CoinCapture(
    val id: String,
    val user_id: String,
    val coin_name: String,
    val reference_price: String,
    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Float? = null,
    val image_url: String,
    val local_path: String? = null,
    val created_at: String = "",
    val collection_id: String? = null
)

@Serializable
data class InsertCoinCaptureRequest(
    val user_id: String,
    val coin_name: String,
    val reference_price: String,
    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Float? = null,
    val image_url: String,
    val local_path: String? = null,
    val collection_id: String? = null
)

class CoinCaptureService(private val context: Context) {
    companion object {
        private const val TAG = "CoinCaptureService"
        private val supabaseUrl = BuildConfig.SUPABASE_URL
        private val supabaseKey = BuildConfig.SUPABASE_ANON_KEY
    }
    private val client = HttpClient {
        // Ktor configuration
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Save a captured coin to Supabase
     */
    suspend fun saveCoinCapture(
        userId: String,
        coinName: String,
        referencePrice: String,
        country: String?,
        year: String?,
        denomination: String?,
        confidence: Float?,
        imageUrl: String,
        localPath: String?,
        collectionId: String? = null
    ): Result<CoinCapture> = withContext(Dispatchers.IO) {
        try {
            val request = InsertCoinCaptureRequest(
                user_id = userId,
                coin_name = coinName,
                reference_price = referencePrice,
                country = country,
                year = year,
                denomination = denomination,
                confidence = confidence,
                image_url = imageUrl,
                local_path = localPath,
                collection_id = collectionId
            )

            val response: HttpResponse = client.post("$supabaseUrl/rest/v1/coin_captures") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                    append("Prefer", "return=representation")
                }
                setBody(request)
            }

            if (response.status.isSuccess()) {
                val captures = response.body<List<CoinCapture>>()
                if (captures.isNotEmpty()) {
                    Result.success(captures.first())
                } else {
                    Result.failure(Exception("No data returned from insert"))
                }
            } else {
                val errorText = response.bodyAsText()
                Log.e("CoinCaptureService", "Save failed: $errorText")
                Result.failure(Exception("Failed to save: $errorText"))
            }
        } catch (e: Exception) {
            Log.e("CoinCaptureService", "Save error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get all coin captures for a user
     */
    suspend fun getUserCoinCaptures(userId: String): Result<List<CoinCapture>> = withContext(Dispatchers.IO) {
        try {
            val response: HttpResponse = client.get("$supabaseUrl/rest/v1/coin_captures") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
                parameter("user_id", "eq.$userId")
                parameter("order", "created_at.desc")
            }

            if (response.status.isSuccess()) {
                val captures = response.body<List<CoinCapture>>()
                Result.success(captures)
            } else {
                val errorText = response.bodyAsText()
                Log.e("CoinCaptureService", "Fetch failed: $errorText")
                Result.failure(Exception("Failed to fetch: $errorText"))
            }
        } catch (e: Exception) {
            Log.e("CoinCaptureService", "Fetch error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get coin captures by collection
     */
    suspend fun getCoinCapturesByCollection(collectionId: String): Result<List<CoinCapture>> = withContext(Dispatchers.IO) {
        try {
            val response: HttpResponse = client.get("$supabaseUrl/rest/v1/coin_captures") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
                parameter("collection_id", "eq.$collectionId")
                parameter("order", "created_at.desc")
            }

            if (response.status.isSuccess()) {
                val captures = response.body<List<CoinCapture>>()
                Result.success(captures)
            } else {
                Result.failure(Exception("Failed to fetch collection coins"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update collection for a coin capture
     */
    suspend fun updateCoinCollection(captureId: String, collectionId: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response: HttpResponse = client.patch("$supabaseUrl/rest/v1/coin_captures") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
                parameter("id", "eq.$captureId")
                setBody(mapOf("collection_id" to collectionId))
            }

            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to update collection"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete a coin capture
     */
    suspend fun deleteCoinCapture(captureId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response: HttpResponse = client.delete("$supabaseUrl/rest/v1/coin_captures") {
                headers {
                    append("apikey", supabaseKey)
                    append("Authorization", "Bearer $supabaseKey")
                }
                parameter("id", "eq.$captureId")
            }

            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete capture"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Local storage for coin captures (when user is not signed in)
 */
class LocalCoinStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("coin_captures_local", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    data class LocalCoinCapture(
        val id: String,
        val coinName: String,
        val referencePrice: String,
        val country: String?,
        val year: String?,
        val denomination: String?,
        val confidence: Float?,
        val localPath: String,
        val timestamp: Long
    )

    fun saveLocal(
        coinName: String,
        referencePrice: String,
        country: String?,
        year: String?,
        denomination: String?,
        confidence: Float?,
        localPath: String
    ): LocalCoinCapture {
        val capture = LocalCoinCapture(
            id = "local_${System.currentTimeMillis()}",
            coinName = coinName,
            referencePrice = referencePrice,
            country = country,
            year = year,
            denomination = denomination,
            confidence = confidence,
            localPath = localPath,
            timestamp = System.currentTimeMillis()
        )

        val captures = getAll().toMutableList()
        captures.add(0, capture)

        // Keep only last 100 captures
        val toSave = captures.take(100)

        val jsonString = json.encodeToString(
            kotlinx.serialization.builtins.ListSerializer(LocalCoinCapture.serializer()),
            toSave
        )

        prefs.edit().putString("captures", jsonString).apply()

        return capture
    }


    fun getAll(): List<LocalCoinCapture> {
        val jsonString = prefs.getString("captures", null) ?: return emptyList()
        return try {
            json.decodeFromString(
                kotlinx.serialization.builtins.ListSerializer(LocalCoinCapture.serializer()),
                jsonString
            )
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}

