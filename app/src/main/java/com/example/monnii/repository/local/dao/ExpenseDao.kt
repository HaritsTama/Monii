package com.example.monnii.repository.local.dao

import androidx.room.*
import com.example.monnii.modeldata.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<Expense>)
    
    @Update
    suspend fun update(expense: Expense)
    
    @Delete
    suspend fun delete(expense: Expense)
    
    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllByUserId(userId: String): Flow<List<Expense>>
    
    @Query("SELECT * FROM expenses WHERE isSynced = 0")
    suspend fun getUnsyncedExpenses(): List<Expense>
    
    @Query("UPDATE expenses SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("DELETE FROM expenses WHERE userId = :userId")
    suspend fun deleteAllByUserId(userId: String)
}
