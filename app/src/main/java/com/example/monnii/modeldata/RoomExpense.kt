package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_expenses")
data class RoomExpense(
    @PrimaryKey
    val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val userName: String = "",
    val name: String = "",
    val amount: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "roomId" to roomId,
        "userId" to userId,
        "userName" to userName,
        "name" to name,
        "amount" to amount,
        "createdAt" to createdAt
    )
    
    companion object {
        fun fromMap(map: Map<String, Any>): RoomExpense {
            return RoomExpense(
                id = map["id"] as? String ?: "",
                roomId = map["roomId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                userName = map["userName"] as? String ?: "",
                name = map["name"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toLong() ?: 0,
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }
}
