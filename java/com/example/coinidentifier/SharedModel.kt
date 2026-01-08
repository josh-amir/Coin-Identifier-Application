package com.example.coinidentifier

import androidx.lifecycle.ViewModel
import com.example.coinidentifier.data.CoinPrediction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// SharedViewModel.kt
class SharedViewModel : ViewModel() {
    private val _capturedImage = MutableStateFlow<String?>(null)
    private val _coinPrediction = MutableStateFlow<CoinPrediction?>(null)
    private val _coinResult = MutableStateFlow<CoinResult?>(null)

    val capturedImage: StateFlow<String?> = _capturedImage.asStateFlow()
    val coinPrediction: StateFlow<CoinPrediction?> = _coinPrediction.asStateFlow()
    val coinResult: StateFlow<CoinResult?> = _coinResult.asStateFlow()

    fun setCapturedData(imagePath: String, prediction: CoinPrediction?) {
        _capturedImage.value = imagePath
        _coinPrediction.value = prediction

        // Convert to CoinResult
        val result = prediction?.toCoinResult()
        _coinResult.value = result
    }

    fun clearData() {
        _capturedImage.value = null
        _coinPrediction.value = null
        _coinResult.value = null
    }
}