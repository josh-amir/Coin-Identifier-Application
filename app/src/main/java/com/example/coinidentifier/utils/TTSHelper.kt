package com.example.coinidentifier.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.*

class TTSHelper(context: Context) {
    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false

    init {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
                // Set speech rate for consistent, clear pronunciation across all devices
                // 0.9f is slightly slower than default but not sluggish
                textToSpeech?.setSpeechRate(0.9f)
                // Set pitch to normal for natural-sounding voice
                textToSpeech?.setPitch(1.0f)
                isInitialized = true
            }
        }

        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {}
            override fun onError(utteranceId: String?) {}
        })
    }

    fun speak(text: String) {
        if (isInitialized && textToSpeech != null) {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "coinIdentification")
        }
    }

    fun announceCoin(denomination: String) {
        val announcement = when (denomination.lowercase()) {
            "1 peso", "₱1", "1php" -> "One Philippine Peso"
            "5 peso", "₱5", "5php" -> "Five Philippine Pesos"
            "10 peso", "₱10", "10php" -> "Ten Philippine Pesos"
            "20 peso", "₱20", "20php" -> "Twenty Philippine Pesos"
            else -> "Coin identified: $denomination"
        }
        speak(announcement)
    }

    fun stop() {
        textToSpeech?.stop()
    }

    fun release() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isInitialized = false
    }

    fun isReady(): Boolean = isInitialized
}
