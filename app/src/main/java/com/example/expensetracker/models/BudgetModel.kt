package com.example.expensetracker.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BudgetModel(
    var id: String = "",
    var category: String = "",
    var monthlyLimit: Double = 0.0,
    var month: String = "", // Format: MM-yyyy
    var warningThreshold: Int = 80, // Percentage
    var notificationsEnabled: Boolean = true,
    var createdAt: Long = System.currentTimeMillis(),
    var lastUpdated: Long = System.currentTimeMillis()
) : Parcelable

// For budget progress tracking
data class BudgetProgress(
    val budget: BudgetModel,
    val spent: Double,
    val remaining: Double,
    val percentageUsed: Double,
    val isOverBudget: Boolean,
    val isNearLimit: Boolean,
    val status: BudgetStatus
)

enum class BudgetStatus {
    SAFE,       // Under 70%
    WARNING,    // 70-90%
    CRITICAL,   // 90-100%
    OVERSPENT   // Over 100%
}