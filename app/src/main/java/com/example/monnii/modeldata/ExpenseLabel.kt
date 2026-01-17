package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentId

@Entity(tableName = "expense_label")
data class ExpenseLabel(
    @PrimaryKey
    @DocumentId
    val id: String = "",
    val name: String = "",
    val presetAmount: Long = 0L,
    val categoryId: String = "",
    val userId: String = ""
)
