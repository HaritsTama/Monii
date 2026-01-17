package com.example.monnii.repository.local.dao

import androidx.room.*
import com.example.monnii.modeldata.RoomMember
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomMemberDao {
    @Query("SELECT * FROM room_members WHERE roomId = :roomId")
    fun getMembersByRoom(roomId: String): Flow<List<RoomMember>>
    
    @Query("SELECT * FROM room_members WHERE userId = :userId")
    fun getRoomsByUser(userId: String): Flow<List<RoomMember>>
    
    @Query("SELECT * FROM room_members WHERE roomId = :roomId AND userId = :userId LIMIT 1")
    suspend fun getMemberByRoomAndUser(roomId: String, userId: String): RoomMember?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: RoomMember)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<RoomMember>)
    
    @Delete
    suspend fun deleteMember(member: RoomMember)
    
    @Query("DELETE FROM room_members WHERE roomId = :roomId")
    suspend fun deleteMembersByRoom(roomId: String)
    
    @Query("DELETE FROM room_members WHERE userId = :userId")
    suspend fun deleteMembersByUser(userId: String)
}
