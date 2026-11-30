package com.namazpadho.app

import android.icu.text.SimpleDateFormat
import android.icu.util.IslamicCalendar
import java.util.Date
import java.util.Locale

object Hijri {
    // adj: tareekh ek din aage/peeche karne ke liye (-1, 0, 1)
    fun urdu(d: Date, adj: Int): String {
        val cal = IslamicCalendar()
        cal.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        cal.timeInMillis = d.time + adj * 86400000L
        val f = SimpleDateFormat("d MMMM y", Locale("ur"))
        f.calendar = cal
        return f.format(cal.time)
    }
}
