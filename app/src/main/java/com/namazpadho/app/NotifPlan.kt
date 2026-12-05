package com.namazpadho.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// type: 0 = waqt ka message, 1 = Han/Na sawal (khatam hone se pehle), 2 = Han/Na sawal (khatam hone ke baad)
// index: type 0 mein 0 fajr shuru, 1 tulu-e-aftab, 2 zohr shuru, 3 asr shuru, 4 maghrib shuru, 5 isha shuru
//        type 1 aur 2 mein namaz ka number 0 se 4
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
    private val NAMES = listOf(
        listOf("Fajr", "Zohar", "Asr", "Maghrib", "Isha"),
        listOf("फ़ज्र", "ज़ोहर", "असर", "मग़रिब", "इशा"),
        listOf("فجر", "ظہر", "عصر", "مغرب", "عشاء"),
        listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
    )
    private val OUT = listOf("%s time is out", "%s का वक़्त ख़त्म हुआ", "%s کا وقت ختم ہوا", "انتهى وقت %s")
    private val START = listOf("%s time is start at: %s", "%s का वक़्त शुरू: %s", "%s کا وقت شروع: %s", "بدأ وقت %s: %s")
    private val LOC = listOf("Location: %s", "जगह: %s", "مقام: %s", "الموقع: %s")
    private val TODAY = listOf("Today: %s", "आज: %s", "آج: %s", "اليوم: %s")
    private val URDU = listOf("Urdu date: %s", "उर्दू तारीख़: %s", "اردو تاریخ: %s", "التاريخ الهجري: %s")
    private val TTIME = listOf("Namaz time", "नमाज़ का वक़्त", "نماز کا وقت", "وقت الصلاة")
    private val TASK = listOf("Namaz reminder", "नमाज़ रिमाइंडर", "نماز ریمائنڈر", "تذكير الصلاة")
    private val QUEST = listOf(
        "Have you prayed %s? : %s",
        "क्या आपने %s की नमाज़ पढ़ी है? : %s",
        "کیا آپ نے %s کی نماز پڑھی ہے؟ : %s",
        "هل صليت %s؟ : %s"
    )
    val YES = listOf("✅ Han", "✅ हाँ", "✅ ہاں", "✅ نعم")
    val NO = listOf("❌ Na", "❌ नहीं", "❌ نہیں", "❌ لا")

    private fun name(i: Int, lang: Int): String = NAMES[lang][i]

    private fun timeBody(b: Int, rows: List<PrayerRow>, lang: Int): String {
        val l = ArrayList<String>()
        if (NotifCfg.onTime) {
            when (b) {
                0 -> {
                    l.add(OUT[lang].format(name(4, lang)))
                    l.add(START[lang].format(name(0, lang), PrayerCalc.fmt(rows[0].start)))
                }
                1 -> l.add(OUT[lang].format(name(0, lang)))
                2 -> l.add(START[lang].format(name(1, lang), PrayerCalc.fmt(rows[1].start)))
                3 -> {
                    l.add(OUT[lang].format(name(1, lang)))
                    l.add(START[lang].format(name(2, lang), PrayerCalc.fmt(rows[2].start)))
                }
                4 -> {
                    l.add(OUT[lang].format(name(2, lang)))
                    l.add(START[lang].format(name(3, lang), PrayerCalc.fmt(rows[3].start)))
                }
                else -> {
                    l.add(OUT[lang].format(name(3, lang)))
                    l.add(START[lang].format(name(4, lang), PrayerCalc.fmt(rows[4].start)))
                }
            }
        }
        if (b == 1 && NotifCfg.onDate) {
            val d = rows[0].end
            l.add(TODAY[lang].format(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(d)))
            l.add(URDU[lang].format(Hijri.urdu(d, NotifCfg.adj)))
        }
        l.add(LOC[lang].format(NotifCfg.city))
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
                val show = if (b == 1) (NotifCfg.onTime || NotifCfg.onDate) else NotifCfg.onTime
                if (show) {
                    out.add(NotifEvent(bt[b].time, 0, b, dk, TTIME[lang], timeBody(b, rows, lang)))
                }
            }
            if (NotifCfg.onCheck) {
                for (i in 0..4) {
                    val q = QUEST[lang].format(name(i, lang), NotifCfg.name)
                    val ttl = TASK[lang] + ": " + name(i, lang)
                    val end = rows[i].end.time
                    out.add(NotifEvent(end - NotifCfg.preMin * 60000L, 1, i, dk, ttl, q))
                    out.add(NotifEvent(end + 60000L, 2, i, dk, ttl, q))
                }
            }
        }
        return out.sortedBy { it.time }
    }

    fun next(after: Long): NotifEvent? = events().firstOrNull { it.time > after }
}
