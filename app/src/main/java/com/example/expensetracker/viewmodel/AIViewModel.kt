package com.example.expensetracker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.network.ApiService
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.DateHelper
import kotlinx.coroutines.launch

class AIViewModel(
    private val expenseRepository: ExpenseRepository,
    private val apiService: ApiService
) : ViewModel() {

    private val _advice = MutableLiveData<String>("")
    val advice: LiveData<String> = _advice

    private val _tips = MutableLiveData<List<String>>(emptyList())
    val tips: LiveData<List<String>> = _tips

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _potentialSavings = MutableLiveData(0.0)
    val potentialSavings: LiveData<Double> = _potentialSavings

    fun analyzeSpending() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                expenseRepository.getAllExpenses().collect { expenses ->
                    val currentMonth = DateHelper.getCurrentMonth()
                    val result = apiService.getFinancialAdvice(expenses, currentMonth)

                    result.onSuccess { adviceText ->
                        _advice.value = adviceText
                        parseAdvice(adviceText)
                        calculatePotentialSavings(expenses)
                    }.onFailure {
                        _error.value = "Failed to get AI advice: ${it.message}"
                        provideDefaultAdvice(expenses)
                    }

                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    private fun parseAdvice(advice: String) {
        // Simple parsing - split by numbers
        val lines = advice.split("\n").filter { it.isNotBlank() }
        _tips.value = lines.take(3)
    }

    private fun provideDefaultAdvice(expenses: List<ExpenseModel>) {
        val foodTotal = expenses.filter { it.category == "Food" }.sumOf { it.amount }
        val shoppingTotal = expenses.filter { it.category == "Shopping" }.sumOf { it.amount }

        val defaultTips = mutableListOf<String>()

        if (foodTotal > 300) {
            defaultTips.add("Your food spending is high. Try meal prepping to save money!")
            _potentialSavings.value = foodTotal * 0.2
        }

        if (shoppingTotal > 200) {
            defaultTips.add("Consider the 30-day rule for non-essential purchases.")
            _potentialSavings.value = (_potentialSavings.value ?: 0.0) + (shoppingTotal * 0.15)
        }

        if (defaultTips.isEmpty()) {
            defaultTips.add("Great job tracking expenses! Small savings add up to big results.")
            defaultTips.add("Try setting a daily spending goal to stay on track.")
            defaultTips.add("Review your subscriptions - you might find unused ones!")
        }

        _advice.value = defaultTips.joinToString("\n")
        _tips.value = defaultTips
    }

    private fun calculatePotentialSavings(expenses: List<ExpenseModel>) {
        // Simple calculation based on common expense patterns
        val currentMonth = DateHelper.getCurrentMonth()
        val monthlyExpenses = expenses.filter { it.isCurrentMonth(currentMonth) }

        val coffeeExpenses = monthlyExpenses
            .filter { it.category == "Food" && it.note.contains("coffee", ignoreCase = true) }
            .sumOf { it.amount }

        val diningOut = monthlyExpenses
            .filter { it.category == "Food" && it.note.contains("restaurant", ignoreCase = true) }
            .sumOf { it.amount }

        val potentialSavings = (coffeeExpenses * 0.5) + (diningOut * 0.3)
        _potentialSavings.value = potentialSavings
    }

    fun getCategorySpecificAdvice(category: String, amount: Double): String {
        return when (category) {
            "Food" -> "Try cooking at home 3 more times this week to save money."
            "Shopping" -> "Wait 24 hours before buying non-essential items."
            "Transport" -> "Consider carpooling or public transport to save."
            "Bills" -> "Check for better rates on utilities and subscriptions."
            "Entertainment" -> "Look for free events in your area."
            else -> "Set a monthly limit for $category to control spending."
        }
    }

    fun clearError() {
        _error.value = null
    }
}