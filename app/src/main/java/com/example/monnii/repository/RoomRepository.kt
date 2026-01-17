package com.example.monnii.repository

import android.graphics.Color
import com.example.monnii.modeldata.Room
import com.example.monnii.modeldata.RoomExpense
import com.example.monnii.modeldata.RoomMember
import com.example.monnii.repository.local.dao.RoomDao
import com.example.monnii.repository.local.dao.RoomExpenseDao
import com.example.monnii.repository.local.dao.RoomMemberDao
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.random.Random

class RoomRepository(
    private val roomDao: RoomDao,
    private val roomMemberDao: RoomMemberDao,
    private val roomExpenseDao: RoomExpenseDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val roomsCollection = firestore.collection("rooms")
    private val membersCollection = firestore.collection("room_members")
    private val expensesCollection = firestore.collection("room_expenses")
    
    private val memberColors = listOf(
        Color.parseColor("#F44336"), Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"),
        Color.parseColor("#673AB7"), Color.parseColor("#3F51B5"), Color.parseColor("#2196F3"),
        Color.parseColor("#03A9F4"), Color.parseColor("#00BCD4"), Color.parseColor("#009688"),
        Color.parseColor("#4CAF50"), Color.parseColor("#8BC34A"), Color.parseColor("#FF9800"),
        Color.parseColor("#FF5722"), Color.parseColor("#795548")
    )
    
    // Generate random 6 digit code
    private fun generateRoomCode(): String {
        return (100000..999999).random().toString()
    }
    
    // === ROOM OPERATIONS ===
    suspend fun createRoom(name: String, userId: String, userName: String): Result<Room> {
        return try {
            var code = generateRoomCode()
            // Make sure code is unique
            while (getRoomByCode(code) != null) {
                code = generateRoomCode()
            }
            
            val room = Room(
                id = UUID.randomUUID().toString(),
                code = code,
                name = name,
                creatorId = userId,
                creatorName = userName,
                createdAt = System.currentTimeMillis()
            )
            
            // Save to Firestore
            roomsCollection.document(room.id).set(room.toMap()).await()
            
            // Save to local
            roomDao.insertRoom(room.copy(isSynced = true))
            
            // Add creator as first member
            addMemberToRoom(room.id, userId, userName)
            
            Result.success(room)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getRoomByCode(code: String): Room? {
        // First check Firestore
        return try {
            val snapshot = roomsCollection.whereEqualTo("code", code).get().await()
            if (snapshot.documents.isNotEmpty()) {
                val data = snapshot.documents[0].data
                data?.let { Room.fromMap(it) }
            } else {
                null
            }
        } catch (e: Exception) {
            // Fallback to local
            roomDao.getRoomByCode(code)
        }
    }
    
    suspend fun joinRoom(code: String, userId: String, userName: String): Result<Room> {
        return try {
            val room = getRoomByCode(code) ?: return Result.failure(Exception("Ruangan tidak ditemukan"))
            
            // Check if already a member
            val existingMember = roomMemberDao.getMemberByRoomAndUser(room.id, userId)
            if (existingMember != null) {
                return Result.failure(Exception("Anda sudah bergabung di ruangan ini"))
            }
            
            // Save room locally
            roomDao.insertRoom(room.copy(isSynced = true))
            
            // Add as member
            addMemberToRoom(room.id, userId, userName)
            
            Result.success(room)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun addMemberToRoom(roomId: String, userId: String, userName: String) {
        val members = getMembersSnapshot(roomId)
        val colorIndex = members.size % memberColors.size
        
        val member = RoomMember(
            id = UUID.randomUUID().toString(),
            roomId = roomId,
            userId = userId,
            userName = userName,
            color = memberColors[colorIndex],
            joinedAt = System.currentTimeMillis()
        )
        
        // Save to Firestore
        membersCollection.document(member.id).set(member.toMap()).await()
        
        // Save to local
        roomMemberDao.insertMember(member.copy(isSynced = true))
    }
    
    private suspend fun getMembersSnapshot(roomId: String): List<RoomMember> {
        return try {
            val snapshot = membersCollection.whereEqualTo("roomId", roomId).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.data?.let { RoomMember.fromMap(it) }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    // === OBSERVE ROOMS FOR USER ===
    fun observeUserRooms(userId: String): Flow<List<Room>> = callbackFlow {
        val listeners = mutableListOf<ListenerRegistration>()
        
        // Listen to rooms where user is a member
        val memberListener = membersCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { memberSnapshot, error ->
                if (error != null || memberSnapshot == null) {
                    return@addSnapshotListener
                }
                
                val roomIds = memberSnapshot.documents.mapNotNull { doc ->
                    doc.data?.get("roomId") as? String
                }
                
                if (roomIds.isEmpty()) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                // Fetch rooms
                roomsCollection
                    .whereIn("id", roomIds.take(10)) // Firestore limit
                    .get()
                    .addOnSuccessListener { roomSnapshot ->
                        val rooms = roomSnapshot.documents.mapNotNull { doc ->
                            doc.data?.let { Room.fromMap(it) }
                        }
                        trySend(rooms)
                    }
            }
        
        listeners.add(memberListener)
        
        awaitClose {
            listeners.forEach { it.remove() }
        }
    }
    
    fun getLocalUserRooms(userId: String): Flow<List<RoomMember>> {
        return roomMemberDao.getRoomsByUser(userId)
    }
    
    fun getLocalRoom(roomId: String): Flow<Room?> {
        return roomDao.getRoomById(roomId)
    }
    
    // === ROOM MEMBERS ===
    fun observeRoomMembers(roomId: String): Flow<List<RoomMember>> = callbackFlow {
        val listener = membersCollection
            .whereEqualTo("roomId", roomId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    return@addSnapshotListener
                }
                
                val members = snapshot.documents.mapNotNull { doc ->
                    doc.data?.let { RoomMember.fromMap(it) }
                }
                trySend(members)
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getLocalRoomMembers(roomId: String): Flow<List<RoomMember>> {
        return roomMemberDao.getMembersByRoom(roomId)
    }
    
    suspend fun syncMembersToLocal(members: List<RoomMember>) {
        roomMemberDao.insertMembers(members.map { it.copy(isSynced = true) })
    }
    
    // === ROOM EXPENSES ===
    suspend fun addRoomExpense(roomId: String, userId: String, userName: String, name: String, amount: Long): Result<RoomExpense> {
        return try {
            val expense = RoomExpense(
                id = UUID.randomUUID().toString(),
                roomId = roomId,
                userId = userId,
                userName = userName,
                name = name,
                amount = amount,
                createdAt = System.currentTimeMillis()
            )
            
            // Save to Firestore
            expensesCollection.document(expense.id).set(expense.toMap()).await()
            
            // Save to local
            roomExpenseDao.insertExpense(expense.copy(isSynced = true))
            
            Result.success(expense)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun observeRoomExpenses(roomId: String): Flow<List<RoomExpense>> = callbackFlow {
        val listener = expensesCollection
            .whereEqualTo("roomId", roomId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    return@addSnapshotListener
                }
                
                val expenses = snapshot.documents.mapNotNull { doc ->
                    doc.data?.let { RoomExpense.fromMap(it) }
                }
                trySend(expenses)
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getLocalRoomExpenses(roomId: String): Flow<List<RoomExpense>> {
        return roomExpenseDao.getExpensesByRoom(roomId)
    }
    
    suspend fun syncExpensesToLocal(expenses: List<RoomExpense>) {
        roomExpenseDao.insertExpenses(expenses.map { it.copy(isSynced = true) })
    }
    
    suspend fun syncRoomsToLocal(rooms: List<Room>) {
        roomDao.insertRooms(rooms.map { it.copy(isSynced = true) })
    }
    
    // === DELETE ===
    suspend fun deleteRoomExpense(expense: RoomExpense): Result<Unit> {
        return try {
            expensesCollection.document(expense.id).delete().await()
            roomExpenseDao.deleteExpense(expense)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun leaveRoom(roomId: String, userId: String): Result<Unit> {
        return try {
            val member = roomMemberDao.getMemberByRoomAndUser(roomId, userId)
            if (member != null) {
                membersCollection.document(member.id).delete().await()
                roomMemberDao.deleteMember(member)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun clearLocalData(userId: String) {
        roomMemberDao.deleteMembersByUser(userId)
    }
}
