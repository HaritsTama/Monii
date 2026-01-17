package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val id: String = "",
    val name: String = "",
    val type: String = "", // "income" or "expense"
    val userId: String = "",
    val isDefault: Boolean = false
) {
    companion object {
        val defaultIncomeCategories = listOf(
            "Gaji", "Freelance", "Investasi", "Bonus", "Hadiah", "Lainnya"
        )
        
        val defaultExpenseCategories = listOf(
            "Makanan", "Transportasi", "Belanja", "Tagihan", 
            "Hiburan", "Kesehatan", "Pendidikan", "Lainnya"
        )
    }
}
