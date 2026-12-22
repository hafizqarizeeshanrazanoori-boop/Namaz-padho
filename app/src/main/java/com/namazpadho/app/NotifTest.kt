package com.namazpadho.app

import android.app.AlarmManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import java.util.Date

object NotifTest {
    fun log(c: Context, key: String, msg: String) {
        c.getSharedPreferences("notif", Context.MODE_PRIVATE).edit().putString(key, msg).apply()
    }

    fun send(c: Context) {
        NotifCfg.load(c)
        val rows = PrayerCalc.today()
        val body = "Zohar time is out\n" +
                "Asr time is start at: " + PrayerCalc.fmt(rows[2].start) + "\n" +
                "Location: " + (if (NotifCfg.address.isNotBlank()) NotifCfg.address else NotifCfg.city)
        NotifSched.show(c, 900001, 0, 0, "test", "Namaz time", body)
        NotifSched.show(c, 900002, 1, 1, "test", "Namaz reminder: Zohar", "Have you prayed Zohar? : " + NotifCfg.name)
        try {
            NotifSched.show(c, 900003, 3, 2, "test", "Azan test", "Azan")
        } catch (x: Throwable) {
            log(c, "dbgA", "AZAN ERR: " + x)
        }

        val e = NotifPlan.next(System.currentTimeMillis())
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        val p = c.getSharedPreferences("notif", Context.MODE_PRIVATE)
        val msg = "Agla event: " + (if (e == null) "koi nahi" else Date(e.time).toString() + " type " + e.type) +
                "\nExact alarm: " + exact +
                "\nScheduled: " + p.getString("dbgS", "-") +
                "\nReceiver: " + p.getString("dbgR", "-") +
                "\nAzan: " + p.getString("dbgA", "-")
        NotifSched.show(c, 900004, 0, 0, "test", "Debug", msg)
    }
}
