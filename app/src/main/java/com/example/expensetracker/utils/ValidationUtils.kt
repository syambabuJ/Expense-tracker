package com.example.expensetracker.utils

import android.util.Patterns

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    fun isValidAmount(amount: String): Boolean {
        return try {
            val value = amount.toDouble()
            value > 0
        } catch (e: Exception) {
            false
        }
    }

    fun isValidCategory(category: String): Boolean {
        return category.isNotBlank() && Constants.CATEGORIES.contains(category)
    }

    fun isValidBudgetLimit(limit: String): Boolean {
        return try {
            val value = limit.toDouble()
            value > 0 && value < 1000000
        } catch (e: Exception) {
            false
        }
    }

    fun getEmailError(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !isValidEmail(email) -> "Enter a valid email"
            else -> null
        }
    }

    fun getPasswordError(password: String): String? {
        return when {
            password.isBlank() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    fun getConfirmPasswordError(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isBlank() -> "Please confirm your password"
            password != confirmPassword -> "Passwords do not match"
            else -> null
        }
    }

    fun getAmountError(amount: String): String? {
        return when {
            amount.isBlank() -> "Amount is required"
            !isValidAmount(amount) -> "Enter a valid amount"
            else -> null
        }
    }
}