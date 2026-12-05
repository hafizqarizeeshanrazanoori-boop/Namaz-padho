package com.namazpadho.app

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

object OmrData {
    // key "2026-11-08" -> 5 akshar (F Z A M I): 0 pending, 1 padhi, 2 nahi padhi
    val map = mutableStateMapOf<String, String>()
    private var loaded = false

    private fun prefs(c: Context) =
        c.getSharedPreferences("omr", Context.MODE_PRIVATE)

    fun load(c: Context) {
        if (loaded) return
        loaded = true
        prefs(c).all.forEach { (k, v) -> if (v is String) map[k] = v }
    }

    fun key(y: Int, m: Int, d: Int): String =
        String.format("%04d-%02d-%02d", y, m, d)

    fun get(k: String, i: Int): Int =
        (map[k] ?: "00000")[i] - '0'

    fun set(c: Context, k: String, i: Int, v: Int) {
        val cur = (map[k] ?: "00000").toCharArray()
        cur[i] = '0' + v
        val s = String(cur)
        map[k] = s
        prefs(c).edit().putString(k, s).apply()
    }

    // tap par: pending -> padhi -> nahi padhi -> pending
    fun next(c: Context, k: String, i: Int) {
        set(c, k, i, (get(k, i) + 1) % 3)
    }

    fun reset(c: Context) {
        map.clear()
        prefs(c).edit().clear().apply()
    }

    // prefix "2026" = saal, "2026-11" = mahina
    fun count(prefix: String, state: Int): Int =
        map.entries
            .filter { it.key.startsWith(prefix) }
            .sumOf { e -> e.value.count { it == '0' + state } }
}
