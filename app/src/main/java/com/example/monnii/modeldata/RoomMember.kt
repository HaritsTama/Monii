package com.example.monnii.modeldata

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_members")
data class RoomMember(
    @PrimaryKey
    val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val userName: String = "",
    val color: Int = 0, // Color for pie chart
    val joinedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "roomId" to roomId,
        "userId" to userId,
        "userName" to userName,
        "color" to color,
        "joinedAt" to joinedAt
    )
    
    companion object {
        fun fromMap(map: Map<String, Any>): RoomMember {
            return RoomMember(
                id = map["id"] as? String ?: "",
                roomId = map["roomId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                userName = map["userName"] as? String ?: "",
                color = (map["color"] as? Number)?.toInt() ?: 0,
                joinedAt = (map["joinedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }
}
