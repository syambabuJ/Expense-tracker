package com.example.expensetracker.models

data class AIResponse(
    val advice: String,
    val tips: List<String> = emptyList(),
    val savings: Double = 0.0,
    val category: String? = null
)

data class AIRequest(
    val expenses: List<ExpenseModel>,
    val budgets: List<BudgetModel>? = null,
    val month: String
)