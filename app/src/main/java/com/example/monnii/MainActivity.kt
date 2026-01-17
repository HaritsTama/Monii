package com.example.monnii

import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.monnii.R
import com.example.monnii.databinding.ActivityMainBinding
import com.example.monnii.util.SessionManager
import com.example.monnii.view.controlNavigation.NavigationController
import com.example.monnii.view.route.Screen
import com.example.monnii.viewmodel.AuthState
import com.example.monnii.viewmodel.AuthViewModel
import com.example.monnii.viewmodel.BudgetViewModel
import com.example.monnii.viewmodel.RoomViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navigationController: NavigationController
    private lateinit var sessionManager: SessionManager
    
    private val authViewModel: AuthViewModel by viewModels()
    private val budgetViewModel: BudgetViewModel by viewModels()
    private val roomViewModel: RoomViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager.getInstance(this)
        
        navigationController = NavigationController(
            supportFragmentManager,
            R.id.fragmentContainer
        )
        
        setupBottomNavigation()
        observeAuthState()
    }
    
    override fun onResume() {
        super.onResume()
        // Check session when app resumes (after phone off or coming back to app)
        checkSessionTimeout()
    }
    
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        // Update activity time on any user interaction
        if (authViewModel.isLoggedIn) {
            sessionManager.updateLastActivityTime()
        }
        return super.dispatchTouchEvent(ev)
    }
    
    private fun checkSessionTimeout() {
        if (authViewModel.isLoggedIn && sessionManager.isSessionExpired()) {
            // Session expired, logout user
            Toast.makeText(this, "Sesi Anda telah berakhir. Silakan login kembali.", Toast.LENGTH_LONG).show()
            performLogout()
        }
    }
    
    private fun performLogout() {
        sessionManager.endSession()
        budgetViewModel.clearData()
        roomViewModel.clearData()
        authViewModel.signOut()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    navigationController.navigateTo(Screen.Dashboard, addToBackStack = false)
                    true
                }
                R.id.nav_income -> {
                    navigationController.navigateTo(Screen.Income, addToBackStack = false)
                    true
                }
                R.id.nav_expense -> {
                    navigationController.navigateTo(Screen.Expense, addToBackStack = false)
                    true
                }
                R.id.nav_track -> {
                    navigationController.navigateTo(Screen.TrackActivity, addToBackStack = false)
                    true
                }
                else -> false
            }
        }
    }

    private fun observeAuthState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.authState.collect { state ->
                    when (state) {
                        is AuthState.Authenticated -> {
                            // Start session when user authenticated
                            sessionManager.startSession()
                            showMainContent()
                            budgetViewModel.setUserId(state.user.uid)
                            roomViewModel.setUser(state.user.uid, state.user.displayName)
                        }
                        is AuthState.Unauthenticated -> {
                            showAuthContent()
                        }
                        else -> { /* Loading or Idle */ }
                    }
                }
            }
        }
    }

    private fun showMainContent() {
        // Post visibility changes to avoid SurfaceSyncGroup timing issues
        binding.root.post {
            binding.bottomNavigation.visibility = View.VISIBLE
            binding.toolbar.visibility = View.VISIBLE
        }
        navigationController.navigateToWithClearBackStack(Screen.Dashboard)
        binding.bottomNavigation.selectedItemId = R.id.nav_dashboard
        
        // Setup logout in toolbar
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_logout -> {
                    performLogout()
                    true
                }
                else -> false
            }
        }
    }

    private fun showAuthContent() {
        // Post visibility changes to avoid SurfaceSyncGroup timing issues
        binding.root.post {
            binding.bottomNavigation.visibility = View.GONE
            binding.toolbar.visibility = View.GONE
        }
        navigationController.navigateToWithClearBackStack(Screen.Login)
    }

    fun onUserAuthenticated() {
        // Called from LoginFragment/RegisterFragment after successful auth
        // Auth state observer will handle the navigation
    }

    fun navigateToRegister() {
        navigationController.navigateTo(Screen.Register)
    }

    fun navigateToLogin() {
        navigationController.goBack()
    }
    
    fun navigateToRoomDetail() {
        navigationController.navigateTo(Screen.RoomDetail)
    }

    override fun onBackPressed() {
        if (!navigationController.goBack()) {
            super.onBackPressed()
        }
    }
}
