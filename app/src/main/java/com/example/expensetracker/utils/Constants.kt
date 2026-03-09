package com.example.expensetracker.utils

import com.example.expensetracker.R

object Constants {
    // Firebase Database References
    const val USERS_REF = "users"
    const val EXPENSES_REF = "expenses"
    const val BUDGETS_REF = "budgets"
    const val SETTINGS_REF = "settings"

    // API Endpoints
    const val CURRENCY_BASE_URL = "https://api.exchangerate-api.com/v4/"
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1/"

    // API Keys (Add these in local.properties)
    const val GEMINI_API_KEY = "YOUR_GEMINI_API_KEY"

    // Notification Channels
    const val CHANNEL_ID_BUDGET = "budget_alerts"
    const val CHANNEL_ID_TIPS = "ai_tips"
    const val CHANNEL_ID_REMINDER = "reminders"
    const val CHANNEL_ID_GENERAL = "general"

    // Notification IDs
    const val NOTIFICATION_ID_BUDGET = 1001
    const val NOTIFICATION_ID_TIPS = 1002
    const val NOTIFICATION_ID_REMINDER = 1003

    // Shared Preferences
    const val PREF_NAME = "ExpenseTrackerPrefs"
    const val PREF_CURRENCY = "selected_currency"
    const val PREF_FIRST_LAUNCH = "first_launch"
    const val PREF_NOTIFICATIONS = "notifications_enabled"
    const val PREF_DARK_MODE = "dark_mode"
    const val PREF_USER_ID = "user_id"

    // Budget Thresholds
    const val WARNING_THRESHOLD = 0.8 // 80%
    const val CRITICAL_THRESHOLD = 1.0 // 100%

    // Date Formats
    const val DATE_FORMAT_DISPLAY = "dd MMM yyyy"
    const val DATE_FORMAT_DB = "dd-MM-yyyy"
    const val DATE_FORMAT_MONTH = "MMM yyyy"
    const val DATE_FORMAT_MONTH_DB = "MM-yyyy"

    // Default Values
    const val DEFAULT_CURRENCY = "USD"
    const val DEFAULT_BUDGET_WARNING = 80

    // Intent Extras
    const val EXTRA_EXPENSE_ID = "expense_id"
    const val EXTRA_EXPENSE = "expense"
    const val EXTRA_BUDGET_ID = "budget_id"
    const val EXTRA_BUDGET = "budget"
    const val EXTRA_CATEGORY = "category"

    // Categories (must match arrays.xml)
    val CATEGORIES = listOf(
        "Food",
        "Shopping",
        "Transport",
        "Bills",
        "Entertainment",
        "Health",
        "Education",
        "Other"
    )

    // Category Colors (must match colors.xml)
    val CATEGORY_COLORS = mapOf(
        "Food" to R.color.food,
        "Shopping" to R.color.shopping,
        "Transport" to R.color.transport,
        "Bills" to R.color.bills,
        "Entertainment" to R.color.entertainment,
        "Health" to R.color.health,
        "Education" to R.color.education,
        "Other" to R.color.other
    )
}