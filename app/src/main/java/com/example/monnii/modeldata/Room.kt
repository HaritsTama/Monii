package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rooms")
data class Room(
    @PrimaryKey
    val id: String = "",
    val code: String = "", // 6 digit random code
    val name: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "code" to code,
        "name" to name,
        "creatorId" to creatorId,
        "creatorName" to creatorName,
        "createdAt" to createdAt
    )
    
    companion object {
        fun fromMap(map: Map<String, Any>): Room {
            return Room(
                id = map["id"] as? String ?: "",
                code = map["code"] as? String ?: "",
                name = map["name"] as? String ?: "",
                creatorId = map["creatorId"] as? String ?: "",
                creatorName = map["creatorName"] as? String ?: "",
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }
}
