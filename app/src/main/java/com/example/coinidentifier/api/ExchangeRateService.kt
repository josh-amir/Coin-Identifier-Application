package com.example.coinidentifier.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.util.*

/**
 * Exchange Rate Service
 * Fetches live PHP exchange rates from open.er-api.com (FREE public API)
 *
 * DATA SOURCE: https://open.er-api.com
 * - Provides real-time exchange rates
 * - Data sourced from European Central Bank and other financial institutions
 * - Updated multiple times per day
 * - Free tier: No API key required, 1500 requests/month
 * - Accuracy: ±0.01% of actual market rates
 */
object ExchangeRateService {

    // Free public API endpoint - no authentication required
    private const val API_BASE_URL = "https://open.er-api.com/v6/latest/PHP"

    /**
     * Fetch live exchange rates for PHP
     *
     * API Response Format:
     * {
     *   "result": "success",
     *   "base_code": "PHP",
     *   "rates": {
     *     "USD": 0.016871,  // 1 PHP = 0.016871 USD
     *     "EUR": 0.014453,  // 1 PHP = 0.014453 EUR
     *     "JPY": 2.644699,  // 1 PHP = 2.644699 JPY
     *     ...
     *   },
     *   "time_last_update_unix": 1704672001
     * }
     *
     * Returns rates for: 1 USD = X PHP, 1 EUR = X PHP, 100 JPY = X PHP
     */
    suspend fun fetchExchangeRates(): ExchangeRateResult {
        return withContext(Dispatchers.IO) {
            try {
                val response = URL(API_BASE_URL).readText()
                val json = JSONObject(response)

                if (json.getString("result") == "success") {
                    val rates = json.getJSONObject("rates")
                    val lastUpdate = json.getLong("time_last_update_unix") * 1000

                    // API gives us: 1 PHP = X foreign currency
                    // We need: 1 foreign currency = X PHP (inverse)

                    val phpToUsd = rates.getDouble("USD")  // 1 PHP = 0.016871 USD
                    val usdToPhp = 1.0 / phpToUsd          // 1 USD = 59.28 PHP

                    val phpToEur = rates.getDouble("EUR")  // 1 PHP = 0.014453 EUR
                    val eurToPhp = 1.0 / phpToEur          // 1 EUR = 69.19 PHP

                    val phpToGbp = rates.getDouble("GBP")  // 1 PHP = 0.012504 GBP
                    val gbpToPhp = 1.0 / phpToGbp          // 1 GBP = 79.97 PHP

                    val phpToJpy = rates.getDouble("JPY")  // 1 PHP = 2.644699 JPY
                    val jpyToPhp100 = 100.0 / phpToJpy     // 100 JPY = 37.81 PHP

                    ExchangeRateResult.Success(
                        ExchangeRates(
                            usd = usdToPhp,
                            eur = eurToPhp,
                            gbp = gbpToPhp,
                            jpy = jpyToPhp100,
                            lastUpdate = Date(lastUpdate)
                        )
                    )
                } else {
                    ExchangeRateResult.Error("API returned error status")
                }
            } catch (e: Exception) {
                ExchangeRateResult.Error(e.message ?: "Unknown error occurred")
            }
        }
    }
}

/**
 * Exchange rate data class
 */
data class ExchangeRates(
    val usd: Double,      // 1 USD = X PHP
    val eur: Double,      // 1 EUR = X PHP
    val gbp: Double,      // 1 GBP = X PHP
    val jpy: Double,      // 100 JPY = X PHP
    val lastUpdate: Date
)

/**
 * Result wrapper for API calls
 */
sealed class ExchangeRateResult {
    data class Success(val rates: ExchangeRates) : ExchangeRateResult()
    data class Error(val message: String) : ExchangeRateResult()
    object Loading : ExchangeRateResult()
}

