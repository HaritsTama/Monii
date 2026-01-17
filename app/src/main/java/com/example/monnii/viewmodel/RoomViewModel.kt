package com.example.monnii.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.monnii.modeldata.Room
import com.example.monnii.modeldata.RoomExpense
import com.example.monnii.modeldata.RoomMember
import com.example.monnii.repository.RoomRepository
import com.example.monnii.repository.local.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class RoomUiState(
    val userRooms: List<Room> = emptyList(),
    val currentRoom: Room? = null,
    val members: List<RoomMember> = emptyList(),
    val expenses: List<RoomExpense> = emptyList(),
    val memberExpenseTotals: Map<String, Long> = emptyMap(), // userId -> total
    val totalExpenses: Long = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class RoomViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val repository = RoomRepository(
        roomDao = database.roomDao(),
        roomMemberDao = database.roomMemberDao(),
        roomExpenseDao = database.roomExpenseDao()
    )
    
    private val _uiState = MutableStateFlow(RoomUiState())
    val uiState: StateFlow<RoomUiState> = _uiState.asStateFlow()
    
    private var currentUserId: String? = null
    private var currentUserName: String? = null
    private var currentRoomId: String? = null
    
    fun setUser(userId: String, userName: String) {
        if (currentUserId == userId) return
        currentUserId = userId
        currentUserName = userName
        observeUserRooms(userId)
    }
    
    private fun observeUserRooms(userId: String) {
        viewModelScope.launch {
            repository.observeUserRooms(userId).collect { rooms ->
                _uiState.value = _uiState.value.copy(userRooms = rooms)
                // Sync to local
                repository.syncRoomsToLocal(rooms)
            }
        }
    }
    
    fun createRoom(name: String) {
        val userId = currentUserId ?: return
        val userName = currentUserName ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            repository.createRoom(name, userId, userName)
                .onSuccess { room ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Ruangan berhasil dibuat! Kode: ${room.code}"
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal membuat ruangan"
                    )
                }
        }
    }
    
    fun joinRoom(code: String) {
        val userId = currentUserId ?: return
        val userName = currentUserName ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            repository.joinRoom(code, userId, userName)
                .onSuccess { room ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Berhasil bergabung ke ruangan: ${room.name}"
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal bergabung ke ruangan"
                    )
                }
        }
    }
    
    fun enterRoom(room: Room) {
        currentRoomId = room.id
        _uiState.value = _uiState.value.copy(currentRoom = room)
        observeRoomData(room.id)
    }
    
    private fun observeRoomData(roomId: String) {
        viewModelScope.launch {
            // Observe members
            launch {
                repository.observeRoomMembers(roomId).collect { members ->
                    _uiState.value = _uiState.value.copy(members = members)
                    repository.syncMembersToLocal(members)
                    updateMemberTotals()
                }
            }
            
            // Observe expenses
            launch {
                repository.observeRoomExpenses(roomId).collect { expenses ->
                    _uiState.value = _uiState.value.copy(
                        expenses = expenses,
                        totalExpenses = expenses.sumOf { it.amount }
                    )
                    repository.syncExpensesToLocal(expenses)
                    updateMemberTotals()
                }
            }
        }
    }
    
    private fun updateMemberTotals() {
        val expenses = _uiState.value.expenses
        val totals = expenses.groupBy { it.userId }
            .mapValues { (_, expenseList) -> expenseList.sumOf { it.amount } }
        _uiState.value = _uiState.value.copy(memberExpenseTotals = totals)
    }
    
    fun addExpense(name: String, amount: Long) {
        val userId = currentUserId ?: return
        val userName = currentUserName ?: return
        val roomId = currentRoomId ?: return
        
        viewModelScope.launch {
            repository.addRoomExpense(roomId, userId, userName, name, amount)
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
        }
    }
    
    fun deleteExpense(expense: RoomExpense) {
        viewModelScope.launch {
            repository.deleteRoomExpense(expense)
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
        }
    }
    
    fun leaveRoom() {
        val userId = currentUserId ?: return
        val roomId = currentRoomId ?: return
        
        viewModelScope.launch {
            repository.leaveRoom(roomId, userId)
                .onSuccess {
                    exitRoom()
                    _uiState.value = _uiState.value.copy(successMessage = "Berhasil keluar dari ruangan")
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
        }
    }
    
    fun exitRoom() {
        currentRoomId = null
        _uiState.value = _uiState.value.copy(
            currentRoom = null,
            members = emptyList(),
            expenses = emptyList(),
            memberExpenseTotals = emptyMap(),
            totalExpenses = 0
        )
    }
    
    fun getRoomCode(): String? {
        return _uiState.value.currentRoom?.code
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    fun clearData() {
        currentUserId?.let { userId ->
            viewModelScope.launch {
                repository.clearLocalData(userId)
            }
        }
        currentUserId = null
        currentUserName = null
        currentRoomId = null
        _uiState.value = RoomUiState()
    }
}
