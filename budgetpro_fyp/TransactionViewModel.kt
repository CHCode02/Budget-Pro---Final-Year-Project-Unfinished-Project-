package com.example.budgetpro_fyp

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    val transactionsData: LiveData<List<Transaction>> = repository.transactionsData

    fun addTransaction(
        temp_date: String,
        temp_typeOfTran: String,
        temp_category: String,
        temp_amount: Double?,
        temp_method: String,
        temp_description: String
    ) {
        if (temp_amount == null || temp_amount <= 0) return

        viewModelScope.launch {
            val newTransaction = Transaction(
                tranId = repository.generateId(),
                date = temp_date,
                typeOfTran = temp_typeOfTran,
                categoryId = temp_category,
                amount = temp_amount,
                method = temp_method,
                description = temp_description
            )

            repository.addTransaction(newTransaction)
        }
    }

    fun updateTransaction(updated: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(updated)
        }
    }

    fun deleteTransaction(tranId: String) {
        viewModelScope.launch {
            repository.deleteTransaction(tranId)
        }
    }
}
