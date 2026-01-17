package com.example.monnii.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.monnii.modeldata.CategoryBudget
import com.example.monnii.modeldata.Expense
import com.example.monnii.modeldata.ExpenseCategory
import com.example.monnii.modeldata.ExpenseLabel
import com.example.monnii.modeldata.Frequency
import com.example.monnii.modeldata.Income
import com.example.monnii.repository.ActivityTrackRepository
import com.example.monnii.repository.BudgetRepository
import com.example.monnii.repository.local.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class BudgetUiState(
    val incomes: List<Income> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val expenseCategories: List<ExpenseCategory> = emptyList(),
    val expenseLabels: List<ExpenseLabel> = emptyList(),
    val categoryBudgets: List<CategoryBudget> = emptyList(), 
    val totalMonthlyIncome: Long = 0,
    val totalExpenses: Long = 0,
    val remainingBudget: Long = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * BudgetViewModel - Mengelola data keuangan user
 * 
 * Data Income, Expense, ExpenseCategory, ExpenseLabel disimpan HANYA di Room (lokal).
 * Firebase digunakan HANYA untuk Activity Tracking (log aktivitas).
 */
class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val repository = BudgetRepository(
        incomeDao = database.incomeDao(),
        expenseDao = database.expenseDao(),
        expenseCategoryDao = database.expenseCategoryDao(),
        expenseLabelDao = database.expenseLabelDao()
    )
    
    // Activity Tracking Repository - untuk log aktivitas ke Firebase
    private val activityRepository = ActivityTrackRepository(
        activityTrackDao = database.activityTrackDao()
    )
    
    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()
    
    private var currentUserId: String? = null
    
    fun setUserId(userId: String) {
        if (currentUserId == userId) return
        currentUserId = userId
        observeData(userId)
    }
    
    private fun observeData(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // --- OBSERVE LOCAL DATA ONLY (No Firebase sync for budget data) --- 
            combine(
                repository.getLocalIncomes(userId),
                repository.getLocalExpenses(userId),
                repository.getLocalExpenseCategories(userId),
                repository.getLocalExpenseLabels(userId)
            ) { incomes, expenses, categories, labels ->
                calculateUiState(incomes, expenses, categories, labels)
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    private fun calculateUiState(incomes: List<Income>, expenses: List<Expense>, categories: List<ExpenseCategory>, labels: List<ExpenseLabel>): BudgetUiState {
        val totalMonthlyIncome = incomes.sumOf { it.getMonthlyAmount() }
        val totalExpenses = expenses.sumOf { it.amount }
        val remainingBudget = totalMonthlyIncome - totalExpenses

        val combinedBudgets = mutableListOf<CategoryBudget>()
        val expensesByCategory = expenses.groupBy { it.category }

        // Group expenses by category with color from ExpenseCategory
        expensesByCategory.forEach { (categoryName, expenseList) ->
            val categoryExpense = expenseList.sumOf { it.amount }
            val percentage = if (totalMonthlyIncome > 0) (categoryExpense.toFloat() / totalMonthlyIncome.toFloat()) * 100f else 0f
            
            // Find the matching ExpenseCategory to get color and budget limit
            val expenseCategory = categories.find { it.name == categoryName }
            val categoryColor = expenseCategory?.color ?: android.graphics.Color.parseColor("#F44336")
            val budgetLimit = expenseCategory?.budgetLimit ?: 0L
            
            // Calculate exceeded amount
            val exceededAmount = if (budgetLimit > 0 && categoryExpense > budgetLimit) {
                categoryExpense - budgetLimit
            } else {
                0L
            }
            
            combinedBudgets.add(CategoryBudget(
                category = categoryName, 
                totalExpense = categoryExpense, 
                percentage = percentage,
                categoryColor = categoryColor,
                budgetLimit = budgetLimit,
                exceededAmount = exceededAmount
            ))
        }

        // Add remaining budget if any
        if (remainingBudget > 0) {
            val percentage = if (totalMonthlyIncome > 0) (remainingBudget.toFloat() / totalMonthlyIncome.toFloat()) * 100f else 0f
            combinedBudgets.add(CategoryBudget(
                category = "Sisa Budget", 
                remaining = remainingBudget, 
                percentage = percentage,
                categoryColor = android.graphics.Color.parseColor("#4CAF50") // Hijau untuk sisa budget
            ))
        }

        return BudgetUiState(
            incomes = incomes,
            expenses = expenses,
            expenseCategories = categories,
            expenseLabels = labels,
            categoryBudgets = combinedBudgets,
            totalMonthlyIncome = totalMonthlyIncome,
            totalExpenses = totalExpenses,
            remainingBudget = remainingBudget,
            isLoading = false
        )
    }
    
    // --- INCOME (Local Room Only + Activity Log to Firebase) --- 
    fun addIncome(name: String, amount: Long, frequency: Frequency, customDays: Int = 0) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                val income = Income(userId = userId, name = name, amount = amount, frequency = frequency.name, customDays = customDays)
                repository.addIncome(income)
                // Log activity to Firebase
                activityRepository.logIncomeAdded(userId, name, amount)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun deleteIncome(income: Income) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                repository.deleteIncome(income)
                // Log activity to Firebase
                activityRepository.logIncomeDeleted(userId, income.name, income.amount)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    // --- EXPENSE (Local Room Only + Activity Log to Firebase) --- 
    fun addExpense(name: String, amount: Long, category: String) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                val expense = Expense(userId = userId, name = name, amount = amount, category = category)
                repository.addExpense(expense)
                // Log activity to Firebase
                activityRepository.logExpenseAdded(userId, name, amount, category)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    fun deleteExpense(expense: Expense) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                repository.deleteExpense(expense)
                // Log activity to Firebase
                activityRepository.logExpenseDeleted(userId, expense.name, expense.amount, expense.category)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    // --- EXPENSE CATEGORY & LABEL (Local Room Only) --- 
    fun addExpenseCategory(name: String, color: Int, budgetLimit: Long) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                val category = ExpenseCategory(userId = userId, name = name, color = color, budgetLimit = budgetLimit)
                repository.addExpenseCategory(category)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun updateExpenseCategory(category: ExpenseCategory) {
        viewModelScope.launch {
            try {
                repository.updateExpenseCategory(category)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun addExpenseLabel(categoryId: String, name: String, amount: Long) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                val label = ExpenseLabel(userId = userId, categoryId = categoryId, name = name, presetAmount = amount)
                repository.addExpenseLabel(label)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun getLabelsForCategory(categoryId: String): List<ExpenseLabel> {
        return _uiState.value.expenseLabels.filter { it.categoryId == categoryId }
    }

    fun addExpenseWithCategory(name: String, amount: Long, categoryId: String, categoryName: String, labelId: String?) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                val expense = Expense(userId = userId, name = name, amount = amount, category = categoryName)
                repository.addExpense(expense)
                // Log activity to Firebase
                activityRepository.logExpenseAdded(userId, name, amount, categoryName)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    // --- GENERAL --- 
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearData() {
        currentUserId?.let { userId ->
            viewModelScope.launch { repository.clearLocalData(userId) }
        }
        currentUserId = null
    }
}
