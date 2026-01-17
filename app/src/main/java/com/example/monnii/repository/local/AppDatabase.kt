package com.example.monnii.repository.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.monnii.modeldata.ActivityTrack
import com.example.monnii.modeldata.Category
import com.example.monnii.modeldata.Expense
import com.example.monnii.modeldata.ExpenseCategory
import com.example.monnii.modeldata.ExpenseLabel
import com.example.monnii.modeldata.Income
import com.example.monnii.modeldata.RoomExpense
import com.example.monnii.modeldata.RoomMember
import com.example.monnii.repository.local.dao.ActivityTrackDao
import com.example.monnii.repository.local.dao.CategoryDao
import com.example.monnii.repository.local.dao.ExpenseCategoryDao
import com.example.monnii.repository.local.dao.ExpenseDao
import com.example.monnii.repository.local.dao.ExpenseLabelDao
import com.example.monnii.repository.local.dao.IncomeDao
import com.example.monnii.repository.local.dao.RoomDao
import com.example.monnii.repository.local.dao.RoomExpenseDao
import com.example.monnii.repository.local.dao.RoomMemberDao
import com.example.monnii.modeldata.Room as RoomEntity

@Database(
    entities = [
        Income::class, 
        Expense::class, 
        Category::class, 
        ActivityTrack::class, 
        ExpenseCategory::class, 
        ExpenseLabel::class,
        RoomEntity::class,
        RoomMember::class,
        RoomExpense::class
    ],
    version = 4, // Versi dinaikkan untuk Room entities
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
    abstract fun activityTrackDao(): ActivityTrackDao
    abstract fun expenseCategoryDao(): ExpenseCategoryDao
    abstract fun expenseLabelDao(): ExpenseLabelDao
    abstract fun roomDao(): RoomDao
    abstract fun roomMemberDao(): RoomMemberDao
    abstract fun roomExpenseDao(): RoomExpenseDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "monnii_database"
                )
                .fallbackToDestructiveMigration() // Memastikan database lama dihapus
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
