package com.example.monnii.repository

import com.example.monnii.modeldata.User
import com.example.monnii.repository.remote.FirebaseAuthService
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val authService: FirebaseAuthService = FirebaseAuthService()
) {
    val currentUser: FirebaseUser?
        get() = authService.currentUser
    
    val currentUserId: String?
        get() = authService.currentUserId
    
    val isLoggedIn: Boolean
        get() = authService.isLoggedIn
    
    fun observeAuthState(): Flow<FirebaseUser?> = authService.observeAuthState()
    
    suspend fun signIn(email: String, password: String): Result<User> {
        return authService.signIn(email, password)
    }
    
    suspend fun signUp(email: String, password: String, displayName: String): Result<User> {
        return authService.signUp(email, password, displayName)
    }
    
    fun signOut() {
        authService.signOut()
    }
    
    suspend fun resetPassword(email: String): Result<Unit> {
        return authService.resetPassword(email)
    }
}
