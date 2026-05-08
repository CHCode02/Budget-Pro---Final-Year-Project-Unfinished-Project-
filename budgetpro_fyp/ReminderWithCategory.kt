package com.example.budgetpro_fyp

data class ReminderWithCategory(
    val reminderId: String,
    val date: String,
    val name: String,
    val categoryId: String,
    val categoryName: String,
    val categoryType: String
)
