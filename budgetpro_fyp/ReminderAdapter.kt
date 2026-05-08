package com.example.budgetpro_fyp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReminderAdapter(
    private var reminders: List<ReminderWithCategory>,
    private val onReminderClick: (ReminderWithCategory) -> Unit,
    private val onReminderLongClick: (ReminderWithCategory) -> Unit
) : RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

    class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvReminderDate: TextView = itemView.findViewById(R.id.tvReminderDate)
        val tvReminderName: TextView = itemView.findViewById(R.id.tvReminderName)
        val tvReminderCategory: TextView = itemView.findViewById(R.id.tvReminderCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reminder_row, parent, false)

        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]

        holder.tvReminderDate.text = reminder.date
        holder.tvReminderName.text = reminder.name
        holder.tvReminderCategory.text = reminder.categoryName

        holder.itemView.setOnClickListener {
            onReminderClick(reminder)
        }

        holder.itemView.setOnLongClickListener {
            onReminderLongClick(reminder)
            true
        }
    }

    override fun getItemCount(): Int {
        return reminders.size
    }

    fun updateData(newReminders: List<ReminderWithCategory>) {
        reminders = newReminders
        notifyDataSetChanged()
    }
}
