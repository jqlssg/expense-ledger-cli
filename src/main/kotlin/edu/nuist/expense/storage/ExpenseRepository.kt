package edu.nuist.expense.storage

import edu.nuist.expense.domain.Expense

interface ExpenseRepository {
    fun all(): List<Expense>
    fun add(expense: Expense)
    fun delete(id: String): Boolean
}

class LedgerStorageException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
