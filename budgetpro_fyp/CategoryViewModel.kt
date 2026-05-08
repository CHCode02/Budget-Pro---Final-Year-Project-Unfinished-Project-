package com.example.budgetpro_fyp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val repository: CategoryRepository
) : ViewModel() {

    val categories: StateFlow<List<Category>> =
        repository.categories.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList<Category>()
        )

    fun addCategory(
        temp_name: String,
        temp_type: String,
        temp_description: String
    ) {
        val newCategory = Category(
            categoryId = generateId(),
            name = temp_name,
            type = temp_type,
            description = temp_description,
            hasTrans = false,
        )

        viewModelScope.launch {
            repository.insertCategory(newCategory)
        }
    }

    fun updateCategory(updated: Category) {
        viewModelScope.launch {
            repository.updateCategory(updated)
        }
    }

    fun deleteCategory(category: Category) {
        if (category.hasTrans) return

        viewModelScope.launch {
            repository.deleteCategory(category.categoryId)
        }
    }


    private fun generateId(): String {
        return "CAT" + System.currentTimeMillis().toString()
    }
}
