// HomeViewModel.kt
package com.example.coinidentifier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coinidentifier.data.AuthManager
import com.example.coinidentifier.data.CoinCapture
import com.example.coinidentifier.data.CoinCaptureService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val authManager: AuthManager,
    private val coinCaptureService: CoinCaptureService
) : ViewModel() {

    private val _userCoins = MutableStateFlow<List<CoinCapture>>(emptyList())
    val userCoins: StateFlow<List<CoinCapture>> = _userCoins.asStateFlow()

    private val _coinResults = MutableStateFlow<List<CoinResult>>(emptyList())
    val coinResults: StateFlow<List<CoinResult>> = _coinResults.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()


    init {
        viewModelScope.launch {
            checkLoginStatus()
            loadUserCoins()
        }
    }

    private suspend fun checkLoginStatus() {
        val session = authManager.getCurrentSession()
        _isLoggedIn.value = session != null
    }


    fun loadUserCoins() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val session = authManager.getCurrentSession()
                if (session != null && session.userId.isNotEmpty()) {
                    // Load actual data from Supabase
                    val result = coinCaptureService.getUserCoinCaptures(
                        accessToken = session.accessToken ?: "",
                        userId = session.userId
                    )

                    if (result.isSuccess) {
                        val captures = result.getOrNull() ?: emptyList()
                        _userCoins.value = captures

                        // Convert CoinCapture to CoinResult for UI display
                        val coinResultsList = captures.map { capture ->
                            convertToCoinResult(capture)
                        }
                        _coinResults.value = coinResultsList
                    } else {
                        // Handle error
                        println("Error loading coins: ${result.exceptionOrNull()?.message}")
                    }
                } else {
                    // Not logged in, show empty or demo data
                    _userCoins.value = emptyList()
                    _coinResults.value = getDemoCoinResults()
                }
            } catch (e: Exception) {
                println("Exception loading coins: ${e.message}")
                _userCoins.value = emptyList()
                _coinResults.value = getDemoCoinResults()
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Convert a CoinCapture from Supabase to a CoinResult for UI display
     */
    private fun convertToCoinResult(capture: CoinCapture): CoinResult {
        // Map the coin name to determine which CoinResult to create
        return when {
            capture.coin_name.contains("1", ignoreCase = true)
                    || capture.coin_name.contains("one", ignoreCase = true)
                    || capture.coin_name.contains("₱1") -> {
                MockCoinResults.getOnePeso().copy(
                    confidence = capture.confidence ?: 0.95f,
                    referencePrice = capture.reference_price
                )
            }
            capture.coin_name.contains("5", ignoreCase = true)
                    || capture.coin_name.contains("five", ignoreCase = true)
                    || capture.coin_name.contains("₱5") -> {
                MockCoinResults.getFivePeso().copy(
                    confidence = capture.confidence ?: 0.94f,
                    referencePrice = capture.reference_price
                )
            }
            capture.coin_name.contains("10", ignoreCase = true)
                    || capture.coin_name.contains("ten", ignoreCase = true)
                    || capture.coin_name.contains("₱10") -> {
                MockCoinResults.getTenPeso().copy(
                    confidence = capture.confidence ?: 0.96f,
                    referencePrice = capture.reference_price
                )
            }
            capture.coin_name.contains("20", ignoreCase = true)
                    || capture.coin_name.contains("twenty", ignoreCase = true)
                    || capture.coin_name.contains("₱20") -> {
                MockCoinResults.getTwentyPeso().copy(
                    confidence = capture.confidence ?: 0.98f,
                    referencePrice = capture.reference_price
                )
            }
            else -> {
                MockCoinResults.getNotNGC().copy(
                    denomination = capture.coin_name,
                    denominationSymbol = "?",
                    country = capture.country ?: "Philippines",
                    yearsOfMinting = capture.year ?: "Unknown",
                    confidence = capture.confidence ?: 0.5f,
                    referencePrice = capture.reference_price,
                    isNGC = false // Mark as not NGC since we couldn't identify
                )
            }
        }
    }

    /**
     * Get demo coin results for when user is not logged in
     */
    private fun getDemoCoinResults(): List<CoinResult> {
        return listOf(
            MockCoinResults.getOnePeso(),
            MockCoinResults.getFivePeso(),
            MockCoinResults.getTenPeso()
        )
    }

    /**
     * Refresh coin data
     */
    fun refreshCoins() {
        loadUserCoins()
    }

}
