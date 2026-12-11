package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Calendar

private val OT: Map<String, List<String>> = mapOf(
    "name" to listOf("Your Name", "आपका नाम", "آپ کا نام", "اسمك"),
    "day" to listOf("Day", "दिन", "دن", "اليوم"),
    "month" to listOf("Month", "महीना", "مہینہ", "الشهر"),
    "year" to listOf("Year", "साल", "سال", "السنة"),
    "record" to listOf("Monthly Namaz Record", "मासिक नमाज़ रिकॉर्ड", "ماہانہ نماز ریکارڈ", "سجل الصلاة الشهري"),
    "reset" to listOf("Reset Data", "डेटा मिटाएं", "ڈیٹا مٹائیں", "مسح البيانات"),
    "year_stats" to listOf("Year Stats", "साल के आँकड़े", "سال کے اعداد", "إحصاء السنة"),
    "month_stats" to listOf("Month Stats", "महीने के आँकड़े", "مہینے کے اعداد", "إحصاء الشهر"),
    "date" to listOf("Date", "तारीख़", "تاریخ", "التاريخ"),
    "padhi" to listOf("Padhi", "पढ़ी", "پڑھی", "صليت"),
    "nahi" to listOf("Nahi padhi", "नहीं पढ़ी", "نہیں پڑھی", "لم أصلِّ"),
    "pending" to listOf("Pending", "बाक़ी", "باقی", "معلّق"),
    "reset_q" to listOf(
        "Delete all namaz record?",
        "पूरा नमाज़ रिकॉर्ड मिटाना है?",
        "پورا نماز ریکارڈ مٹانا ہے؟",
        "هل تريد مسح كل السجل؟"
    ),
    "yes" to listOf("Yes", "हाँ", "ہاں", "نعم"),
    "no" to listOf("No", "नहीं", "نہیں", "لا"),
    "dua" to listOf(
        "Allah Ta'ala hamein pabandi se namaz padhne ki taufeeq ata farmaye. Aameen.",
        "अल्लाह तआला हमें पाबंदी से नमाज़ पढ़ने की तौफ़ीक़ अता फ़रमाए। आमीन।",
        "اللہ تعالیٰ ہمیں پابندی سے نماز پڑھنے کی توفیق عطا فرمائے۔ آمین۔",
        "نسأل الله أن يوفقنا للمحافظة على الصلاة. آمين."
    )
)

private fun ot(k: String, lang: Int): String = OT[k]?.getOrNull(lang) ?: k

private val MONTHS: List<List<String>> = listOf(
    listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
    listOf("جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
    listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
)

private val WEEK: List<List<String>> = listOf(
    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
    listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि"),
    listOf("اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"),
    listOf("أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
)

private val LETTERS = listOf("F", "Z", "A", "M", "I")

@Composable
private fun OmrChev(color: Color) {
    Canvas(Modifier.size(14.dp, 10.dp)) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(1f, 1f), Offset(w / 2, h - 1f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(color, Offset(w / 2, h - 1f), Offset(w - 1f, 1f), strokeWidth = 4f, cap = StrokeCap.Round)
    }
}

@Composable
private fun OmrPickBox(text: String, modifier: Modifier, onClick: () -> Unit) {
    val t = LocalTheme.current
    Row(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(t.card)
            .border(1.dp, t.line, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        BasicText(text, style = TextStyle(color = t.text, fontSize = 16.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.width(8.dp))
        OmrChev(t.accent)
    }
}

@Composable
private fun OmrListDialog(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
    val t = LocalTheme.current
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.line, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            BasicText(title, style = TextStyle(color = t.text, fontSize = 18.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                items.forEachIndexed { i, s ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(i) }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        BasicText(s, style = TextStyle(color = t.text, fontSize = 17.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OmrBtn(text: String, bg: Color, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, t.line, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text,
            style = TextStyle(color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        )
    }
}

@Composable
private fun OmrDot(letter: String, state: Int, green: Color, greenText: Color, red: Color, onClick: (() -> Unit)?) {
    val t = LocalTheme.current
    val bg = when (state) {
        1 -> green
        2 -> red
        else -> Color.Transparent
    }
    val fg = when (state) {
        1 -> greenText
        2 -> Color.White
        else -> t.text
    }
    var m = Modifier
        .size(30.dp)
        .clip(CircleShape)
        .background(bg)
    if (state == 0) m = m.border(2.dp, t.line, CircleShape)
    if (onClick != null) m = m.clickable { onClick() }
    Box(m, contentAlignment = Alignment.Center) {
        if (letter.isNotEmpty()) {
              BasicText(letter, style = TextStyle(color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun OmrCalendarPage(app: AppState) {
    val t = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { OmrData.load(ctx) }

    val now = remember { Calendar.getInstance() }
    val todayY = now.get(Calendar.YEAR)
    val todayM = now.get(Calendar.MONTH) + 1
    val todayD = now.get(Calendar.DAY_OF_MONTH)

    var year by remember { mutableStateOf(todayY) }
    var month by remember { mutableStateOf(todayM) }
    var day by remember { mutableStateOf(todayD) }
    var dlg by remember { mutableStateOf(0) }
    var stats by remember { mutableStateOf("") }
    var hijriMode by remember { mutableStateOf(false) }
    var ty by remember { mutableStateOf(todayY) }
    var tm by remember { mutableStateOf(todayM) }
    val tdim = Calendar.getInstance().apply { clear(); set(ty, tm - 1, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)

    val cal = Calendar.getInstance().apply { clear(); set(year, month - 1, 1) }
    val dim = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val first = cal.get(Calendar.DAY_OF_WEEK) - 1
    val shownDay = minOf(day, dim)

    val green = if (t.name == "Green") Color(0xFF3DF08F) else Color(0xFF0E7C4F)
    val greenText = if (t.name == "Green") Color(0xFF04281F) else Color.White
    val red = Color(0xFFC0303A)

    val fullName = (app.first + " " + app.last).trim()

    Column(
        Modifier
            .fillMaxSize()
            .background(t.bg)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        // Naam
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.line, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            BasicText(ot("name", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
            Spacer(Modifier.height(6.dp))
            BasicText(fullName, style = TextStyle(color = t.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
        }

        Spacer(Modifier.height(12.dp))

        // Teen barabar khane: Day, Month, Year
            OmrModeToggle(hijriMode, lang) { hijriMode = it }
        Spacer(Modifier.height(12.dp))
        if (hijriMode) OmrHijriSection(app, year, month, shownDay, { hijriMode = false }) { y, m, d -> year = y; month = m; day = d }
        if (!hijriMode) OmrDateBoxes(app, year, month, shownDay, dim, { day = it }, { month = it }, { year = it })
        if (false) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OmrPickBox(ot("day", lang), Modifier.weight(1f)) { dlg = 1 }
            OmrPickBox(ot("month", lang), Modifier.weight(1f)) { dlg = 2 }
            OmrPickBox(ot("year", lang), Modifier.weight(1f)) { dlg = 3 }
        }

        Spacer(Modifier.height(12.dp))

        // Calendar
         if (!hijriMode) Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.line, RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    MONTHS[lang][month - 1] + " " + year,
                    modifier = Modifier.weight(1f).padding(6.dp),
                    style = TextStyle(color = t.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                )
                val match = Calendar.getInstance().apply { clear(); set(year, month - 1, shownDay, 12, 0) }.time
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, t.accent, RoundedCornerShape(12.dp))
                        .clickable { hijriMode = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    BasicText(
                        "⇄ " + Hijri.urdu(match, app.hijriAdj),
                        style = TextStyle(color = t.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                }
                        }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                for (c in 0..6) {
                    Box(Modifier.weight(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                        BasicText(
                            WEEK[lang][c],
                            style = TextStyle(color = t.subText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
            val rows = (first + dim + 6) / 7
            for (r in 0 until rows) {
                Row(Modifier.fillMaxWidth()) {
                    for (c in 0..6) {
                        val d = r * 7 + c - first + 1
                        if (d in 1..dim) {
                           val sel = d == shownDay
                            val isT = (year == todayY && month == todayM && d == todayD)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) t.accent else Color.Transparent)
                                    .border(1.dp, t.line, RoundedCornerShape(10.dp))
                                    .clickable { day = d },
                                contentAlignment = Alignment.Center
                            ) {
                                BasicText(
                                    d.toString(),
                                    style = TextStyle(
                                        color = if (sel) t.onAccent else if (isT) t.accent else t.text,
                                        fontSize = 16.sp,
                                        fontWeight = if (sel || isT) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                        } else {
                            Spacer(Modifier.weight(1f).height(44.dp))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Monthly Namaz Record
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.line, RoundedCornerShape(16.dp))
                .padding(10.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    ot("record", lang),
                    modifier = Modifier.weight(1f),
                    style = TextStyle(color = t.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
                BasicText(
                    MONTHS[lang][tm - 1] + " " + ty,
                    style = TextStyle(color = t.subText, fontSize = 12.sp)
                )
            }
            Spacer(Modifier.height(8.dp))
           OmrStatsPick(app, ty, tm, { ty = it }, { tm = it })
            if (false) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                 OmrStatBox(ot("year_stats", lang), Modifier.weight(1f), { year -= 1; stats = "" }, { year += 1; stats = "" }) {
                    val p = String.format("%04d", year)
                    stats = ot("padhi", lang) + ": " + OmrData.count(p, 1) + "     " +
                            ot("nahi", lang) + ": " + OmrData.count(p, 2)
                }
                OmrStatBox(ot("month_stats", lang), Modifier.weight(1f), { if (month == 1) { month = 12; year -= 1 } else { month -= 1 }; stats = "" }, { if (month == 12) { month = 1; year += 1 } else { month += 1 }; stats = "" }) {
                    val p = String.format("%04d-%02d", year, month)
                    stats = ot("padhi", lang) + ": " + OmrData.count(p, 1) + "     " +
                            ot("nahi", lang) + ": " + OmrData.count(p, 2)
                }
            }
            if (stats.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                BasicText(stats, style = TextStyle(color = t.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.height(10.dp))

            // Header
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1.3f), contentAlignment = Alignment.Center) {
                    BasicText(ot("date", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                }
                LETTERS.forEach { l ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        BasicText(l, style = TextStyle(color = t.subText, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }

            for (d in 1..tdim) {
                val k = OmrData.key(ty, tm, d)
                val isToday = (ty == todayY && tm == todayM && d == todayD)
                val isSel = (ty == year && tm == month && d == shownDay)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) t.accent.copy(alpha = 0.15f) else Color.Transparent)
                        .border(if (isToday) 1.5.dp else 0.dp, if (isToday) t.accent else Color.Transparent, RoundedCornerShape(12.dp))
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1.3f), contentAlignment = Alignment.Center) {
                        BasicText(
                            String.format("%02d", d) + if (isToday) " ★" else "",
                            style = TextStyle(color = t.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                    for (i in 0..4) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            OmrDot(LETTERS[i], OmrData.get(k, i), green, greenText, red) {
                                OmrData.next(ctx, k, i)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Legend
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(t.bg)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OmrLegendDot(1, green, red)
                    Spacer(Modifier.width(6.dp))
                    BasicText(ot("padhi", lang), style = TextStyle(color = t.text, fontSize = 13.sp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OmrLegendDot(2, green, red)
                    Spacer(Modifier.width(6.dp))
                    BasicText(ot("nahi", lang), style = TextStyle(color = t.text, fontSize = 13.sp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OmrLegendDot(0, green, red)
                    Spacer(Modifier.width(6.dp))
                    BasicText(ot("pending", lang), style = TextStyle(color = t.text, fontSize = 13.sp))
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        BasicText(
            ot("dua", lang),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            style = TextStyle(color = t.subText, fontSize = 14.sp, textAlign = TextAlign.Center)
        )
        Spacer(Modifier.height(24.dp))
    }

    when (dlg) {
        1 -> OmrListDialog(
            ot("day", lang),
            (1..dim).map { it.toString() },
            { day = it + 1; dlg = 0 },
            { dlg = 0 }
        )
        2 -> OmrListDialog(
            ot("month", lang),
            MONTHS[lang],
            { month = it + 1; dlg = 0 },
            { dlg = 0 }
        )
        3 -> OmrListDialog(
            ot("year", lang),
            (2020..2040).map { it.toString() },
            { year = 2020 + it; dlg = 0 },
            { dlg = 0 }
        )
        4 -> Dialog(onDismissRequest = { dlg = 0 }) {
            Column(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, t.line, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                BasicText(ot("reset_q", lang), style = TextStyle(color = t.text, fontSize = 17.sp, fontWeight = FontWeight.Bold))
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OmrBtn(ot("no", lang), t.bg, t.text, Modifier.weight(1f)) { dlg = 0 }
                    OmrBtn(ot("yes", lang), red, Color.White, Modifier.weight(1f)) {
                        OmrData.reset(ctx)
                        stats = ""
                        dlg = 0
                    }
                }
            }
        }
    }
}
