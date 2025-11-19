package com.example.rupeewise

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object IncomeStorage {
    private const val PREFS_NAME = "income_prefs"
    private const val KEY_INCOMES = "income_list"

    fun saveIncome(context: Context, income: Income) {
        val incomes = getIncomes(context).toMutableList()
        incomes.add(income)
        val json = Gson().toJson(incomes)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_INCOMES, json)
            .apply()
    }

    fun getIncomes(context: Context): List<Income> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_INCOMES, null) ?: return emptyList()
        val type = object : TypeToken<List<Income>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun clearIncomes(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_INCOMES)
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
