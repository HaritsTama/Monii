package com.example.monnii.repository.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.monnii.modeldata.ExpenseLabel
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseLabelDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(label: ExpenseLabel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(labels: List<ExpenseLabel>)

    @Query("SELECT * FROM expense_label WHERE userId = :userId")
    fun getAllByUserId(userId: String): Flow<List<ExpenseLabel>>

    @Query("DELETE FROM expense_label WHERE userId = :userId")
    suspend fun deleteAllByUserId(userId: String)
}
