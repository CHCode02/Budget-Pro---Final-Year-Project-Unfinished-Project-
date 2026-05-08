package com.example.budgetpro_fyp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HomeTransactionAdapter(
    private var transactions: List<Transaction>
) : RecyclerView.Adapter<HomeTransactionAdapter.HomeTransactionViewHolder>() {

    class HomeTransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHomeTranDate: TextView = itemView.findViewById(R.id.tvHomeTranDate)
        val tvHomeTranDescription: TextView = itemView.findViewById(R.id.tvHomeTranDescription)
        val tvHomeTranPayment: TextView = itemView.findViewById(R.id.tvHomeTranPayment)
        val tvHomeTranAmount: TextView = itemView.findViewById(R.id.tvHomeTranAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeTransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_transaction_row, parent, false)

        return HomeTransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomeTransactionViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.tvHomeTranDate.text = transaction.date
        holder.tvHomeTranDescription.text = transaction.description
        holder.tvHomeTranPayment.text = transaction.method

        val prefix = if (transaction.typeOfTran == "Income") "+" else "-"
        val amount = transaction.amount ?: 0.0
        holder.tvHomeTranAmount.text = "$prefix%.2f".format(amount)
    }

    override fun getItemCount(): Int = transactions.size

    fun updateData(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}
