package com.namazpadho.app

import android.content.Context

object NotifTest {
    fun send(c: Context) {
        NotifCfg.load(c)
        val rows = PrayerCalc.today()
        val body = "Zohar time is out\n" +
                "Asr time is start at: " + PrayerCalc.fmt(rows[2].start) + "\n" +
                "Location: " + (if (NotifCfg.address.isNotBlank()) NotifCfg.address else NotifCfg.city)
        NotifSched.show(c, 900001, 0, 0, "test", "Namaz time", body)
        NotifSched.show(c, 900002, 1, 1, "test", "Namaz reminder: Zohar", "Have you prayed Zohar? : " + NotifCfg.name)
    }
}
