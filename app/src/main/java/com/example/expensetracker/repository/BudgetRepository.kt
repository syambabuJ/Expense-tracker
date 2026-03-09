package com.example.expensetracker.repository

import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.BudgetModel
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.BudgetStatus
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import kotlinx.coroutines.flow.Flow

class BudgetRepository private constructor(
    private val authManager: AuthManager,
    private val databaseManager: DatabaseManager
) {

    companion object {
        @Volatile
        private var instance: BudgetRepository? = null

        fun getInstance(
            authManager: AuthManager,
            databaseManager: DatabaseManager
        ): BudgetRepository {
            return instance ?: synchronized(this) {
                instance ?: BudgetRepository(authManager, databaseManager).also { instance = it }
            }
        }
    }

    private val userId: String?
        get() = authManager.currentUserId

    suspend fun addBudget(budget: BudgetModel): Result<String> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.addBudget(uid, budget)
    }

    fun getAllBudgets(): Flow<List<BudgetModel>> {
        val uid = userId ?: throw IllegalStateException("User not logged in")
        return databaseManager.getBudgets(uid)
    }

    suspend fun updateBudget(budget: BudgetModel): Result<Unit> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.updateBudget(uid, budget)
    }

    suspend fun deleteBudget(budgetId: String): Result<Unit> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.deleteBudget(uid, budgetId)
    }

    suspend fun getBudgetByCategory(category: String, month: String): Result<BudgetModel?> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.getBudgetByCategory(uid, category, month)
    }

    suspend fun calculateBudgetProgress(
        budgets: List<BudgetModel>,
        expenses: List<ExpenseModel>,
        month: String
    ): List<BudgetProgress> {
        return budgets.map { budget ->
            val spent = expenses
                .filter { it.category == budget.category && it.isCurrentMonth(month) }
                .sumOf { it.amount }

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
                remaining = budget.monthlyLimit - spent,
                percentageUsed = percentageUsed,
                isOverBudget = spent > budget.monthlyLimit,
                isNearLimit = percentageUsed >= budget.warningThreshold,
                status = status
            )
        }
    }

    suspend fun getCurrentMonthBudgets(budgets: List<BudgetModel>): List<BudgetModel> {
        val currentMonth = DateHelper.getCurrentMonth()
        return budgets.filter { it.month == currentMonth }
    }

    suspend fun checkBudgetAlerts(
        budgets: List<BudgetModel>,
        expenses: List<ExpenseModel>,
        month: String
    ): List<BudgetProgress> {
        val progress = calculateBudgetProgress(budgets, expenses, month)
        return progress.filter {
            it.isNearLimit || it.isOverBudget
        }
    }
}