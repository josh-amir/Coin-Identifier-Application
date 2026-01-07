package com.example.coinidentifier.utils
}
    }
        ERROR
        SUCCESS,
        LONG_PRESS,
        CLICK,
    enum class HapticType {

    }
        }
            })
                HapticType.SUCCESS, HapticType.ERROR -> 100
                HapticType.LONG_PRESS -> 50
                HapticType.CLICK -> 10
            vibrator.vibrate(when (type) {
            @Suppress("DEPRECATION")
        } else {
            vibrator.vibrate(effect)
            }
                HapticType.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 100, 50, 100), -1)
                HapticType.SUCCESS -> VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 50), -1)
                HapticType.LONG_PRESS -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticType.CLICK -> VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
            val effect = when (type) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    fun performHapticFeedback(type: HapticType = HapticType.CLICK) {

    }
        }
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            @Suppress("DEPRECATION")
        } else {
            vibratorManager.defaultVibrator
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    private val vibrator: Vibrator by lazy {

class HapticFeedbackHelper(private val context: Context) {

import android.os.VibratorManager
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.content.Context


