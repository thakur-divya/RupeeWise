package com.example.rupeewise

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CombinedAdapter(private val items: List<CombinedTransaction>) :
    RecyclerView.Adapter<CombinedAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.itemTitle)
        val amount: TextView = itemView.findViewById(R.id.itemAmount)
        val category: TextView = itemView.findViewById(R.id.itemCategory)
        val date: TextView = itemView.findViewById(R.id.itemDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.category.text = item.category
        holder.date.text = item.date

        if (item.type == "income") {
            holder.amount.text = "+ ₹${item.amount}"
            holder.amount.setTextColor(holder.itemView.context.getColor(R.color.green))
        } else {
            holder.amount.text = "- ₹${item.amount}"
            holder.amount.setTextColor(holder.itemView.context.getColor(R.color.red))
        }
    }

    override fun getItemCount(): Int = items.size
}
