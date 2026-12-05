package com.namazpadho.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Rates {
    var silverPerGram by mutableStateOf(152.57)
    var wheatPerKg by mutableStateOf(30.0)

    // Online source abhi juda nahi hai.
    // Source milne par sirf yahin code jodna hai.
    suspend fun sync(): Boolean {
        return false
    }
}
