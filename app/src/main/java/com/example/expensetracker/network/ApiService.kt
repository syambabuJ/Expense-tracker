package com.example.expensetracker.network

import android.util.Log
import com.example.expensetracker.models.AIResponse
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ApiService {

    private val currencyApi = RetrofitClient.currencyApi
    private val geminiApi = RetrofitClient.geminiApi

    suspend fun getExchangeRates(baseCurrency: String = "USD"): Result<Map<String, Double>> {
        return try {
            val response = currencyApi.getLatestRates(baseCurrency)
            Result.success(response.rates)
        } catch (e: Exception) {
            Log.e("ApiService", "Currency API error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getFinancialAdvice(expenses: List<ExpenseModel>, month: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                // Create prompt for Gemini
                val prompt = buildPrompt(expenses, month)

                val request = GeminiRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(
                                Part(text = prompt)
                            )
                        )
                    )
                )

                val response = geminiApi.generateContent(apiKey = Constants.GEMINI_API_KEY, request = request)

                val advice = response.candidates.firstOrNull()
                    ?.content?.parts?.firstOrNull()
                    ?.text ?: "No advice available"

                Result.success(advice)
            } catch (e: Exception) {
                Log.e("ApiService", "Gemini API error: ${e.message}")
                // Fallback to default advice
                Result.success(getDefaultAdvice(expenses))
            }
        }
    }

    private fun buildPrompt(expenses: List<ExpenseModel>, month: String): String {
        val categoryTotals = expenses
            .filter { it.isCurrentMonth(month) }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { e -> e.amount } }

        val total = categoryTotals.values.sum()

        val prompt = """
            You are a financial advisor. Analyze this spending data and give 3 short, actionable tips:
            
            Monthly Total: $${String.format("%.2f", total)}
            
            Spending by Category:
            ${categoryTotals.map { "${it.key}: $${String.format("%.2f", it.value)}" }.joinToString("\n")}
            
            Provide response in this format:
            1. [Short tip with specific amount]
            2. [Short tip with specific amount]
            3. [Short tip with specific amount]
            
            Keep each tip under 100 characters. Be encouraging and practical.
        """.trimIndent()

        return prompt
    }

    private fun getDefaultAdvice(expenses: List<ExpenseModel>): String {
        // Fallback advice when API fails
        val foodTotal = expenses.filter { it.category == "Food" }.sumOf { it.amount }
        val shoppingTotal = expenses.filter { it.category == "Shopping" }.sumOf { it.amount }

        return if (foodTotal > 300) {
            "Your food spending is high. Try meal prepping to save money!"
        } else if (shoppingTotal > 200) {
            "Consider the 30-day rule for non-essential purchases."
        } else {
            "Great job tracking expenses! Small savings add up to big results."
        }
    }
}