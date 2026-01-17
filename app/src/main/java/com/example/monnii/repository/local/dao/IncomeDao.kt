package com.example.monnii.repository.local.dao

import androidx.room.*
import com.example.monnii.modeldata.Income
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(income: Income)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(incomes: List<Income>)
    
    @Update
    suspend fun update(income: Income)
    
    @Delete
    suspend fun delete(income: Income)
    
    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("SELECT * FROM incomes WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllByUserId(userId: String): Flow<List<Income>>
    
    @Query("SELECT * FROM incomes WHERE isSynced = 0")
    suspend fun getUnsyncedIncomes(): List<Income>
    
    @Query("UPDATE incomes SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
    
    @Query("DELETE FROM incomes WHERE userId = :userId")
    suspend fun deleteAllByUserId(userId: String)
}
