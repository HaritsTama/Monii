package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incomes")
data class Income(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val amount: Long = 0,
    val category: String = "",
    val frequency: String = Frequency.MONTHLY.name,
    val customDays: Int = 0, // For custom frequency: number of days
    val isAutoRecurring: Boolean = false, // Auto add income based on frequency
    val lastRecurringDate: Long = 0, // Last date when auto-recurring was applied
    val nextRecurringDate: Long = 0, // Next date when income should be added
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun getMonthlyAmount(): Long {
        return when (Frequency.valueOf(frequency)) {
            Frequency.DAILY -> amount * 30
            Frequency.WEEKLY -> amount * 4
            Frequency.BIWEEKLY -> amount * 2
            Frequency.MONTHLY -> amount
            Frequency.YEARLY -> amount / 12
            Frequency.CUSTOM -> {
                if (customDays > 0) {
                    // Calculate how many times this frequency occurs in a month (30 days)
                    (amount * 30) / customDays
                } else {
                    amount
                }
            }
        }
    }
    
    fun getFrequencyDisplayText(): String {
        return when (Frequency.valueOf(frequency)) {
            Frequency.CUSTOM -> "Setiap $customDays hari"
            else -> Frequency.valueOf(frequency).displayName
        }
    }
    
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "name" to name,
        "amount" to amount,
        "category" to category,
        "frequency" to frequency,
        "customDays" to customDays,
        "isAutoRecurring" to isAutoRecurring,
        "lastRecurringDate" to lastRecurringDate,
        "nextRecurringDate" to nextRecurringDate,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )
    
    companion object {
        fun fromMap(map: Map<String, Any>): Income {
            return Income(
                id = map["id"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                name = map["name"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toLong() ?: 0,
                category = map["category"] as? String ?: "",
                frequency = map["frequency"] as? String ?: Frequency.MONTHLY.name,
                customDays = (map["customDays"] as? Number)?.toInt() ?: 0,
                isAutoRecurring = map["isAutoRecurring"] as? Boolean ?: false,
                lastRecurringDate = (map["lastRecurringDate"] as? Number)?.toLong() ?: 0,
                nextRecurringDate = (map["nextRecurringDate"] as? Number)?.toLong() ?: 0,
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                updatedAt = (map["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }
}
