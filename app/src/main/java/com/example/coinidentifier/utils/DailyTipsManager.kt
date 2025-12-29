package com.example.coinidentifier.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.coinidentifier.FrontEndUIUX.Screens.notifications.DailyTip
import com.example.coinidentifier.FrontEndUIUX.Screens.notifications.allDailyTips
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manages daily tip rotation and delivery
 * Automatically sends one new tip per day
 */
object DailyTipsManager {

    private const val PREFS_NAME = "daily_tips_prefs"
    private const val KEY_LAST_TIP_DATE = "last_tip_date"
    private const val KEY_LAST_TIP_INDEX = "last_tip_index"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Get today's date as a string (format: yyyy-MM-dd)
     */
    private fun getTodayDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    /**
     * Check if a new daily tip should be sent
     * Returns the tip if it's a new day, null otherwise
     */
    fun checkAndGetDailyTip(context: Context): DailyTip? {
        val prefs = getPrefs(context)
        val today = getTodayDate()
        val lastTipDate = prefs.getString(KEY_LAST_TIP_DATE, "")

        // If we already sent a tip today, return null
        if (lastTipDate == today) {
            return null
        }

        // Get the next tip in rotation
        val lastIndex = prefs.getInt(KEY_LAST_TIP_INDEX, -1)
        val nextIndex = (lastIndex + 1) % allDailyTips.size
        val todaysTip = allDailyTips[nextIndex]

        // Save that we sent a tip today
        prefs.edit()
            .putString(KEY_LAST_TIP_DATE, today)
            .putInt(KEY_LAST_TIP_INDEX, nextIndex)
            .apply()

        return todaysTip
    }

    /**
     * Get the current tip of the day (without marking as sent)
     * Useful for displaying in UI
     */
    fun getTodaysTip(context: Context): DailyTip {
        val prefs = getPrefs(context)
        val lastIndex = prefs.getInt(KEY_LAST_TIP_INDEX, -1)
        val currentIndex = if (lastIndex == -1) 0 else lastIndex
        return allDailyTips[currentIndex]
    }

    /**
     * Manually trigger sending today's tip (useful for testing)
     */
    fun forceSendTodaysTip(context: Context): DailyTip {
        val prefs = getPrefs(context)
        val lastIndex = prefs.getInt(KEY_LAST_TIP_INDEX, -1)
        val nextIndex = (lastIndex + 1) % allDailyTips.size
        val todaysTip = allDailyTips[nextIndex]

        prefs.edit()
            .putString(KEY_LAST_TIP_DATE, getTodayDate())
            .putInt(KEY_LAST_TIP_INDEX, nextIndex)
            .apply()

        return todaysTip
    }

    /**
     * Reset the daily tips rotation (for testing)
     */
    fun resetTipsRotation(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}