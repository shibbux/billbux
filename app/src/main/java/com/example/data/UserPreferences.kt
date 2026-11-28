package com.example.data

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "billbux_user_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_CURRENCY = "currency_symbol"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_TIMEZONE = "timezone"
        const val DEFAULT_LANGUAGE = "en"
        const val DEFAULT_CURRENCY = "₹"
        const val DEFAULT_TIMEZONE = "Asia/Kolkata"
    }

    fun getLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
    }

    fun saveLanguage(langCode: String): Boolean {
        return prefs.edit().putString(KEY_LANGUAGE, langCode).commit()
    }

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false) && getUserName().isNotBlank()
    }

    fun getUserName(): String {
        return prefs.getString(KEY_USER_NAME, "").orEmpty()
    }

    fun saveOnboarding(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        return prefs.edit()
            .putString(KEY_USER_NAME, trimmed)
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .commit()
    }

    fun updateUserName(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        return prefs.edit()
            .putString(KEY_USER_NAME, trimmed)
            .commit()
    }

    fun getCurrency(): String {
        return prefs.getString(KEY_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
    }

    fun getTimezone(): String {
        return prefs.getString(KEY_TIMEZONE, DEFAULT_TIMEZONE) ?: DEFAULT_TIMEZONE
    }

    fun clear() {
        prefs.edit().clear().commit()
    }
}
