package com.example.budgetpro_fyp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase



@Database(
    entities = [
        Reminder::class,
        Category::class,
        Transaction::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BudgetProDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun reminderDao(): ReminderDao


    companion object {
        @Volatile
        private var INSTANCE: BudgetProDatabase? = null

        fun getDatabase(context: Context): BudgetProDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BudgetProDatabase::class.java,
                    "budget_pro_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }

}
