package com.example.budgetpro_fyp

import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val categoryDao: CategoryDao
) {
    val reminders: Flow<List<ReminderWithCategory>> =
        reminderDao.getAllReminders()

    val categories: Flow<List<Category>> =
        categoryDao.getAllCategories()

    suspend fun addReminder(reminder: Reminder) {
        reminderDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: Reminder) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminderById(reminderId: String) {
        reminderDao.deleteReminderById(reminderId)
    }
}
