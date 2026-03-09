package com.example.expensetracker.utils

import com.example.expensetracker.models.BudgetModel
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.models.ExpenseModel

object BudgetCalculator {

    fun calculateCategorySpent(
        expenses: List<ExpenseModel>,
        category: String,
        month: String
    ): Double {
        return expenses
            .filter { it.category == category && it.isCurrentMonth(month) }
            .sumOf { it.amount }
    }

    fun calculateAllBudgetsProgress(
        budgets: List<BudgetModel>,
        expenses: List<ExpenseModel>,
        currentMonth: String
    ): List<BudgetProgress> {
        return budgets.map { budget ->
            val spent = calculateCategorySpent(expenses, budget.category, currentMonth)
            val remaining = budget.monthlyLimit - spent
            val percentageUsed = if (budget.monthlyLimit > 0) {
                (spent / budget.monthlyLimit) * 100
            } else 0.0

            val status = when {
                spent > budget.monthlyLimit -> BudgetStatus.OVERSPENT
                percentageUsed >= 90 -> BudgetStatus.CRITICAL
                percentageUsed >= budget.warningThreshold -> BudgetStatus.WARNING
                else -> BudgetStatus.SAFE
            }

            BudgetProgress(
                budget = budget,
                spent = spent,
                remaining = remaining,
                percentageUsed = percentageUsed,
                isOverBudget = spent > budget.monthlyLimit,
                isNearLimit = percentageUsed >= budget.warningThreshold,
                status = status
            )
        }
    }

    fun getBudgetStatusColor(status: BudgetStatus): Int {
        return when (status) {
            BudgetStatus.SAFE -> R.color.budget_green
            BudgetStatus.WARNING -> R.color.budget_yellow
            BudgetStatus.CRITICAL -> R.color.budget_red
            BudgetStatus.OVERSPENT -> R.color.error
        }
    }

    fun getBudgetStatusText(status: BudgetStatus): String {
        return when (status) {
            BudgetStatus.SAFE -> "On Track"
            BudgetStatus.WARNING -> "Near Limit"
            BudgetStatus.CRITICAL -> "Critical"
            BudgetStatus.OVERSPENT -> "Overspent"
        }
    }

    fun calculateTotalBudget(budgets: List<BudgetModel>): Double {
        return budgets.sumOf { it.monthlyLimit }
    }

    fun calculateTotalSpent(expenses: List<ExpenseModel>, month: String): Double {
        return expenses
            .filter { it.isCurrentMonth(month) }
            .sumOf { it.amount }
    }

    fun getRecommendedBudget(monthlyIncome: Double): Map<String, Double> {
        return mapOf(
            "Needs" to monthlyIncome * 0.5,      // 50% - Rent, Food, Bills
            "Wants" to monthlyIncome * 0.3,      // 30% - Shopping, Entertainment
            "Savings" to monthlyIncome * 0.2     // 20% - Investments, Emergency
        )
    }

    fun calculateDailyBudget(budget: Double, daysLeft: Int): Double {
        return if (daysLeft > 0) budget / daysLeft else 0.0
    }

    fun predictEndOfMonthTotal(spent: Double, dayOfMonth: Int): Double {
        val daysInMonth = DateHelper.getDaysInMonth()
        val averagePerDay = spent / dayOfMonth
        return averagePerDay * daysInMonth
    }
}