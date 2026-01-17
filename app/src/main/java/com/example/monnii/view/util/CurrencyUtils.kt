package com.example.monnii.view.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    private val indonesianLocale = Locale("id", "ID")
    private val formatter = NumberFormat.getCurrencyInstance(indonesianLocale)
    
    fun formatRupiah(amount: Long): String {
        return formatter.format(amount)
    }
    
    fun formatRupiahSimple(amount: Long): String {
        return "Rp ${NumberFormat.getNumberInstance(indonesianLocale).format(amount)}"
    }
}
