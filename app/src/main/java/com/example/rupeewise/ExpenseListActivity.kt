package com.example.rupeewise

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ExpenseListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_expense_list)

        val recyclerView = findViewById<RecyclerView>(R.id.expenseRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)


        val expenseList = listOf(
            Expense("Movie", 100.0, "Entertainment", "10/7/2025"),
            Expense("Bus", 40.0, "Travel", "9/7/2025"),
            Expense("Lunch", 150.0, "Food", "8/7/2025"),
            Expense("Shoes", 1200.0, "Shopping", "6/7/2025")
        )

        // Connect adapter to RecyclerView
        val adapter = ExpenseAdapter(expenseList)
        recyclerView.adapter = adapter
    }
}
