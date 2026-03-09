package com.example.expensetracker.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ExpenseModel(
    var id: String = "",
    var amount: Double = 0.0,
    var category: String = "",
    var date: String = "",
    var note: String = "",
    var timestamp: Long = System.currentTimeMillis(),
    var currency: String = "USD",
    var convertedAmount: Double = 0.0
) : Parcelable {

    // Helper function to check if expense is from current month
    fun isCurrentMonth(currentMonth: String): Boolean {
        return date.substring(3) == currentMonth // dd-MM-yyyy -> MM-yyyy
    }
}