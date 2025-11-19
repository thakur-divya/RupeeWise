package com.example.rupeewise

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ExpenseStorage {
    private const val PREFS_NAME = "expenses_prefs"
    private const val KEY_EXPENSES = "expense_list"

    fun saveExpense(context: Context, expense: Expense) {
        val expenses = getExpenses(context).toMutableList()
        expenses.add(expense)
        val json = Gson().toJson(expenses)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EXPENSES, json)
            .apply()
    }

    fun getExpenses(context: Context): List<Expense> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_EXPENSES, null) ?: return emptyList()
        val type = object : TypeToken<List<Expense>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun clearExpenses(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_EXPENSES)
            .apply()
    }

    // ✅ Fixed: use same prefs name
    fun clearAll(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
