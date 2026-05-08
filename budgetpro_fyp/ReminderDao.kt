package com.example.budgetpro_fyp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("""
        SELECT 
            reminders.reminderId AS reminderId,
            reminders.date AS date,
            reminders.name AS name,
            reminders.categoryId AS categoryId,
            categories.name AS categoryName,
            categories.type AS categoryType
        FROM reminders
        INNER JOIN categories
            ON reminders.categoryId = categories.categoryId
        ORDER BY reminders.date ASC
    """)
    fun getAllReminders(): Flow<List<ReminderWithCategory>>

    @Query("""
        SELECT 
            reminders.reminderId AS reminderId,
            reminders.date AS date,
            reminders.name AS name,
            reminders.categoryId AS categoryId,
            categories.name AS categoryName,
            categories.type AS categoryType
        FROM reminders
        INNER JOIN categories
            ON reminders.categoryId = categories.categoryId
        WHERE reminders.date = :selectedDate
        ORDER BY reminders.date ASC
    """)
    fun getRemindersByDate(selectedDate: String): Flow<List<ReminderWithCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder)

    @Update
    suspend fun updateReminder(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE reminderId = :reminderId")
    suspend fun deleteReminderById(reminderId: String)

    @Delete
    suspend fun deleteReminder(reminder: Reminder)
}
