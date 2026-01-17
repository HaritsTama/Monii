package com.example.monnii.repository.local.dao

import androidx.room.*
import com.example.monnii.modeldata.ActivityTrack
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityTrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activityTrack: ActivityTrack)
    
    @Query("SELECT * FROM activity_tracks WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllByUserId(userId: String): Flow<List<ActivityTrack>>
    
    @Query("SELECT * FROM activity_tracks WHERE isSynced = 0")
    suspend fun getUnsyncedActivities(): List<ActivityTrack>
    
    @Query("UPDATE activity_tracks SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
