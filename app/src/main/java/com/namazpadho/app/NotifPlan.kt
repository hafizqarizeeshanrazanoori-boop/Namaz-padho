package com.namazpadho.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// type: 0 = waqt ka message, 1 = Han/Na sawal (khatam hone se pehle), 2 = Han/Na sawal (khatam hone ke baad), 3 = azan
// index: type 0 mein 0 fajr shuru, 1 tulu-e-aftab, 2 zohr shuru, 3 asr shuru, 4 maghrib shuru, 5 isha shuru
//        type 1, 2 aur 3 mein namaz ka number 0 se 4
data class NotifEvent(
    val time: Long,
    val type: Int,
    val index: Int,
    val dateKey: String,
    val title: String,
    val body: String
) {
    val id: Int get() = (time / 60000L).toInt() * 3 + type
}

object NotifPlan {
    val YES: List<String> get() = (0..7).map { tr("np_yes", it) }
    val NO: List<String> get() = (0..7).map { tr("np_no", it) }

    // b: 0 fajr shuru (isha khatam), 1 tulu-e-aftab (fajr khatam), 2 zohr shuru,
    //    3 asr shuru (zohr khatam), 4 maghrib shuru (asr khatam), 5 isha shuru (maghrib khatam)
    private val OUT_OF = intArrayOf(4, 0, -1, 1, 2, 3)
    private val START_OF = intArrayOf(0, -1, 1, 2, 3, 4)

    private fun name(i: Int, lang: Int): String = tr("np_n$i", lang)

    private fun timeBody(b: Int, rows: List<PrayerRow>, lang: Int): String {
        val l = ArrayList<String>()
        val o = OUT_OF[b]
        val s = START_OF[b]
        if (o >= 0 && NotifCfg.onEnd) {
            l.add(tr("np_out", lang).format(name(o, lang)))
        }
        if (s >= 0 && NotifCfg.onStart) {
            l.add(tr("np_start", lang).format(name(s, lang), PrayerCalc.fmt(rows[s].start)))
        }
        if (b == 1 && NotifCfg.onDate) {
            val d = rows[0].end
            l.add(tr("np_today", lang).format(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(d)))
            l.add(tr("np_urdu", lang).format(Hijri.urdu(d, NotifCfg.adj)))
        }
        if (l.isEmpty()) return ""
        l.add(tr("np_loc", lang).format(if (NotifCfg.address.isNotBlank()) NotifCfg.address else NotifCfg.city))
        return l.joinToString("\n")
    }

    fun events(): List<NotifEvent> {
        val lang = NotifCfg.lang
        val out = ArrayList<NotifEvent>()
        for (off in 0..1) {
            val rows = PrayerCalc.forDay(off)
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, off)
            val dk = OmrData.key(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
            val bt = listOf(rows[0].start, rows[0].end, rows[1].start, rows[2].start, rows[3].start, rows[4].start)
            for (b in 0..5) {
                val body = timeBody(b, rows, lang)
                if (body.isNotEmpty()) {
                    out.add(NotifEvent(bt[b].time, 0, b, dk, tr("np_ttime", lang), body))
                }
            }
            for (i in 0..4) {
                if (NotifCfg.pray[i]) {
                    // Maghrib (i == 3) ki azan time shuru hone ke 2 minute baad, baaki namaz ki azan settings ke hisaab se
                    val azanGap = if (i == 3) 2 * 60000L else NotifCfg.azanMin * 60000L
                    out.add(
                        NotifEvent(
                            rows[i].start.time + azanGap, 3, i, dk,
                            name(i, lang), tr("np_azan", lang)
                        )
                    )
                }
                val q = tr("np_quest", lang).format(name(i, lang), NotifCfg.name)
                val ttl = tr("np_task", lang) + ": " + name(i, lang)
                val end = rows[i].end.time
                if (NotifCfg.onPre) {
                    out.add(NotifEvent(end - NotifCfg.preMin * 60000L, 1, i, dk, ttl, q))
                }
                if (NotifCfg.onPost) {
                    out.add(NotifEvent(end + NotifCfg.postMin * 60000L, 2, i, dk, ttl, q))
                }
            }
        }
        return out.sortedBy { it.time }
    }

    fun next(after: Long): NotifEvent? = events().firstOrNull { it.time > after }
}
