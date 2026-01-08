package com.example.coinidentifier.data



import com.example.coinidentifier.CoinResult
import com.example.coinidentifier.MockCoinResults
import com.example.coinidentifier.backend.models.CoinSummary
import com.example.coinidentifier.backend.services.CoinCapture

fun CoinCapture.toCoinResult(): CoinResult {
    return when {
        this.coin_name.contains("1", ignoreCase = true)
                || this.coin_name.contains("one", ignoreCase = true)
                || this.coin_name.contains("₱1") -> {
            MockCoinResults.getOnePeso().copy(
                confidence = this.confidence ?: 0.95f,
                referencePrice = this.reference_price,
                // You can add more customizations based on the captured data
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
            // Create a generic CoinResult from the captured data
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

fun CoinCapture.toSummary(): CoinSummary {
    return CoinSummary(
        name = coin_name,
        imageUrl = image_url,
        confidence = confidence ?: 0f
    )
}
