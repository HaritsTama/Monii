package com.example.monnii.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {
    
    companion object {
        private const val PREFS_NAME = "monnii_session"
        private const val KEY_LAST_ACTIVITY_TIME = "last_activity_time"
        private const val KEY_SESSION_ACTIVE = "session_active"
        private const val SESSION_TIMEOUT_MILLIS = 15 * 60 * 1000L // 15 minutes
        
        @Volatile
        private var INSTANCE: SessionManager? = null
        
        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    /**
     * Call this when user performs any activity
     */
    fun updateLastActivityTime() {
        prefs.edit {
            putLong(KEY_LAST_ACTIVITY_TIME, System.currentTimeMillis())
            putBoolean(KEY_SESSION_ACTIVE, true)
        }
    }
    
    /**
     * Call this when user logs in
     */
    fun startSession() {
        prefs.edit {
            putLong(KEY_LAST_ACTIVITY_TIME, System.currentTimeMillis())
            putBoolean(KEY_SESSION_ACTIVE, true)
        }
    }
    
    /**
     * Call this when user logs out
     */
    fun endSession() {
        prefs.edit {
            putBoolean(KEY_SESSION_ACTIVE, false)
            remove(KEY_LAST_ACTIVITY_TIME)
        }
    }
    
    /**
     * Check if session is still valid (not expired and was active)
     */
    fun isSessionValid(): Boolean {
        val isActive = prefs.getBoolean(KEY_SESSION_ACTIVE, false)
        if (!isActive) return false
        
        val lastActivityTime = prefs.getLong(KEY_LAST_ACTIVITY_TIME, 0L)
        if (lastActivityTime == 0L) return false
        
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActivityTime
        
        return elapsed < SESSION_TIMEOUT_MILLIS
    }
    
    /**
     * Check if session has expired
     */
    fun isSessionExpired(): Boolean {
        val isActive = prefs.getBoolean(KEY_SESSION_ACTIVE, false)
        if (!isActive) return false // Session was never started or already ended
        
        val lastActivityTime = prefs.getLong(KEY_LAST_ACTIVITY_TIME, 0L)
        if (lastActivityTime == 0L) return true
        
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - lastActivityTime
        
        return elapsed >= SESSION_TIMEOUT_MILLIS
    }
    
    /**
     * Get remaining session time in milliseconds
     */
    fun getRemainingSessionTime(): Long {
        val lastActivityTime = prefs.getLong(KEY_LAST_ACTIVITY_TIME, 0L)
        if (lastActivityTime == 0L) return 0L
        
        val elapsed = System.currentTimeMillis() - lastActivityTime
        val remaining = SESSION_TIMEOUT_MILLIS - elapsed
        return if (remaining > 0) remaining else 0L
    }
}
