package com.example.coinidentifier.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.AudioAttributes

class SoundHelper(private val context: Context) {

    private var scanSound: MediaPlayer? = null
    private var successSound: MediaPlayer? = null

    fun playScanSound() {
        try {
            scanSound?.release()
            scanSound = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .build()
                )
                // Using system sound - replace with custom sound if needed
                setDataSource(context, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playSuccessSound() {
        try {
            successSound?.release()
            successSound = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .build()
                )
                setDataSource(context, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun release() {
        scanSound?.release()
        successSound?.release()
        scanSound = null
        successSound = null
    }
}

