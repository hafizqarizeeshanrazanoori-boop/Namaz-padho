package com.namazpadho.app

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import java.util.Date

object Hijri {
    private val months = listOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
        "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
    )

    private fun digits(n: Int): String {
        val d = "۰۱۲۳۴۵۶۷۸۹"
        return n.toString().map { d[it - '0'] }.joinToString("")
    }

    // adj: tareekh ek din aage/peeche karne ke liye (-1, 0, 1)
    fun urdu(d: Date, adj: Int): String {
        val cal = IslamicCalendar()
        cal.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        cal.timeInMillis = d.time + adj * 86400000L
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val m = cal.get(Calendar.MONTH)
        val y = cal.get(Calendar.YEAR)
        return "\u200F" + digits(day) + " " + months[m.coerceIn(0, 11)] + " " + digits(y)
    }
}
