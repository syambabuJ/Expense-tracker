package com.example.expensetracker.firebase

import android.util.Log
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.models.BudgetModel
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class DatabaseManager {

    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val reference: DatabaseReference = database.reference

    companion object {
        @Volatile
        private var instance: DatabaseManager? = null

        fun getInstance(): DatabaseManager {
            return instance ?: synchronized(this) {
                instance ?: DatabaseManager().also { instance = it }
            }
        }
    }

    // Get user's expenses reference
    private fun getExpensesRef(userId: String): DatabaseReference {
        return reference.child("users").child(userId).child("expenses")
    }

    // Get user's budgets reference
    private fun getBudgetsRef(userId: String): DatabaseReference {
        return reference.child("users").child(userId).child("budgets")
    }

    // Get user's settings reference
    private fun getSettingsRef(userId: String): DatabaseReference {
        return reference.child("users").child(userId).child("settings")
    }

    // ============ EXPENSE OPERATIONS ============

    suspend fun addExpense(userId: String, expense: ExpenseModel): Result<String> {
        return try {
            val expenseId = getExpensesRef(userId).push().key ?: throw Exception("Failed to generate key")
            expense.id = expenseId
            getExpensesRef(userId).child(expenseId).setValue(expense).await()
            Result.success(expenseId)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Add expense error: ${e.message}")
            Result.failure(e)
        }
    }

    fun getExpenses(userId: String): Flow<List<ExpenseModel>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val expenses = mutableListOf<ExpenseModel>()
                for (expenseSnapshot in snapshot.children) {
                    val expense = expenseSnapshot.getValue(ExpenseModel::class.java)
                    expense?.let { expenses.add(it) }
                }
                trySend(expenses).isSuccess
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        getExpensesRef(userId).addValueEventListener(listener)

        awaitClose { getExpensesRef(userId).removeEventListener(listener) }
    }

    suspend fun updateExpense(userId: String, expense: ExpenseModel): Result<Unit> {
        return try {
            getExpensesRef(userId).child(expense.id).setValue(expense).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Update expense error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(userId: String, expenseId: String): Result<Unit> {
        return try {
            getExpensesRef(userId).child(expenseId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Delete expense error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getExpenseById(userId: String, expenseId: String): Result<ExpenseModel?> {
        return try {
            val snapshot = getExpensesRef(userId).child(expenseId).get().await()
            val expense = snapshot.getValue(ExpenseModel::class.java)
            Result.success(expense)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Get expense error: ${e.message}")
            Result.failure(e)
        }
    }

    // ============ BUDGET OPERATIONS ============

    suspend fun addBudget(userId: String, budget: BudgetModel): Result<String> {
        return try {
            val budgetId = getBudgetsRef(userId).push().key ?: throw Exception("Failed to generate key")
            budget.id = budgetId
            getBudgetsRef(userId).child(budgetId).setValue(budget).await()
            Result.success(budgetId)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Add budget error: ${e.message}")
            Result.failure(e)
        }
    }

    fun getBudgets(userId: String): Flow<List<BudgetModel>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val budgets = mutableListOf<BudgetModel>()
                for (budgetSnapshot in snapshot.children) {
                    val budget = budgetSnapshot.getValue(BudgetModel::class.java)
                    budget?.let { budgets.add(it) }
                }
                trySend(budgets).isSuccess
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        getBudgetsRef(userId).addValueEventListener(listener)

        awaitClose { getBudgetsRef(userId).removeEventListener(listener) }
    }

    suspend fun updateBudget(userId: String, budget: BudgetModel): Result<Unit> {
        return try {
            getBudgetsRef(userId).child(budget.id).setValue(budget).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Update budget error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteBudget(userId: String, budgetId: String): Result<Unit> {
        return try {
            getBudgetsRef(userId).child(budgetId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Delete budget error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getBudgetByCategory(userId: String, category: String, month: String): Result<BudgetModel?> {
        return try {
            val snapshot = getBudgetsRef(userId)
                .orderByChild("category")
                .equalTo(category)
                .get().await()

            for (budgetSnapshot in snapshot.children) {
                val budget = budgetSnapshot.getValue(BudgetModel::class.java)
                if (budget?.month == month) {
                    return Result.success(budget)
                }
            }
            Result.success(null)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Get budget by category error: ${e.message}")
            Result.failure(e)
        }
    }

    // ============ SETTINGS OPERATIONS ============

    suspend fun saveUserCurrency(userId: String, currency: String): Result<Unit> {
        return try {
            getSettingsRef(userId).child("currency").setValue(currency).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Save currency error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getUserCurrency(userId: String): Result<String> {
        return try {
            val snapshot = getSettingsRef(userId).child("currency").get().await()
            val currency = snapshot.getValue(String::class.java) ?: "USD"
            Result.success(currency)
        } catch (e: Exception) {
            Log.e("DatabaseManager", "Get currency error: ${e.message}")
            Result.failure(e)
        }
    }
}