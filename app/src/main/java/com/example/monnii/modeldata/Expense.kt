package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val amount: Long = 0,
    val category: String = "",
    val month: Int = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH), // 0-11
    val year: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "name" to name,
        "amount" to amount,
        "category" to category,
        "month" to month,
        "year" to year,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )
    
    companion object {
        fun fromMap(map: Map<String, Any>): Expense {
            val calendar = java.util.Calendar.getInstance()
            return Expense(
                id = map["id"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                name = map["name"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toLong() ?: 0,
                category = map["category"] as? String ?: "",
                month = (map["month"] as? Number)?.toInt() ?: calendar.get(java.util.Calendar.MONTH),
                year = (map["year"] as? Number)?.toInt() ?: calendar.get(java.util.Calendar.YEAR),
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                updatedAt = (map["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }
}
