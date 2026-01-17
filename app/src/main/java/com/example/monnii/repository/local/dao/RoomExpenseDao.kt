package com.example.monnii.repository.local.dao

import androidx.room.*
import com.example.monnii.modeldata.RoomExpense
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomExpenseDao {
    @Query("SELECT * FROM room_expenses WHERE roomId = :roomId ORDER BY createdAt DESC")
    fun getExpensesByRoom(roomId: String): Flow<List<RoomExpense>>
    
    @Query("SELECT * FROM room_expenses WHERE roomId = :roomId AND userId = :userId")
    fun getExpensesByRoomAndUser(roomId: String, userId: String): Flow<List<RoomExpense>>
    
    @Query("SELECT SUM(amount) FROM room_expenses WHERE roomId = :roomId AND userId = :userId")
    suspend fun getTotalExpenseByUser(roomId: String, userId: String): Long?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: RoomExpense)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<RoomExpense>)
    
    @Delete
    suspend fun deleteExpense(expense: RoomExpense)
    
    @Query("DELETE FROM room_expenses WHERE roomId = :roomId")
    suspend fun deleteExpensesByRoom(roomId: String)
    
    @Query("DELETE FROM room_expenses WHERE userId = :userId")
    suspend fun deleteExpensesByUser(userId: String)
}
