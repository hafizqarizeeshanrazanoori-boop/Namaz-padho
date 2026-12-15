package com.namazpadho.app

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState(private val prefs: SharedPreferences) {
    var lang by mutableStateOf(prefs.getInt("lang", 0))
    var first by mutableStateOf(prefs.getString("first", "") ?: "")
    var last by mutableStateOf(prefs.getString("last", "") ?: "")
    var themeMode by mutableStateOf(prefs.getInt("theme", -1))
    var city by mutableStateOf(prefs.getString("city", "New Delhi") ?: "New Delhi")
    var hijriAdj by mutableStateOf(prefs.getInt("hijriAdj", -1))
    var hanafi by mutableStateOf(prefs.getBoolean("hanafi", true))
    var method by mutableStateOf(prefs.getInt("method", 0))
    var loggedIn by mutableStateOf(prefs.getBoolean("done", false))
    var address by mutableStateOf(prefs.getString("address", "") ?: "")
    var autoLoc by mutableStateOf(prefs.getBoolean("autoLoc", true))

    init {
        PrayerCalc.lat = (prefs.getString("lat", null) ?: "28.6139").toDouble()
        PrayerCalc.lon = (prefs.getString("lon", null) ?: "77.2090").toDouble()
        PrayerCalc.city = city
        PrayerCalc.hanafi = hanafi
        PrayerCalc.method = method
    }

    fun chooseLang(i: Int) {
        lang = i
        prefs.edit().putInt("lang", i).apply()
    }

    fun chooseTheme(i: Int) {
        themeMode = i
        prefs.edit().putInt("theme", i).apply()
    }

        fun chooseAuto(name: String, lat: Double, lon: Double, full: String) {
        city = name
        PrayerCalc.city = name
        PrayerCalc.lat = lat
        PrayerCalc.lon = lon
        address = full
        autoLoc = true
        prefs.edit()
            .putString("city", name)
            .putString("lat", lat.toString())
            .putString("lon", lon.toString())
            .putString("address", full)
            .putBoolean("autoLoc", true)
            .apply()
    }

    fun chooseCity(name: String, lat: Double, lon: Double) {
        address = ""
        autoLoc = false
        prefs.edit().putString("address", "").putBoolean("autoLoc", false).apply()
        city = name
        PrayerCalc.city = name
        PrayerCalc.lat = lat
        PrayerCalc.lon = lon
        prefs.edit()
            .putString("city", name)
            .putString("lat", lat.toString())
            .putString("lon", lon.toString())
            .apply()
    }

    fun chooseHijriAdj(v: Int) {
        hijriAdj = v
        prefs.edit().putInt("hijriAdj", v).apply()
    }

    fun chooseHanafi(v: Boolean) {
        hanafi = v
        PrayerCalc.hanafi = v
        prefs.edit().putBoolean("hanafi", v).apply()
    }

    fun chooseMethod(v: Int) {
        method = v
        PrayerCalc.method = v
        prefs.edit().putInt("method", v).apply()
    }

    fun login(f: String, l: String) {
        first = f
        last = l
        loggedIn = true
        prefs.edit().putBoolean("done", true).putString("first", f).putString("last", l).apply()
    }

    fun logout() {
        first = ""
        last = ""
        loggedIn = false
        prefs.edit().putBoolean("done", false).remove("first").remove("last").apply()
    }
}
