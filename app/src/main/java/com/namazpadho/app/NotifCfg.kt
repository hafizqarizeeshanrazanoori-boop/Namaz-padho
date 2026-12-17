package com.namazpadho.app

import android.content.Context

object NotifCfg {
    var lang = 0
    var name = ""
    var city = "New Delhi"
    var address = ""
    var adj = -1

    // Khatam hone se pehle kitne minute, aur khatam hone ke baad kitne minute
    var preMin = 10
    var postMin = 1
    var azanMin = 10

    var onStart = true
    var onEnd = true
    var onDate = true
    var onPre = true
    var onPost = true
    var onAzan = true

    // 0 Fajr, 1 Zohar, 2 Asr, 3 Maghrib, 4 Isha
    val pray = BooleanArray(5) { true }

    // Purani files ke liye
    val onTime: Boolean get() = onStart || onEnd
    val onCheck: Boolean get() = onPre || onPost

    private fun p(c: Context) = c.getSharedPreferences("notif", Context.MODE_PRIVATE)

    // App ki settings ka nuskha, taaki app band hone par bhi notification kaam kare
    fun save(c: Context, app: AppState) {
        p(c).edit()
            .putInt("lang", app.lang)
            .putString("name", (app.first + " " + app.last).trim())
            .putString("city", app.city)
            .putString("address", app.address)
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
        postMin = s.getInt("post", 1)
        azanMin = s.getInt("azanMin", 10)
        onStart = s.getBoolean("onStart", s.getBoolean("onTime", true))
        onEnd = s.getBoolean("onEnd", s.getBoolean("onTime", true))
        onDate = s.getBoolean("onDate", true)
        onPre = s.getBoolean("onPre", s.getBoolean("onCheck", true))
        onPost = s.getBoolean("onPost", s.getBoolean("onCheck", true))
        onAzan = s.getBoolean("onAzan", true)
        for (i in 0..4) pray[i] = s.getBoolean("p" + i, true)
    }

    // Poori settings, jab app band ho aur alarm chale
    fun load(c: Context) {
        loadSwitches(c)
        val s = p(c)
        lang = s.getInt("lang", 0)
        name = s.getString("name", "") ?: ""
        city = s.getString("city", "New Delhi") ?: "New Delhi"
        address = s.getString("address", "") ?: ""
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

    fun setPost(c: Context, v: Int) {
        postMin = v
        p(c).edit().putInt("post", v).apply()
    }

    fun setAzanMin(c: Context, v: Int) {
        azanMin = v
        p(c).edit().putInt("azanMin", v).apply()
    }

    fun setOnStart(c: Context, v: Boolean) {
        onStart = v
        p(c).edit().putBoolean("onStart", v).apply()
    }

    fun setOnEnd(c: Context, v: Boolean) {
        onEnd = v
        p(c).edit().putBoolean("onEnd", v).apply()
    }

    fun setOnDate(c: Context, v: Boolean) {
        onDate = v
        p(c).edit().putBoolean("onDate", v).apply()
    }

    fun setOnPre(c: Context, v: Boolean) {
        onPre = v
        p(c).edit().putBoolean("onPre", v).apply()
    }

    fun setOnPost(c: Context, v: Boolean) {
        onPost = v
        p(c).edit().putBoolean("onPost", v).apply()
    }

    fun setOnAzan(c: Context, v: Boolean) {
        onAzan = v
        p(c).edit().putBoolean("onAzan", v).apply()
    }

    fun setPray(c: Context, i: Int, v: Boolean) {
        pray[i] = v
        p(c).edit().putBoolean("p" + i, v).apply()
    }

    // Purani files ke liye
    fun setOnTime(c: Context, v: Boolean) {
        setOnStart(c, v)
        setOnEnd(c, v)
    }

    fun setOnCheck(c: Context, v: Boolean) {
        setOnPre(c, v)
        setOnPost(c, v)
    }
}
