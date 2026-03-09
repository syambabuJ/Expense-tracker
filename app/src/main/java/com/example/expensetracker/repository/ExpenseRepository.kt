package com.example.expensetracker.repository

import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.utils.DateHelper
import kotlinx.coroutines.flow.Flow

class ExpenseRepository private constructor(
    private val authManager: AuthManager,
    private val databaseManager: DatabaseManager
) {

    companion object {
        @Volatile
        private var instance: ExpenseRepository? = null

        fun getInstance(
            authManager: AuthManager,
            databaseManager: DatabaseManager
        ): ExpenseRepository {
            return instance ?: synchronized(this) {
                instance ?: ExpenseRepository(authManager, databaseManager).also { instance = it }
            }
        }
    }

    private val userId: String?
        get() = authManager.currentUserId

    suspend fun addExpense(expense: ExpenseModel): Result<String> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.addExpense(uid, expense)
    }

    fun getAllExpenses(): Flow<List<ExpenseModel>> {
        val uid = userId ?: throw IllegalStateException("User not logged in")
        return databaseManager.getExpenses(uid)
    }

    suspend fun updateExpense(expense: ExpenseModel): Result<Unit> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.updateExpense(uid, expense)
    }

    suspend fun deleteExpense(expenseId: String): Result<Unit> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.deleteExpense(uid, expenseId)
    }

    suspend fun getExpenseById(expenseId: String): Result<ExpenseModel?> {
        val uid = userId ?: return Result.failure(Exception("User not logged in"))
        return databaseManager.getExpenseById(uid, expenseId)
    }

    suspend fun getCurrentMonthExpenses(expenses: List<ExpenseModel>): List<ExpenseModel> {
        val currentMonth = DateHelper.getCurrentMonth()
        return expenses.filter { it.isCurrentMonth(currentMonth) }
    }

    suspend fun getTotalForCurrentMonth(expenses: List<ExpenseModel>): Double {
        return getCurrentMonthExpenses(expenses).sumOf { it.amount }
    }

    suspend fun getTotalByCategory(expenses: List<ExpenseModel>, category: String, month: String): Double {
        return expenses
            .filter { it.category == category && it.isCurrentMonth(month) }
            .sumOf { it.amount }
    }

    suspend fun getCategoryTotals(expenses: List<ExpenseModel>, month: String): Map<String, Double> {
        return expenses
            .filter { it.isCurrentMonth(month) }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { e -> e.amount } }
    }
}