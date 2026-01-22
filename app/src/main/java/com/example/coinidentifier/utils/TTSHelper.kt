package com.example.coinidentifier.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.*

/**
 * Singleton TTS Helper that persists across screens
 * This ensures announcements complete even when navigating between screens
 */
class TTSHelper(context: Context) {
    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false
    private val appContext = context.applicationContext

    companion object {
        @Volatile
        private var INSTANCE: TTSHelper? = null

        fun getInstance(context: Context): TTSHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TTSHelper(context).also { INSTANCE = it }
            }
        }
    }

    init {
        textToSpeech = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
                // Default speech rate
                textToSpeech?.setSpeechRate(0.9f)
                textToSpeech?.setPitch(1.0f)
                isInitialized = true
                Log.d("TTSHelper", "✅ TTS initialized successfully")
            } else {
                Log.e("TTSHelper", "❌ TTS initialization failed")
            }
        }

        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.d("TTSHelper", "🔊 Started: $utteranceId")
            }

            override fun onDone(utteranceId: String?) {
                Log.d("TTSHelper", "✅ Completed: $utteranceId")
            }

            override fun onError(utteranceId: String?) {
                Log.e("TTSHelper", "❌ Error: $utteranceId")
            }
        })
    }

    /**
     * Speak text with default settings
     */
    fun speak(text: String, utteranceId: String = "default") {
        if (isInitialized && textToSpeech != null) {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            Log.d("TTSHelper", "🔊 Speaking: $text")
        } else {
            Log.w("TTSHelper", "⚠️ TTS not ready, cannot speak: $text")
        }
    }

    /**
     * Speak text FASTER for quick UI states (like "Analyzing coin")
     * This ensures the announcement completes before UI transitions
     */
    fun speakFast(text: String, utteranceId: String = "fast") {
        if (isInitialized && textToSpeech != null) {
            // Temporarily increase speech rate for faster delivery
            textToSpeech?.setSpeechRate(1.2f)
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            Log.d("TTSHelper", "⚡ Speaking FAST: $text")

            // Reset to normal speed after a delay
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                textToSpeech?.setSpeechRate(0.9f)
            }, 1000)
        }
    }

    /**
     * Queue announcement (doesn't interrupt current speech)
     */
    fun speakQueued(text: String, utteranceId: String = "queued") {
        if (isInitialized && textToSpeech != null) {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_ADD, null, utteranceId)
            Log.d("TTSHelper", "📋 Queued: $text")
        }
    }

    /**
     * ✅ FIXED: Announce camera ready in TWO parts with proper sequencing
     * Part 1: "Camera ready"
     * Part 2: "Position the coin in the center, then tap the capture button"
     */
    fun announceCameraReady() {
        speak("Camera ready", "camera_ready")
    }

    /**
     * Announce positioning instructions (queued after camera ready)
     */
    fun announcePositioning() {
        speakQueued(
            "Position the coin in the center, then tap the capture button",
            "camera_instructions"
        )
    }

    /**
     * Announce coin denomination with proper pronunciation
     */
    fun announceCoin(denomination: String) {
        val denominationLower = denomination.lowercase().trim()

        val announcement = when {
            // Match "1 peso", "1php", "₱1", "one peso"
            denominationLower.contains("1 peso") ||
                    denominationLower == "₱1" ||
                    denominationLower == "1php" ||
                    denominationLower.contains("one peso") ->
                "One Philippine Peso"

            // Match "5 peso", "5php", "₱5", "five peso"
            denominationLower.contains("5 peso") ||
                    denominationLower == "₱5" ||
                    denominationLower == "5php" ||
                    denominationLower.contains("five peso") ->
                "Five Philippine Pesos"

            // Match "10 peso", "10php", "₱10", "ten peso"
            denominationLower.contains("10 peso") ||
                    denominationLower == "₱10" ||
                    denominationLower == "10php" ||
                    denominationLower.contains("ten peso") ->
                "Ten Philippine Pesos"

            // Match "20 peso", "20php", "₱20", "twenty peso"
            denominationLower.contains("20 peso") ||
                    denominationLower == "₱20" ||
                    denominationLower == "20php" ||
                    denominationLower.contains("twenty peso") ->
                "Twenty Philippine Pesos"

            else -> "Coin identified: $denomination"
        }

        Log.d("TTSHelper", "📢 Input: '$denomination' → Speaking: '$announcement'")
        // Use speakQueued so it doesn't interrupt "Analyzing" announcement
        speakQueued(announcement, "coin_result")
    }

    /**
     * Stop current speech immediately
     */
    fun stop() {
        textToSpeech?.stop()
        Log.d("TTSHelper", "⏹️ Stopped speech")
    }

    /**
     * Check if TTS is ready to use
     */
    fun isReady(): Boolean = isInitialized

    fun release() {
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
            textToSpeech = null
            isInitialized = false
            Log.d("TTSHelper", "🔇 TTS released")
        } catch (e: Exception) {
            Log.e("TTSHelper", "❌ Error releasing TTS: ${e.message}")
        }
    }

    /**
     * Clean up resources - should only be called when app is destroyed
     * NOT when navigating between screens
     */
    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isInitialized = false
        INSTANCE = null
        Log.d("TTSHelper", "🔇 TTS shutdown")
    }
}