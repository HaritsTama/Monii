package com.example.monnii.view.controlNavigation

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.monnii.R
import com.example.monnii.view.route.Screen

class NavigationController(
    private val fragmentManager: FragmentManager,
    private val containerId: Int
) {
    fun navigateTo(screen: Screen, addToBackStack: Boolean = true) {
        val fragment = screen.createFragment()
        val transaction = fragmentManager.beginTransaction()
            .setReorderingAllowed(true) // Optimize fragment transactions
            .replace(containerId, fragment, screen.tag)
        
        if (addToBackStack) {
            transaction.addToBackStack(screen.tag)
        }
        
        transaction.commit()
    }
    
    fun navigateToWithClearBackStack(screen: Screen) {
        // Clear back stack first
        fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        
        // Then navigate with optimized transaction
        val fragment = screen.createFragment()
        fragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(containerId, fragment, screen.tag)
            .commit()
    }
    
    fun goBack(): Boolean {
        return if (fragmentManager.backStackEntryCount > 0) {
            fragmentManager.popBackStack()
            true
        } else {
            false
        }
    }
    
    fun getCurrentFragment(): Fragment? {
        return fragmentManager.findFragmentById(containerId)
    }
}
