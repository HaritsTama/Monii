package com.example.monnii.repository.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.monnii.modeldata.ExpenseCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseCategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: ExpenseCategory)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<ExpenseCategory>)

    @Update
    suspend fun update(category: ExpenseCategory)

    @Query("SELECT * FROM expense_category WHERE userId = :userId ORDER BY name ASC")
    fun getAllByUserId(userId: String): Flow<List<ExpenseCategory>>

    @Query("DELETE FROM expense_category WHERE userId = :userId")
    suspend fun deleteAllByUserId(userId: String)
}
