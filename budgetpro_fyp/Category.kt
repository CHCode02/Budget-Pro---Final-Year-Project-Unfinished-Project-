package com.example.budgetpro_fyp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val categoryId: String,
    val name: String,
    val type: String,
    val description: String,
    val hasTrans: Boolean
)