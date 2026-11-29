package com.namazpadho.app

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PrayerRow(val key: String, val start: Date, val end: Date)

object PrayerCalc {
    // Abhi ke liye New Delhi
    const val LAT = 28.6139
    const val LON = 77.2090

    private fun timesFor(day: Date): PrayerTimes {
        val params = CalculationMethod.KARACHI.parameters
        params.madhab = Madhab.HANAFI
        return PrayerTimes(Coordinates(LAT, LON), DateComponents.from(day), params)
    }

    fun today(): List<PrayerRow> {
        val now = Date()
        val t = timesFor(now)
        val cal = Calendar.getInstance()
        cal.time = now
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrow = timesFor(cal.time)
        return listOf(
            PrayerRow("fajr", t.fajr, t.sunrise),
            PrayerRow("zohr", t.dhuhr, t.asr),
            PrayerRow("asr", t.asr, t.maghrib),
            PrayerRow("maghrib", t.maghrib, t.isha),
            PrayerRow("isha", t.isha, tomorrow.fajr)
        )
    }

    fun fmt(d: Date): String =
        SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(d)

    // Agli namaz ka number, sab nikal gayi ho to -1
    fun nextIndex(rows: List<PrayerRow>, now: Date = Date()): Int {
        for (i in rows.indices) if (rows[i].start.after(now)) return i
        return -1
    }
}
