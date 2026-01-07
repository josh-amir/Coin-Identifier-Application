package com.example.coinidentifier.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaActionSound

/**
 * Enhanced SoundHelper that uses Android's built-in camera shutter sound
 * for better user experience
 */
class SoundHelper(private val context: Context) {

    private var mediaActionSound: MediaActionSound? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    init {
        try {
            // Use Android's built-in camera shutter sound
            mediaActionSound = MediaActionSound().apply {
                load(MediaActionSound.SHUTTER_CLICK)
                load(MediaActionSound.FOCUS_COMPLETE)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Plays camera shutter sound (when taking photo)
     */
    fun playScanSound() {
        try {
            // Check if device is not in silent mode
            if (audioManager.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                mediaActionSound?.play(MediaActionSound.SHUTTER_CLICK)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Plays success sound (when coin is identified)
     */
    fun playSuccessSound() {
        try {
            // Check if device is not in silent mode
            if (audioManager.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                mediaActionSound?.play(MediaActionSound.FOCUS_COMPLETE)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Plays focus sound (when coin is detected/focused)
     */
    fun playFocusSound() {
        try {
            if (audioManager.ringerMode != AudioManager.RINGER_MODE_SILENT) {
                mediaActionSound?.play(MediaActionSound.FOCUS_COMPLETE)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Release resources
     */
    fun release() {
        try {
            mediaActionSound?.release()
            mediaActionSound = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}