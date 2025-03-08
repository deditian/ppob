package com.tian.ppob.utils

import java.text.NumberFormat
import java.util.Locale

fun Int.toRupiah(): String {
    return NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(this.toDouble()).replace("Rp", "Rp. ").replace(",00", "")
}