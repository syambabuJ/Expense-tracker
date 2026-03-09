package com.example.expensetracker.utils

import java.text.NumberFormat
import java.util.*

object CurrencyConverter {

    private val currencySymbols = mapOf(
        "USD" to "$",
        "EUR" to "€",
        "GBP" to "£",
        "JPY" to "¥",
        "INR" to "₹",
        "CAD" to "C$",
        "AUD" to "A$",
        "CNY" to "¥"
    )

    fun convert(
        amount: Double,
        fromCurrency: String,
        toCurrency: String,
        rates: Map<String, Double>
    ): Double {
        if (fromCurrency == toCurrency) return amount

        val fromRate = rates[fromCurrency] ?: 1.0
        val toRate = rates[toCurrency] ?: 1.0

        // Convert to USD first (base currency)
        val amountInUSD = amount / fromRate
        return amountInUSD * toRate
    }

    fun formatAmount(amount: Double, currencyCode: String): String {
        val locale = when (currencyCode) {
            "USD" -> Locale.US
            "EUR" -> Locale.GERMANY
            "GBP" -> Locale.UK
            "JPY" -> Locale.JAPAN
            "INR" -> Locale("en", "IN")
            else -> Locale.US
        }

        val format = NumberFormat.getCurrencyInstance(locale)
        return format.format(amount)
    }

    fun getCurrencySymbol(currencyCode: String): String {
        return currencySymbols[currencyCode] ?: "$"
    }

    fun getAvailableCurrencies(): List<String> {
        return currencySymbols.keys.toList()
    }
}