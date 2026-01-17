package com.example.monnii.view.route

import androidx.fragment.app.Fragment
import com.example.monnii.view.fragment.DashboardFragment
import com.example.monnii.view.fragment.ExpenseFragment
import com.example.monnii.view.fragment.IncomeFragment
import com.example.monnii.view.fragment.LoginFragment
import com.example.monnii.view.fragment.RegisterFragment
import com.example.monnii.view.fragment.TrackActivityFragment
import com.example.monnii.view.fragment.RoomDetailFragment

sealed class Screen(val tag: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Income : Screen("income")
    object Expense : Screen("expense")
    object TrackActivity : Screen("track_activity")
    object RoomDetail : Screen("room_detail")
    
    fun createFragment(): Fragment {
        return when (this) {
            is Login -> LoginFragment()
            is Register -> RegisterFragment()
            is Dashboard -> DashboardFragment()
            is Income -> IncomeFragment()
            is Expense -> ExpenseFragment()
            is TrackActivity -> TrackActivityFragment()
            is RoomDetail -> RoomDetailFragment()
        }
    }
}
