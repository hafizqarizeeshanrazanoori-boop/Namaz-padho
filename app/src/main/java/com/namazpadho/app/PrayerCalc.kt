package com.namazpadho.app

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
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
    var lat = 28.6139
    var lon = 77.2090
    var city = "New Delhi"
    var hanafi = true
    var method = 0

    val methods = listOf(
        "Karachi",
        "Muslim World League",
        "Umm al-Qura",
        "ISNA (North America)",
        "Egyptian"
    )

    private fun params(): CalculationParameters {
        val m = when (method) {
            1 -> CalculationMethod.MUSLIM_WORLD_LEAGUE
            2 -> CalculationMethod.UMM_AL_QURA
            3 -> CalculationMethod.NORTH_AMERICA
            4 -> CalculationMethod.EGYPTIAN
            else -> CalculationMethod.KARACHI
        }
        val p = m.parameters
        p.madhab = if (hanafi) Madhab.HANAFI else Madhab.SHAFI
        return p
    }

    private fun timesFor(day: Date): PrayerTimes =
        PrayerTimes(Coordinates(lat, lon), DateComponents.from(day), params())

    private fun addDays(d: Date, n: Int): Date {
        val c = Calendar.getInstance()
        c.time = d
        c.add(Calendar.DAY_OF_YEAR, n)
        return c.time
    }

    // offset 0 = aaj, 1 = kal, waghera
    fun forDay(offset: Int): List<PrayerRow> {
        val day = addDays(Date(), offset)
        val t = timesFor(day)
        val next = timesFor(addDays(day, 1))
        return listOf(
            PrayerRow("fajr", t.fajr, t.sunrise),
            PrayerRow("zohr", t.dhuhr, t.asr),
            PrayerRow("asr", t.asr, t.maghrib),
            PrayerRow("maghrib", t.maghrib, t.isha),
            PrayerRow("isha", t.isha, next.fajr)
        )
    }

    fun today(): List<PrayerRow> = forDay(0)

    // Ek namaz ke agle 5 din (kal se)
    fun nextDays(index: Int): List<Pair<Date, PrayerRow>> =
        (1..5).map { i -> Pair(addDays(Date(), i), forDay(i)[index]) }

    fun fmt(d: Date): String =
        SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(d)

    fun fmtDay(d: Date): String =
        SimpleDateFormat("EEE, dd MMM", Locale.ENGLISH).format(d)

    // Agli namaz ka number, sab nikal gayi ho to -1
    fun nextIndex(rows: List<PrayerRow>, now: Date = Date()): Int {
        for (i in rows.indices) if (rows[i].start.after(now)) return i
        return -1
    }
}
