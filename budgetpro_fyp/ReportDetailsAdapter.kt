package com.example.budgetpro_fyp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReportDetailsAdapter(
    private var transactions: List<Transaction>
) : RecyclerView.Adapter<ReportDetailsAdapter.ReportViewHolder>() {

    class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvReportDate: TextView = itemView.findViewById(R.id.tvReportDate)
        val tvReportDescription: TextView = itemView.findViewById(R.id.tvReportDescription)
        val tvReportMethod: TextView = itemView.findViewById(R.id.tvReportMethod)
        val tvReportAmount: TextView = itemView.findViewById(R.id.tvReportAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report_detail_row, parent, false)

        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.tvReportDate.text = transaction.date
        holder.tvReportDescription.text = transaction.description
        holder.tvReportMethod.text = transaction.method

        val prefix = if (transaction.typeOfTran == "Income") "+" else "-"
        val amount = transaction.amount ?: 0.0
        holder.tvReportAmount.text = "$prefix%.2f".format(amount)
    }

    override fun getItemCount(): Int = transactions.size

    fun updateData(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}
