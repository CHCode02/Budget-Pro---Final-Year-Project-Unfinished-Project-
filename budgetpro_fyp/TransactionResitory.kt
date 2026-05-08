package com.example.budgetpro_fyp

class TransactionRepository(
    private val transactionDao: TransactionDao
) {
    val transactionsData = transactionDao.getAllTransactions()

    suspend fun addTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(tranId: String) {
        transactionDao.deleteTransaction(tranId)
    }

    suspend fun generateId(): String {
        val count = transactionDao.getTransactionCount() + 1
        return "TRAN" + String.format("%03d", count)
    }
}
