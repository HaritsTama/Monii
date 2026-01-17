package com.example.monnii.modeldata

import android.graphics.Color

enum class Frequency(val displayName: String, val color: Int) {
    DAILY("Harian", Color.parseColor("#1B5E20")),           // Dark green
    WEEKLY("Mingguan", Color.parseColor("#2E7D32")),        // Medium dark green
    BIWEEKLY("Dua Mingguan", Color.parseColor("#388E3C")),  // Medium green
    MONTHLY("Bulanan", Color.parseColor("#4CAF50")),         // Standard green
    YEARLY("Tahunan", Color.parseColor("#66BB6A")),          // Light green
    CUSTOM("Custom", Color.parseColor("#81C784"));           // Lighter green
    
    companion object {
        fun getDisplayList(): List<String> = values().map { it.displayName }
    }
}
