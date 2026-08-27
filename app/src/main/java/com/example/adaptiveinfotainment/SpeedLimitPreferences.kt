package com.example.adaptiveinfotainment

import android.content.Context

class SpeedLimitPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("speed_limit_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CUSTOM_LIMIT = "custom_speed_limit"
        private const val KEY_HAS_CUSTOM = "has_custom_limit"
        const val DEFAULT_LIMIT_MPH = 50f
    }

    fun getActiveLimit(): Float {
        return if (hasCustomLimit()) {
            prefs.getFloat(KEY_CUSTOM_LIMIT, DEFAULT_LIMIT_MPH)
        } else {
            DEFAULT_LIMIT_MPH
        }
    }

    fun hasCustomLimit(): Boolean {
        return prefs.getBoolean(KEY_HAS_CUSTOM, false)
    }

    fun setCustomLimit(limitMph: Float) {
        prefs.edit()
            .putFloat(KEY_CUSTOM_LIMIT, limitMph)
            .putBoolean(KEY_HAS_CUSTOM, true)
            .apply()
    }

    fun clearCustomLimit() {
        prefs.edit()
            .putBoolean(KEY_HAS_CUSTOM, false)
            .apply()
    }
}