package com.example.monnii.repository

import com.example.monnii.modeldata.Expense
import com.example.monnii.modeldata.ExpenseCategory
import com.example.monnii.modeldata.ExpenseLabel
import com.example.monnii.modeldata.Income
import com.example.monnii.repository.local.dao.ExpenseCategoryDao
import com.example.monnii.repository.local.dao.ExpenseDao
import com.example.monnii.repository.local.dao.ExpenseLabelDao
import com.example.monnii.repository.local.dao.IncomeDao
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * BudgetRepository - Mengelola data Income, Expense, ExpenseCategory, ExpenseLabel
 * 
 * Data disimpan HANYA di Room (lokal) untuk menghemat quota Firebase.
 * Firebase digunakan hanya untuk Auth dan Track Activity (di repository lain).
 */
class BudgetRepository(
    private val incomeDao: IncomeDao,
    private val expenseDao: ExpenseDao,
    private val expenseCategoryDao: ExpenseCategoryDao,
    private val expenseLabelDao: ExpenseLabelDao
) {
    // --- GET LOCAL DATA ---
    fun getLocalIncomes(userId: String): Flow<List<Income>> = incomeDao.getAllByUserId(userId)
    fun getLocalExpenses(userId: String): Flow<List<Expense>> = expenseDao.getAllByUserId(userId)
    fun getLocalExpenseCategories(userId: String): Flow<List<ExpenseCategory>> = expenseCategoryDao.getAllByUserId(userId)
    fun getLocalExpenseLabels(userId: String): Flow<List<ExpenseLabel>> = expenseLabelDao.getAllByUserId(userId)

    // --- INCOME OPERATIONS (Local Only) ---
    suspend fun addIncome(income: Income): Income {
        val newIncome = income.copy(
            id = if (income.id.isEmpty()) UUID.randomUUID().toString() else income.id,
            isSynced = true // Always synced since we don't use Firebase for this
        )
        incomeDao.insert(newIncome)
        return newIncome
    }

    suspend fun deleteIncome(income: Income) {
        incomeDao.delete(income)
    }

    // --- EXPENSE OPERATIONS (Local Only) ---
    suspend fun addExpense(expense: Expense): Expense {
        val newExpense = expense.copy(
            id = if (expense.id.isEmpty()) UUID.randomUUID().toString() else expense.id,
            isSynced = true // Always synced since we don't use Firebase for this
        )
        expenseDao.insert(newExpense)
        return newExpense
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.delete(expense)
    }

    // --- EXPENSE CATEGORY OPERATIONS (Local Only) ---
    suspend fun addExpenseCategory(category: ExpenseCategory): ExpenseCategory {
        val newCategory = category.copy(
            id = if (category.id.isEmpty()) UUID.randomUUID().toString() else category.id
        )
        expenseCategoryDao.insert(newCategory)
        return newCategory
    }

    suspend fun updateExpenseCategory(category: ExpenseCategory) {
        expenseCategoryDao.update(category)
    }

    // --- EXPENSE LABEL OPERATIONS (Local Only) ---
    suspend fun addExpenseLabel(label: ExpenseLabel): ExpenseLabel {
        val newLabel = label.copy(
            id = if (label.id.isEmpty()) UUID.randomUUID().toString() else label.id
        )
        expenseLabelDao.insert(newLabel)
        return newLabel
    }

    // --- CLEAR LOCAL DATA ---
    suspend fun clearLocalData(userId: String) {
        incomeDao.deleteAllByUserId(userId)
        expenseDao.deleteAllByUserId(userId)
        expenseCategoryDao.deleteAllByUserId(userId)
        expenseLabelDao.deleteAllByUserId(userId)
    }
}
