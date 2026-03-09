package com.example.expensetracker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.repository.BudgetRepository
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.DateHelper
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _recentExpenses = MutableLiveData<List<ExpenseModel>>(emptyList())
    val recentExpenses: LiveData<List<ExpenseModel>> = _recentExpenses

    private val _totalSpent = MutableLiveData(0.0)
    val totalSpent: LiveData<Double> = _totalSpent

    private val _totalBudget = MutableLiveData(0.0)
    val totalBudget: LiveData<Double> = _totalBudget

    private val _budgetProgress = MutableLiveData<List<BudgetProgress>>(emptyList())
    val budgetProgress: LiveData<List<BudgetProgress>> = _budgetProgress

    private val _categoryTotals = MutableLiveData<Map<String, Double>>(emptyMap())
    val categoryTotals: LiveData<Map<String, Double>> = _categoryTotals

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _greeting = MutableLiveData("")
    val greeting: LiveData<String> = _greeting

    init {
        setGreeting()
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                // Load expenses
                expenseRepository.getAllExpenses().collect { expenses ->
                    val currentMonth = DateHelper.getCurrentMonth()
                    val currentMonthExpenses = expenses.filter { it.isCurrentMonth(currentMonth) }

                    // Calculate totals
                    _totalSpent.value = currentMonthExpenses.sumOf { it.amount }

                    // Get recent expenses (last 5)
                    _recentExpenses.value = expenses
                        .sortedByDescending { it.date }
                        .take(5)

                    // Calculate category totals
                    val categoryTotals = currentMonthExpenses
                        .groupBy { it.category }
                        .mapValues { it.value.sumOf { e -> e.amount } }
                    _categoryTotals.value = categoryTotals

                    // Load budgets and calculate progress
                    budgetRepository.getAllBudgets().collect { budgets ->
                        val currentMonthBudgets = budgets.filter { it.month == currentMonth }
                        _totalBudget.value = currentMonthBudgets.sumOf { it.monthlyLimit }

                        val progress = budgetRepository.calculateBudgetProgress(
                            currentMonthBudgets,
                            expenses,
                            currentMonth
                        )
                        _budgetProgress.value = progress

                        _isLoading.value = false
                    }
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    private fun setGreeting() {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        _greeting.value = when (hour) {
            in 0..11 -> "Good Morning"
            in 12..15 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    fun getBudgetStatus(): String {
        val total = _totalBudget.value ?: 0.0
        val spent = _totalSpent.value ?: 0.0

        return if (total > 0) {
            val percentage = (spent / total * 100).toInt()
            when {
                percentage >= 100 -> "Over Budget"
                percentage >= 80 -> "Near Limit"
                else -> "On Track"
            }
        } else {
            "No Budget Set"
        }
    }

    fun getRemainingBudget(): Double {
        return (_totalBudget.value ?: 0.0) - (_totalSpent.value ?: 0.0)
    }

    fun refreshData() {
        loadDashboardData()
    }
}