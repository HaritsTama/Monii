package com.example.monnii.modeldata

import android.graphics.Color

data class CategoryBudget(
    val category: String = "",
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val remaining: Long = 0L,
    val percentage: Float = 0f,
    val categoryColor: Int = Color.parseColor("#F44336"), // Warna dari ExpenseCategory
    val budgetLimit: Long = 0L, // Batas anggaran kategori
    val exceededAmount: Long = 0L // Jumlah yang melebihi batas anggaran
)
