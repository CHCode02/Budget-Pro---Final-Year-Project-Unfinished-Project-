package com.example.budgetpro_fyp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey
    val tranId: String,
    val date: String,
    val typeOfTran: String,
    val categoryId: String,
    val amount: Double?,
    val method: String,
    val description: String
)