package com.example.coinidentifier.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticFeedbackHelper(private val context: Context) {

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun performHapticFeedback(type: HapticType = HapticType.CLICK) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (type) {
                HapticType.CLICK -> VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticType.LONG_PRESS -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                // ✅ ENHANCED: Stronger, more noticeable success pattern
                HapticType.SUCCESS -> VibrationEffect.createWaveform(
                    longArrayOf(0, 100, 50, 100, 50, 100), // Longer vibrations with pauses
                    intArrayOf(0, 200, 0, 200, 0, 200),    // Stronger amplitude
                    -1
                )
                // ✅ ENHANCED: Distinct error pattern
                HapticType.ERROR -> VibrationEffect.createWaveform(
                    longArrayOf(0, 150, 100, 150),
                    intArrayOf(0, 255, 0, 255),
                    -1
                )
                // ✅ NEW: Strong capture feedback
                HapticType.CAPTURE -> VibrationEffect.createOneShot(80, 255) // Max amplitude, longer duration
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(when (type) {
                HapticType.CLICK -> 10
                HapticType.LONG_PRESS -> 50
                HapticType.CAPTURE -> 80  // ✅ NEW: Stronger capture
                HapticType.SUCCESS -> 150
                HapticType.ERROR -> 200
            })
        }
    }

    enum class HapticType {
        CLICK,
        LONG_PRESS,
        CAPTURE,   // ✅ NEW: For camera capture
        SUCCESS,   // ✅ For successful coin identification
        ERROR
    }
}