package com.example.expensetracker.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPrefManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.PREF_NAME, Context.MODE_PRIVATE
    )

    companion object {
        @Volatile
        private var instance: SharedPrefManager? = null

        fun getInstance(context: Context): SharedPrefManager {
            return instance ?: synchronized(this) {
                instance ?: SharedPrefManager(context).also { instance = it }
            }
        }
    }

    // User session
    fun saveUserId(userId: String) {
        prefs.edit().putString(Constants.PREF_USER_ID, userId).apply()
    }

    fun getUserId(): String? {
        return prefs.getString(Constants.PREF_USER_ID, null)
    }

    fun clearUserId() {
        prefs.edit().remove(Constants.PREF_USER_ID).apply()
    }

    // Currency preference
    fun saveCurrency(currency: String) {
        prefs.edit().putString(Constants.PREF_CURRENCY, currency).apply()
    }

    fun getCurrency(): String {
        return prefs.getString(Constants.PREF_CURRENCY, Constants.DEFAULT_CURRENCY) ?: Constants.DEFAULT_CURRENCY
    }

    // First launch
    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(Constants.PREF_FIRST_LAUNCH, true)
    }

    fun setFirstLaunchDone() {
        prefs.edit().putBoolean(Constants.PREF_FIRST_LAUNCH, false).apply()
    }

    // Notifications preference
    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean(Constants.PREF_NOTIFICATIONS, true)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_NOTIFICATIONS, enabled).apply()
    }

    // Dark mode preference
    fun isDarkModeEnabled(): Boolean {
        return prefs.getBoolean(Constants.PREF_DARK_MODE, false)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_DARK_MODE, enabled).apply()
    }

    // Clear all preferences (logout)
    fun clear() {
        prefs.edit().clear().apply()
    }
}