package com.example.monnii.repository

import com.example.monnii.modeldata.ActivityTrack
import com.example.monnii.repository.local.dao.ActivityTrackDao
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * ActivityTrackRepository - Mengelola log aktivitas user
 * 
 * Data disimpan di:
 * - Room (lokal) untuk akses offline
 * - Firebase Firestore untuk sinkronisasi lintas device
 * 
 * Ini adalah data ringan yang hanya menyimpan log aktivitas,
 * bukan data keuangan lengkap.
 */
class ActivityTrackRepository(
    private val activityTrackDao: ActivityTrackDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    
    companion object {
        private const val USERS_COLLECTION = "users"
        private const val ACTIVITIES_COLLECTION = "activities"
    }
    
    // --- GET LOCAL DATA ---
    fun getLocalActivities(userId: String): Flow<List<ActivityTrack>> = 
        activityTrackDao.getAllByUserId(userId)
    
    // --- OBSERVE REMOTE DATA ---
    fun observeRemoteActivities(userId: String): Flow<List<ActivityTrack>> = callbackFlow {
        val listener = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(ACTIVITIES_COLLECTION)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(100) // Limit to last 100 activities to save quota
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { ActivityTrack.fromMap(it) }
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }
    
    // --- ADD ACTIVITY ---
    suspend fun addActivity(activity: ActivityTrack): Result<Unit> {
        val newActivity = activity.copy(
            id = if (activity.id.isEmpty()) UUID.randomUUID().toString() else activity.id
        )
        
        // Save to local first
        activityTrackDao.insert(newActivity)
        
        // Sync to Firebase
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(newActivity.userId)
                .collection(ACTIVITIES_COLLECTION)
                .document(newActivity.id)
                .set(newActivity.toMap())
                .await()
            
            // Mark as synced
            activityTrackDao.markAsSynced(newActivity.id)
            Result.success(Unit)
        } catch (e: Exception) {
            // Still success for local, will retry sync later
            Result.failure(e)
        }
    }
    
    // --- LOG HELPER METHODS ---
    suspend fun logIncomeAdded(userId: String, name: String, amount: Long) {
        val activity = ActivityTrack(
            userId = userId,
            type = ActivityTrack.TYPE_INCOME_ADDED,
            description = "Menambahkan pemasukan: $name",
            amount = amount
        )
        addActivity(activity)
    }
    
    suspend fun logIncomeDeleted(userId: String, name: String, amount: Long) {
        val activity = ActivityTrack(
            userId = userId,
            type = ActivityTrack.TYPE_INCOME_DELETED,
            description = "Menghapus pemasukan: $name",
            amount = amount
        )
        addActivity(activity)
    }
    
    suspend fun logExpenseAdded(userId: String, name: String, amount: Long, category: String) {
        val activity = ActivityTrack(
            userId = userId,
            type = ActivityTrack.TYPE_EXPENSE_ADDED,
            description = "Menambahkan pengeluaran: $name ($category)",
            amount = amount
        )
        addActivity(activity)
    }
    
    suspend fun logExpenseDeleted(userId: String, name: String, amount: Long, category: String) {
        val activity = ActivityTrack(
            userId = userId,
            type = ActivityTrack.TYPE_EXPENSE_DELETED,
            description = "Menghapus pengeluaran: $name ($category)",
            amount = amount
        )
        addActivity(activity)
    }
    
    // --- SYNC UNSYNCED DATA ---
    suspend fun syncUnsyncedActivities() {
        val unsynced = activityTrackDao.getUnsyncedActivities()
        unsynced.forEach { activity ->
            try {
                firestore.collection(USERS_COLLECTION)
                    .document(activity.userId)
                    .collection(ACTIVITIES_COLLECTION)
                    .document(activity.id)
                    .set(activity.toMap())
                    .await()
                activityTrackDao.markAsSynced(activity.id)
            } catch (e: Exception) {
                // Skip failed, will retry later
            }
        }
    }
    
    // --- SYNC TO LOCAL ---
    suspend fun syncActivitiesToLocal(activities: List<ActivityTrack>) {
        activities.forEach { activity ->
            activityTrackDao.insert(activity.copy(isSynced = true))
        }
    }
}
