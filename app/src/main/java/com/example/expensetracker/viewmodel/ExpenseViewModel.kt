package com.example.expensetracker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.DateHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _expenses = MutableStateFlow<List<ExpenseModel>>(emptyList())
    val expenses: StateFlow<List<ExpenseModel>> = _expenses

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _currentMonthTotal = MutableLiveData(0.0)
    val currentMonthTotal: LiveData<Double> = _currentMonthTotal

    private val _categoryTotals = MutableLiveData<Map<String, Double>>(emptyMap())
    val categoryTotals: LiveData<Map<String, Double>> = _categoryTotals

    init {
        loadExpenses()
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                expenseRepository.getAllExpenses().collect { expenseList ->
                    _expenses.value = expenseList
                    calculateCurrentMonthTotal(expenseList)
                    calculateCategoryTotals(expenseList)
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Failed to load expenses: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun addExpense(expense: ExpenseModel) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = expenseRepository.addExpense(expense)
            result.onSuccess {
                _error.value = null
            }.onFailure {
                _error.value = "Failed to add expense: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun updateExpense(expense: ExpenseModel) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = expenseRepository.updateExpense(expense)
            result.onSuccess {
                _error.value = null
            }.onFailure {
                _error.value = "Failed to update expense: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = expenseRepository.deleteExpense(expenseId)
            result.onSuccess {
                _error.value = null
            }.onFailure {
                _error.value = "Failed to delete expense: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun getExpenseById(expenseId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = expenseRepository.getExpenseById(expenseId)
            result.onSuccess { expense ->
                // Handle single expense (for editing)
                _error.value = null
            }.onFailure {
                _error.value = "Failed to load expense: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    private suspend fun calculateCurrentMonthTotal(expenseList: List<ExpenseModel>) {
        val total = expenseRepository.getTotalForCurrentMonth(expenseList)
        _currentMonthTotal.postValue(total)
    }

    private suspend fun calculateCategoryTotals(expenseList: List<ExpenseModel>) {
        val currentMonth = DateHelper.getCurrentMonth()
        val totals = expenseRepository.getCategoryTotals(expenseList, currentMonth)
        _categoryTotals.postValue(totals)
    }

    fun getExpensesByCategory(category: String): List<ExpenseModel> {
        return _expenses.value.filter { it.category == category }
    }

    fun getCurrentMonthExpenses(): List<ExpenseModel> {
        val currentMonth = DateHelper.getCurrentMonth()
        return _expenses.value.filter { it.isCurrentMonth(currentMonth) }
    }

    fun clearError() {
        _error.value = null
    }
}