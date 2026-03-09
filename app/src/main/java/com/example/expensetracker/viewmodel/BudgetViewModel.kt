package com.example.expensetracker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.BudgetModel
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.repository.BudgetRepository
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.BudgetCalculator
import com.example.expensetracker.utils.DateHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _budgets = MutableStateFlow<List<BudgetModel>>(emptyList())
    val budgets: StateFlow<List<BudgetModel>> = _budgets

    private val _budgetProgress = MutableStateFlow<List<BudgetProgress>>(emptyList())
    val budgetProgress: StateFlow<List<BudgetProgress>> = _budgetProgress

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _totalBudget = MutableLiveData(0.0)
    val totalBudget: LiveData<Double> = _totalBudget

    private val _totalSpent = MutableLiveData(0.0)
    val totalSpent: LiveData<Double> = _totalSpent

    private val _alerts = MutableLiveData<List<BudgetProgress>>(emptyList())
    val alerts: LiveData<List<BudgetProgress>> = _alerts

    init {
        loadBudgets()
    }

    fun loadBudgets() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                budgetRepository.getAllBudgets().collect { budgetList ->
                    _budgets.value = budgetList
                    calculateBudgetSummary()
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Failed to load budgets: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun addBudget(budget: BudgetModel) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = budgetRepository.addBudget(budget)
            result.onSuccess {
                _error.value = null
            }.onFailure {
                _error.value = "Failed to add budget: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun updateBudget(budget: BudgetModel) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = budgetRepository.updateBudget(budget)
            result.onSuccess {
                _error.value = null
            }.onFailure {
                _error.value = "Failed to update budget: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun deleteBudget(budgetId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = budgetRepository.deleteBudget(budgetId)
            result.onSuccess {
                _error.value = null
            }.onFailure {
                _error.value = "Failed to delete budget: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun calculateBudgetProgress(expenses: List<ExpenseModel>) {
        viewModelScope.launch {
            val currentMonth = DateHelper.getCurrentMonth()
            val currentMonthBudgets = _budgets.value.filter { it.month == currentMonth }

            if (currentMonthBudgets.isNotEmpty()) {
                val progress = budgetRepository.calculateBudgetProgress(
                    currentMonthBudgets,
                    expenses,
                    currentMonth
                )
                _budgetProgress.value = progress

                _totalSpent.value = expenses
                    .filter { it.isCurrentMonth(currentMonth) }
                    .sumOf { it.amount }

                _totalBudget.value = currentMonthBudgets.sumOf { it.monthlyLimit }

                // Check for alerts
                val alerts = progress.filter { it.isNearLimit || it.isOverBudget }
                _alerts.value = alerts
            }
        }
    }

    private suspend fun calculateBudgetSummary() {
        val currentMonth = DateHelper.getCurrentMonth()
        val currentMonthBudgets = _budgets.value.filter { it.month == currentMonth }

        _totalBudget.value = currentMonthBudgets.sumOf { it.monthlyLimit }

        // Load expenses and calculate progress
        expenseRepository.getAllExpenses().collect { expenses ->
            calculateBudgetProgress(expenses)
        }
    }

    fun getBudgetForCategory(category: String): BudgetModel? {
        val currentMonth = DateHelper.getCurrentMonth()
        return _budgets.value.find { it.category == category && it.month == currentMonth }
    }

    fun clearError() {
        _error.value = null
    }
}