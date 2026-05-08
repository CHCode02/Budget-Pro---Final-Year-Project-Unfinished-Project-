package com.example.budgetpro_fyp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(
    private val repository: ReminderRepository
) : ViewModel() {

    val reminders: StateFlow<List<ReminderWithCategory>> =
        repository.reminders.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList<ReminderWithCategory>()
        )

    val categories: StateFlow<List<Category>> =
        repository.categories
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList<Category>()
            )

    fun addReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.addReminder(reminder)
        }
    }

    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }

    fun deleteReminderById(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminderById(reminderId)
        }
    }

}
