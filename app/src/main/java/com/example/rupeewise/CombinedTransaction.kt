package com.example.rupeewise

data class CombinedTransaction(
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val type: String // "income" or "expense"
)
