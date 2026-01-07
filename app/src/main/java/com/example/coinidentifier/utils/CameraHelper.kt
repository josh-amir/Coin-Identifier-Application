package com.example.coinidentifier.utils

import android.content.Context
import androidx.camera.core.ImageCapture

class CameraHelper(private val context: Context) {

    private val settingsManager = SettingsManager.getInstance(context)

    fun getImageCaptureUseCase(): ImageCapture {
        val quality = if (settingsManager.highQualityCamera.value) {
            ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
        } else {
            ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        }

        return ImageCapture.Builder()
            .setCaptureMode(quality)
            .build()
    }

    fun shouldShowGrid(): Boolean {
        return settingsManager.showGrid.value
    }

    fun shouldAutoIdentify(): Boolean {
        return settingsManager.autoIdentify.value
    }

    fun getConfidenceThreshold(): Float {
        return settingsManager.confidenceThreshold.value
    }

    fun shouldAutoSave(): Boolean {
        return settingsManager.autoSaveEnabled.value
    }
}

