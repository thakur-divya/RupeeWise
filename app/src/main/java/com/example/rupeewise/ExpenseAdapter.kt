package com.example.rupeewise

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExpenseAdapter(private val expenseList: List<Expense>) :
    RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.expenseTitle)
        val amountText: TextView = itemView.findViewById(R.id.expenseAmount)
        val categoryText: TextView = itemView.findViewById(R.id.expenseCategory)
        val dateText: TextView = itemView.findViewById(R.id.expenseDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenseList[position]
        holder.titleText.text = expense.title
        holder.amountText.text = "₹%.2f".format(expense.amount)
        holder.categoryText.text = expense.category
        holder.dateText.text = expense.date
    }

    override fun getItemCount(): Int = expenseList.size
}
