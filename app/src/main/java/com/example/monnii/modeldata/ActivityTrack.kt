package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ActivityTrack - Menyimpan log aktivitas user (tambah/hapus income/expense)
 * 
 * Data ini disinkronkan ke Firebase untuk tracking aktivitas lintas device.
 */
@Entity(tableName = "activity_tracks")
data class ActivityTrack(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val type: String = "", // "income_added", "expense_added", "income_deleted", "expense_deleted"
    val description: String = "",
    val amount: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "userId" to userId,
        "type" to type,
        "description" to description,
        "amount" to amount,
        "createdAt" to createdAt
    )
    
    companion object {
        // Activity Types
        const val TYPE_INCOME_ADDED = "income_added"
        const val TYPE_INCOME_DELETED = "income_deleted"
        const val TYPE_EXPENSE_ADDED = "expense_added"
        const val TYPE_EXPENSE_DELETED = "expense_deleted"
        const val TYPE_CATEGORY_ADDED = "category_added"
        const val TYPE_LABEL_ADDED = "label_added"
        
        fun fromMap(map: Map<String, Any>): ActivityTrack {
            return ActivityTrack(
                id = map["id"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                type = map["type"] as? String ?: "",
                description = map["description"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toLong() ?: 0,
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }
}
