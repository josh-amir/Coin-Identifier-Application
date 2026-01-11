package com.example.coinidentifier.backend.services

import android.content.Context
import android.util.Log
import com.example.coinidentifier.BuildConfig
import com.example.coinidentifier.CoinResult
import com.example.coinidentifier.MockCoinResults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*


@Serializable
data class CoinCapture(
    val id: String? = null,
    val user_id: String? = null,
    val coin_name: String,
    val reference_price: String,
    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Float? = null,
    val image_url: String? = null,
    val local_path: String? = null,

    // ✅ ADD ALL EXTENDED FIELDS FROM SUPABASE SCHEMA
    val denomination_symbol: String? = null,
    val period: String? = null,
    val coin_type: String? = null,
    val composition: String? = null,
    val weight: String? = null,
    val diameter: String? = null,
    val thickness: String? = null,
    val edge: String? = null,
    val shape: String? = null,
    val obverse_lettering: String? = null,
    val reverse_lettering: String? = null,
    val krause_number: String? = null,
    val obverse_image_res: Int? = null,
    val reverse_image_res: Int? = null,
    val size_image_res: Int? = null,

    val created_at: String? = null,
    val updated_at: String? = null
)

@Serializable
data class InsertCoinCaptureRequest(
    val coin_name: String,
    val reference_price: String,
    val country: String? = null,
    val year: String? = null,
    val denomination: String? = null,
    val confidence: Float? = null,
    val image_url: String,
    val local_path: String? = null,

    // ✅ ADD ALL EXTENDED FIELDS
    val denomination_symbol: String? = null,
    val period: String? = null,
    val coin_type: String? = null,
    val composition: String? = null,
    val weight: String? = null,
    val diameter: String? = null,
    val thickness: String? = null,
    val edge: String? = null,
    val shape: String? = null,
    val obverse_lettering: String? = null,
    val reverse_lettering: String? = null,
    val krause_number: String? = null,
    val obverse_image_res: Int? = null,
    val reverse_image_res: Int? = null,
    val size_image_res: Int? = null
)

class CoinCaptureService(private val context: Context) {
    companion object {
        private const val TAG = "CoinCaptureService"
        private val client = SupabaseManager.client
        private const val TABLE_NAME = "scan_history"
    }

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                prettyPrint = true
            })
        }
    }

    /**
     * Save a captured coin to Supabase
     */
    suspend fun saveCoinCapture(
        accessToken: String,
        coinName: String,
        referencePrice: String,
        country: String?,
        year: String?,
        denomination: String?,
        confidence: Float?,
        imageUrl: String,
        localPath: String?,
        coinResult: CoinResult? = null
    ): Result<CoinCapture> = withContext(Dispatchers.IO) {
        try {
            val userId = SupabaseManager.auth.currentUserOrNull()?.id
                ?: return@withContext Result.failure(Exception("User not authenticated"))

            Log.d(TAG, "💾 Saving coin capture to scan_history...")
            Log.d(TAG, "  User ID: $userId")
            Log.d(TAG, "  Coin: $coinName")

            val request = InsertCoinCaptureRequest(
                coin_name = coinName,
                reference_price = referencePrice,
                country = country,
                year = year,
                denomination = denomination,
                confidence = confidence,
                image_url = imageUrl,
                local_path = localPath,

                // ✅ POPULATE FROM COINRESULT IF AVAILABLE
                denomination_symbol = coinResult?.denominationSymbol,
                period = coinResult?.period,
                coin_type = coinResult?.coinType,
                composition = coinResult?.composition,
                weight = coinResult?.weight,
                diameter = coinResult?.diameter,
                thickness = coinResult?.thickness,
                edge = coinResult?.edge,
                shape = coinResult?.shape,
                obverse_lettering = coinResult?.obverseLettering,
                reverse_lettering = coinResult?.reverseLettering,
                krause_number = coinResult?.krauseNumber,
                obverse_image_res = coinResult?.obverseImageRes,
                reverse_image_res = coinResult?.reverseImageRes,
                size_image_res = coinResult?.sizeImageRes
            )




            Log.d(TAG, "📤 Saving capture: $coinName")

            val response: HttpResponse = client.post("${BuildConfig.SUPABASE_URL}/rest/v1/coin_captures") {
                contentType(ContentType.Application.Json)
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Authorization", "Bearer $accessToken")
                    append("Prefer", "return=representation")
                }
                setBody(request)
            }

            if (response.status.isSuccess()) {
                val captures = response.body<List<CoinCapture>>()
                if (captures.isNotEmpty()) {
                    Log.d(TAG, "✅ Capture saved successfully")
                    Result.success(captures.first())
                } else {
                    Result.failure(Exception("No data returned from insert"))
                }
            } else {
                val errorText = response.bodyAsText()
                Log.e(TAG, "❌ Save failed: $errorText")
                Result.failure(Exception("Failed to save: $errorText"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Save error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get all coin captures for a user
     */
    suspend fun getUserCoinCaptures(
        accessToken: String,
        userId: String
    ): Result<List<CoinCapture>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "📥 Fetching captures for user: $userId")

            val response: HttpResponse = client.get("${BuildConfig.SUPABASE_URL}/rest/v1/coin_captures") {
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Authorization", "Bearer $accessToken")
                }
                url {
                    parameters.append("user_id", "eq.$userId")
                    parameters.append("order", "created_at.desc")
                    parameters.append("limit", "100")
                }
            }

            if (response.status.isSuccess()) {
                val captures = response.body<List<CoinCapture>>()
                Log.d(TAG, "✅ Fetched ${captures.size} coin captures")
                Result.success(captures)
            } else {
                val errorText = response.bodyAsText()
                Log.e(TAG, "❌ Fetch failed: $errorText")
                Result.failure(Exception("Failed to fetch: $errorText"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Fetch error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Delete a coin capture
     */
    suspend fun deleteCoinCapture(
        accessToken: String,
        captureId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response: HttpResponse = client.delete("${BuildConfig.SUPABASE_URL}/rest/v1/coin_captures") {
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Authorization", "Bearer $accessToken")
                }
                parameter("id", "eq.$captureId")
            }

            if (response.status.isSuccess()) {
                Log.d(TAG, "✅ Capture deleted")
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete capture"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete all captures for a user
     */
    suspend fun deleteAllUserCaptures(
        accessToken: String,
        userId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response: HttpResponse = client.delete("${BuildConfig.SUPABASE_URL}/rest/v1/coin_captures") {
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    append("Authorization", "Bearer $accessToken")
                }
                parameter("user_id", "eq.$userId")
            }

            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete user captures"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * ✅ UPDATED: Extension function to convert CoinCapture to CoinResult
 */
fun CoinCapture.toCoinResult(): CoinResult {
    // Try to restore from stored extended fields first
    if (this.denomination_symbol != null && this.denomination_symbol != "?") {
        return CoinResult(
            denomination = this.denomination ?: "Unknown",
            denominationSymbol = this.denomination_symbol,
            country = this.country ?: "Philippines",
            yearsOfMinting = this.year ?: "Unknown",
            period = this.period ?: "Unknown",
            coinType = this.coin_type ?: "Unknown",
            composition = this.composition ?: "Unknown",
            weight = this.weight ?: "Unknown",
            diameter = this.diameter ?: "Unknown",
            thickness = this.thickness ?: "Unknown",
            edge = this.edge ?: "Unknown",
            shape = this.shape ?: "Round",
            obverseLettering = this.obverse_lettering ?: "Unknown",
            reverseLettering = this.reverse_lettering ?: "Unknown",
            krauseNumber = this.krause_number ?: "Unknown",
            isNGC = true,
            confidence = this.confidence ?: 0.95f,
            referencePrice = this.reference_price,
            obverseImageRes = this.obverse_image_res,
            reverseImageRes = this.reverse_image_res,
            sizeImageRes = this.size_image_res
        )
    }

    // Fallback to mock data matching
    return when {
        this.coin_name.contains("1", ignoreCase = true)
                || this.coin_name.contains("one", ignoreCase = true)
                || this.coin_name.contains("₱1") -> {
            MockCoinResults.getOnePeso().copy(
                confidence = this.confidence ?: 0.95f,
                referencePrice = this.reference_price,
                country = this.country ?: "Philippines",
                yearsOfMinting = this.year ?: "Unknown"
            )
        }
        this.coin_name.contains("5", ignoreCase = true)
                || this.coin_name.contains("five", ignoreCase = true)
                || this.coin_name.contains("₱5") -> {
            MockCoinResults.getFivePeso().copy(
                confidence = this.confidence ?: 0.94f,
                referencePrice = this.reference_price,
                country = this.country ?: "Philippines",
                yearsOfMinting = this.year ?: "Unknown"
            )
        }
        this.coin_name.contains("10", ignoreCase = true)
                || this.coin_name.contains("ten", ignoreCase = true)
                || this.coin_name.contains("₱10") -> {
            MockCoinResults.getTenPeso().copy(
                confidence = this.confidence ?: 0.96f,
                referencePrice = this.reference_price,
                country = this.country ?: "Philippines",
                yearsOfMinting = this.year ?: "Unknown"
            )
        }
        this.coin_name.contains("20", ignoreCase = true)
                || this.coin_name.contains("twenty", ignoreCase = true)
                || this.coin_name.contains("₱20") -> {
            MockCoinResults.getTwentyPeso().copy(
                confidence = this.confidence ?: 0.98f,
                referencePrice = this.reference_price,
                country = this.country ?: "Philippines",
                yearsOfMinting = this.year ?: "Unknown"
            )
        }
        else -> {
            CoinResult(
                denomination = this.coin_name,
                denominationSymbol = getDenominationSymbol(this.coin_name),
                country = this.country ?: "Philippines",
                yearsOfMinting = this.year ?: "Unknown",
                period = "Republic of the Philippines",
                coinType = "Circulation coins",
                composition = "Unknown",
                weight = "Unknown",
                diameter = "Unknown",
                thickness = "Unknown",
                edge = "Unknown",
                shape = "Round",
                obverseLettering = "Cannot read lettering",
                reverseLettering = "Cannot read lettering",
                krauseNumber = "Unknown",
                isNGC = false,
                confidence = this.confidence ?: 0.5f,
                referencePrice = this.reference_price
            )
        }
    }
}


private fun getDenominationSymbol(coinName: String): String {
    return when {
        coinName.contains("1", ignoreCase = true) -> "₱1"
        coinName.contains("5", ignoreCase = true) -> "₱5"
        coinName.contains("10", ignoreCase = true) -> "₱10"
        coinName.contains("20", ignoreCase = true) -> "₱20"
        else -> "?"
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
        Log.d("LocalCoinStorage", "✅ Saved locally: $coinName")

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
            Log.e("LocalCoinStorage", "Failed to parse local captures", e)
            emptyList()
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
        Log.d("LocalCoinStorage", "🗑️ Cleared all local captures")
    }
}