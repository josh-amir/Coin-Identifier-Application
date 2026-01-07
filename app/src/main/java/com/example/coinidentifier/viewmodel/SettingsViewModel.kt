package com.example.coinidentifier.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coinidentifier.utils.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsManager = SettingsManager.getInstance(application)

    // Expose settings as StateFlows
    val soundEnabled: StateFlow<Boolean> = settingsManager.soundEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val autoSaveEnabled: StateFlow<Boolean> = settingsManager.autoSaveEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val highQualityCamera: StateFlow<Boolean> = settingsManager.highQualityCamera
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val autoIdentify: StateFlow<Boolean> = settingsManager.autoIdentify
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val showGrid: StateFlow<Boolean> = settingsManager.showGrid
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val notificationsEnabled: StateFlow<Boolean> = settingsManager.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val hapticFeedback: StateFlow<Boolean> = settingsManager.hapticFeedback
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val confidenceThreshold: StateFlow<Float> = settingsManager.confidenceThreshold
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.7f)

    // Update functions
    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setSoundEnabled(enabled)
        }
    }

    fun setAutoSaveEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setAutoSaveEnabled(enabled)
        }
    }

    fun setHighQualityCamera(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setHighQualityCamera(enabled)
        }
    }

    fun setAutoIdentify(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setAutoIdentify(enabled)
        }
    }

    fun setShowGrid(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setShowGrid(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setNotificationsEnabled(enabled)
        }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setHapticFeedback(enabled)
        }
    }

    fun setConfidenceThreshold(threshold: Float) {
        viewModelScope.launch {
            settingsManager.setConfidenceThreshold(threshold)
        }
    }
}

