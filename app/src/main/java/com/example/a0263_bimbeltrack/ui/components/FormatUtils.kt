package com.example.a0263_bimbeltrack.ui.components

import java.text.NumberFormat
import java.util.Locale

// Helper pemformat mata uang Rupiah rapi (contoh: Rp 150.000)
fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return "Rp ${formatter.format(amount.toLong())}"
}
