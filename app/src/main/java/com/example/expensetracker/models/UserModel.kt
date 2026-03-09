package com.example.expensetracker.models

data class UserModel(
    var uid: String = "",
    var email: String = "",
    var name: String = "",
    var createdAt: String = "",
    var currency: String = "USD",
    var notificationsEnabled: Boolean = true,
    var monthlyIncome: Double = 0.0,
    var savingsGoal: Double = 0.0
)