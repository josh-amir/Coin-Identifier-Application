package com.example.coinidentifier.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    private val appContext = context.applicationContext

    // Settings state flows
    private val _soundEnabled = MutableStateFlow(prefs.getBoolean("sound_enabled", true))
    val soundEnabled: StateFlow<Boolean> = _soundEnabled

    private val _autoSaveEnabled = MutableStateFlow(prefs.getBoolean("auto_save_enabled", true))
    val autoSaveEnabled: StateFlow<Boolean> = _autoSaveEnabled

    private val _highQualityCamera = MutableStateFlow(prefs.getBoolean("high_quality_camera", true))
    val highQualityCamera: StateFlow<Boolean> = _highQualityCamera

    private val _autoIdentify = MutableStateFlow(prefs.getBoolean("auto_identify", false))
    val autoIdentify: StateFlow<Boolean> = _autoIdentify

    private val _showGrid = MutableStateFlow(prefs.getBoolean("show_grid", false))
    val showGrid: StateFlow<Boolean> = _showGrid

    private val _notificationsEnabled = MutableStateFlow(prefs.getBoolean("notifications_enabled", true))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled

    private val _hapticFeedback = MutableStateFlow(prefs.getBoolean("haptic_feedback", true))
    val hapticFeedback: StateFlow<Boolean> = _hapticFeedback

    // ✅ CHANGED: Default to TRUE
    private val _ttsEnabled = MutableStateFlow(prefs.getBoolean("tts_enabled", true))
    val ttsEnabled: StateFlow<Boolean> = _ttsEnabled

    private val _confidenceThreshold = MutableStateFlow(prefs.getFloat("confidence_threshold", 0.7f))
    val confidenceThreshold: StateFlow<Float> = _confidenceThreshold

    // Language preference (default: English)
    private val _currentLanguage = MutableStateFlow(prefs.getString("app_language", "en") ?: "en")
    val currentLanguage: StateFlow<String> = _currentLanguage

    // ✅ ADD: Initialize TTS on app start if enabled
    init {
        if (_ttsEnabled.value) {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                TTSHelper.getInstance(appContext)
                android.util.Log.d("SettingsManager", "✅ TTS initialized on app start")
            }
        }
    }

    // Update functions
    fun setSoundEnabled(enabled: Boolean) {
        _soundEnabled.value = enabled
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
    }

    fun setAutoSaveEnabled(enabled: Boolean) {
        _autoSaveEnabled.value = enabled
        prefs.edit().putBoolean("auto_save_enabled", enabled).apply()
    }

    fun setHighQualityCamera(enabled: Boolean) {
        _highQualityCamera.value = enabled
        prefs.edit().putBoolean("high_quality_camera", enabled).apply()
    }

    fun setAutoIdentify(enabled: Boolean) {
        _autoIdentify.value = enabled
        prefs.edit().putBoolean("auto_identify", enabled).apply()
    }

    fun setShowGrid(enabled: Boolean) {
        _showGrid.value = enabled
        prefs.edit().putBoolean("show_grid", enabled).apply()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun setHapticFeedback(enabled: Boolean) {
        _hapticFeedback.value = enabled
        prefs.edit().putBoolean("haptic_feedback", enabled).apply()
    }

    fun setTTSEnabled(enabled: Boolean) {
        _ttsEnabled.value = enabled
        prefs.edit().putBoolean("tts_enabled", enabled).apply()
    }

    fun setConfidenceThreshold(threshold: Float) {
        _confidenceThreshold.value = threshold
        prefs.edit().putFloat("confidence_threshold", threshold).apply()
    }

    fun setCurrentLanguage(languageCode: String) {
        _currentLanguage.value = languageCode
        prefs.edit().putString("app_language", languageCode).apply()
    }

    fun getCurrentLanguage(): String {
        return prefs.getString("app_language", "en") ?: "en"
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingsManager? = null

        fun getInstance(context: Context): SettingsManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}