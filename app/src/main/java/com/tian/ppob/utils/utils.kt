package com.tian.ppob.utils

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import java.text.NumberFormat
import java.util.Locale

fun Int.toRupiah(): String {
    return NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(this.toDouble()).replace("Rp", "Rp. ").replace(",00", "")
}

fun Context.showToast(message : String){
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}