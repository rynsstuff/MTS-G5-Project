package com.example.microstuff.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val localeID = Locale("in", "ID")

    fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(localeID)
        return "Rp ${formatter.format(amount)}"
    }
}