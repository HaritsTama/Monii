package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentId

@Entity(tableName = "expense_category")
data class ExpenseCategory(
    @PrimaryKey
    @DocumentId
    val id: String = "",
    val name: String = "",
    val color: Int = 0,
    val budgetLimit: Long = 0L,
    val userId: String = ""
)
