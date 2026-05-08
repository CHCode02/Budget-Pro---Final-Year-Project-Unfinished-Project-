package com.example.budgetpro_fyp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey
    val reminderId: String,
    val date: String,
    val name: String,
    val categoryId: String
)
