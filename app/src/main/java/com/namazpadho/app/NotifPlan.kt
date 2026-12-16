package com.namazpadho.app

import java.text.SimpleDateFormat
import java.util.Calendar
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
    // क्रम: English, Hindi, Urdu, Arabic, Marathi, Telugu, Kannada, Gujarati
    private val NAMES = listOf(
        listOf("Fajr", "Zohar", "Asr", "Maghrib", "Isha"),
        listOf("फ़ज्र", "ज़ोहर", "असर", "मग़रिब", "इशा"),
        listOf("فجر", "ظہر", "عصر", "مغرب", "عشاء"),
        listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء"),
        listOf("फज्र", "जुहर", "असर", "मगरिब", "इशा"),
        listOf("ఫజ్ర్", "జొహ్ర్", "అస్ర్", "మగ్రిబ్", "ఇషా"),
        listOf("ಫಜ್ರ್", "ಜುಹ್ರ್", "ಅಸ್ರ್", "ಮಗ್ರಿಬ್", "ಇಶಾ"),
        listOf("ફજર", "ઝોહર", "અસર", "મગરિબ", "ઇશા")
    )
    private val OUT = listOf(
        "%s time is out", "%s का वक़्त ख़त्म हुआ", "%s کا وقت ختم ہوا", "انتهى وقت %s",
        "%s ची वेळ संपली", "%s సమయం ముగిసింది", "%s ಸಮಯ ಮುಗಿದಿದೆ", "%s નો સમય પૂરો થયો"
    )
    private val START = listOf(
        "%s time is start at: %s", "%s का वक़्त शुरू: %s", "%s کا وقت شروع: %s", "بدأ وقت %s: %s",
        "%s ची वेळ सुरू: %s", "%s సమయం ప్రారంభం: %s", "%s ಸಮಯ ಆರಂಭ: %s", "%s નો સમય શરૂ: %s"
    )
    private val LOC = listOf(
        "Location: %s", "जगह: %s", "مقام: %s", "الموقع: %s",
        "ठिकाण: %s", "స్థానం: %s", "ಸ್ಥಳ: %s", "સ્થાન: %s"
    )
    private val TODAY = listOf(
        "Today: %s", "आज: %s", "آج: %s", "اليوم: %s",
        "आज: %s", "ఈ రోజు: %s", "ಇಂದು: %s", "આજે: %s"
    )
    private val URDU = listOf(
        "Urdu date: %s", "उर्दू तारीख़: %s", "اردو تاریخ: %s", "التاريخ الهجري: %s",
        "उर्दू तारीख: %s", "ఉర్దూ తేదీ: %s", "ಉರ್ದು ದಿನಾಂಕ: %s", "ઉર્દૂ તારીખ: %s"
    )
    private val TTIME = listOf(
        "Namaz time", "नमाज़ का वक़्त", "نماز کا وقت", "وقت الصلاة",
        "नमाजची वेळ", "నమాజ్ సమయం", "ನಮಾಜ್ ಸಮಯ", "નમાઝનો સમય"
    )
    private val AZAN = listOf(
        "Azan time", "अज़ान का वक़्त", "اذان کا وقت", "وقت الأذان",
        "अजानची वेळ", "అజాన్ సమయం", "ಅಜಾನ್ ಸಮಯ", "અઝાનનો સમય"
    )
    private val TASK = listOf(
        "Namaz reminder", "नमाज़ रिमाइंडर", "نماز ریمائنڈر", "تذكير الصلاة",
        "नमाज स्मरणपत्र", "నమాజ్ రిమైండర్", "ನಮಾಜ್ ರಿಮೈಂಡರ್", "નમાઝ રિમાઇન્ડર"
    )
    private val QUEST = listOf(
        "Have you prayed %s? : %s",
        "क्या आपने %s की नमाज़ पढ़ी है? : %s",
        "کیا آپ نے %s کی نماز پڑھی ہے؟ : %s",
        "هل صليت %s؟ : %s",
        "तुम्ही %s ची नमाज पढली का? : %s",
        "మీరు %s నమాజ్ చదివారా? : %s",
        "ನೀವು %s ನಮಾಜ್ ಓದಿದ್ದೀರಾ? : %s",
        "શું તમે %s ની નમાઝ પઢી? : %s"
    )
    val YES = listOf("✅ Yes", "✅ हाँ", "✅ ہاں", "✅ نعم", "✅ हो", "✅ అవును", "✅ ಹೌದು", "✅ હા")
    val NO = listOf("❌ No", "❌ नहीं", "❌ نہیں", "❌ لا", "❌ नाही", "❌ కాదు", "❌ ಇಲ್ಲ", "❌ ના")

    // b: 0 fajr shuru (isha khatam), 1 tulu-e-aftab (fajr khatam), 2 zohr shuru,
    //    3 asr shuru (zohr khatam), 4 maghrib shuru (asr khatam), 5 isha shuru (maghrib khatam)
    private val OUT_OF = intArrayOf(4, 0, -1, 1, 2, 3)
    private val START_OF = intArrayOf(0, -1, 1, 2, 3, 4)

    private fun name(i: Int, lang: Int): String = NAMES[lang][i]

    private fun timeBody(b: Int, rows: List<PrayerRow>, lang: Int): String {
        val l = ArrayList<String>()
        val o = OUT_OF[b]
        val s = START_OF[b]
        if (o >= 0 && NotifCfg.onEnd && NotifCfg.pray[o]) {
            l.add(OUT[lang].format(name(o, lang)))
        }
        if (s >= 0 && NotifCfg.onStart && NotifCfg.pray[s]) {
            l.add(START[lang].format(name(s, lang), PrayerCalc.fmt(rows[s].start)))
        }
        if (b == 1 && NotifCfg.onDate) {
            val d = rows[0].end
            l.add(TODAY[lang].format(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(d)))
            l.add(URDU[lang].format(Hijri.urdu(d, NotifCfg.adj)))
        }
        if (l.isEmpty()) return ""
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
                val body = timeBody(b, rows, lang)
                if (body.isNotEmpty()) {
                    out.add(NotifEvent(bt[b].time, 0, b, dk, TTIME[lang], body))
                }
            }
            for (i in 0..4) {
                if (!NotifCfg.pray[i]) continue
                if (NotifCfg.onAzan) {
                    out.add(
                        NotifEvent(
                            rows[i].start.time + (if (i == 3) 0L else 10 * 60000L), 3, i, dk,
                            name(i, lang), AZAN[lang]
                        )
                    )
                }
                val q = QUEST[lang].format(name(i, lang), NotifCfg.name)
                val ttl = TASK[lang] + ": " + name(i, lang)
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
