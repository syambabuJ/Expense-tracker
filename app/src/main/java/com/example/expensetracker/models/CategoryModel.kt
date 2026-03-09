package com.example.expensetracker.models

data class CategoryModel(
    val name: String,
    val color: Int,
    val icon: Int,
    val totalSpent: Double = 0.0,
    val budget: Double? = null
)