package com.namazpadho.app

import android.content.Context

object NotifCfg {
    var lang = 0
    var name = ""
    var city = "New Delhi"
    var adj = -1
    var preMin = 10
    var onTime = true
    var onCheck = true
    var onDate = true

    private fun p(c: Context) = c.getSharedPreferences("notif", Context.MODE_PRIVATE)

    // App ki settings ka nuskha, taaki app band hone par bhi notification kaam kare
    fun save(c: Context, app: AppState) {
        p(c).edit()
            .putInt("lang", app.lang)
            .putString("name", (app.first + " " + app.last).trim())
            .putString("city", app.city)
            .putString("lat", PrayerCalc.lat.toString())
            .putString("lon", PrayerCalc.lon.toString())
            .putBoolean("hanafi", app.hanafi)
            .putInt("method", app.method)
            .putInt("adj", app.hijriAdj)
            .apply()
    }

    // Sirf on/off aur minute wale option
    fun loadSwitches(c: Context) {
        val s = p(c)
        preMin = s.getInt("pre", 10)
        onTime = s.getBoolean("onTime", true)
        onCheck = s.getBoolean("onCheck", true)
        onDate = s.getBoolean("onDate", true)
    }

    // Poori settings, jab app band ho aur alarm chale
    fun load(c: Context) {
        loadSwitches(c)
        val s = p(c)
        lang = s.getInt("lang", 0)
        name = s.getString("name", "") ?: ""
        city = s.getString("city", "New Delhi") ?: "New Delhi"
        adj = s.getInt("adj", -1)
        PrayerCalc.lat = (s.getString("lat", null) ?: "28.6139").toDouble()
        PrayerCalc.lon = (s.getString("lon", null) ?: "77.2090").toDouble()
        PrayerCalc.city = city
        PrayerCalc.hanafi = s.getBoolean("hanafi", true)
        PrayerCalc.method = s.getInt("method", 0)
    }

    fun setPre(c: Context, v: Int) {
        preMin = v
        p(c).edit().putInt("pre", v).apply()
    }

    fun setOnTime(c: Context, v: Boolean) {
        onTime = v
        p(c).edit().putBoolean("onTime", v).apply()
    }

    fun setOnCheck(c: Context, v: Boolean) {
        onCheck = v
        p(c).edit().putBoolean("onCheck", v).apply()
    }

    fun setOnDate(c: Context, v: Boolean) {
        onDate = v
        p(c).edit().putBoolean("onDate", v).apply()
    }
}
