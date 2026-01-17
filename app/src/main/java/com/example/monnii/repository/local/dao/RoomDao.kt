package com.example.monnii.repository.local.dao

import androidx.room.*
import com.example.monnii.modeldata.Room
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {
    @Query("SELECT * FROM rooms WHERE id = :roomId")
    fun getRoomById(roomId: String): Flow<Room?>
    
    @Query("SELECT * FROM rooms WHERE code = :code LIMIT 1")
    suspend fun getRoomByCode(code: String): Room?
    
    @Query("SELECT * FROM rooms WHERE creatorId = :userId")
    fun getRoomsByCreator(userId: String): Flow<List<Room>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: Room)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRooms(rooms: List<Room>)
    
    @Delete
    suspend fun deleteRoom(room: Room)
    
    @Query("DELETE FROM rooms WHERE creatorId = :userId")
    suspend fun deleteRoomsByCreator(userId: String)
}
