package com.namazpadho.app

import android.icu.util.IslamicCalendar
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import android.icu.util.Calendar as IC
import java.util.Calendar as JC

private val OHT: Map<String, List<String>> = mapOf(
    "english" to listOf("English", "English", "English", "English"),
    "hijri" to listOf("Urdu / Hijri", "उर्दू / हिजरी", "اردو / ہجری", "أردو / هجري"),
    "day" to listOf("Day", "दिन", "دن", "اليوم"),
    "month" to listOf("Month", "महीना", "مہینہ", "الشهر"),
    "year" to listOf("Year", "साल", "سال", "السنة")
)

private fun oh(k: String, lang: Int): String = OHT[k]?.getOrNull(lang) ?: k

private val OHM = listOf(
    "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
    "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
    "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
)

private val OHW: List<List<String>> = listOf(
    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
    listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि"),
    listOf("اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"),
    listOf("أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
)

private fun ud(n: Int): String {
    val d = "۰۱۲۳۴۵۶۷۸۹"
    return n.toString().map { d[it - '0'] }.joinToString("")
}

private fun newIslamic(): IslamicCalendar {
    val c = IslamicCalendar()
    c.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
    return c
}

// English tareekh -> Hijri (saal, mahina 1-12, din)
private fun hFromG(y: Int, m: Int, d: Int, adj: Int): IntArray {
    val g = JC.getInstance().apply { clear(); set(y, m - 1, d, 12, 0, 0) }
    val c = newIslamic()
    c.timeInMillis = g.timeInMillis + adj * 86400000L
    return intArrayOf(c.get(IC.YEAR), c.get(IC.MONTH) + 1, c.get(IC.DAY_OF_MONTH))
}

// Hijri tareekh -> English (saal, mahina 1-12, din)
private fun gFromH(hy: Int, hm: Int, hd: Int, adj: Int): IntArray {
    val c = newIslamic()
    c.clear()
    c.set(IC.YEAR, hy)
    c.set(IC.MONTH, hm - 1)
    c.set(IC.DAY_OF_MONTH, hd)
    c.set(IC.HOUR_OF_DAY, 12)
    val ms = c.timeInMillis - adj * 86400000L
    val g = JC.getInstance().apply { timeInMillis = ms }
    return intArrayOf(g.get(JC.YEAR), g.get(JC.MONTH) + 1, g.get(JC.DAY_OF_MONTH))
}

private fun hDays(hy: Int, hm: Int): Int {
    val c = newIslamic()
    c.clear()
    c.set(IC.YEAR, hy)
    c.set(IC.MONTH, hm - 1)
    c.set(IC.DAY_OF_MONTH, 1)
    return c.getActualMaximum(IC.DAY_OF_MONTH)
}

@Composable
private fun OhChev(color: Color) {
    Canvas(Modifier.size(14.dp, 10.dp)) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(1f, 1f), Offset(w / 2, h - 1f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(color, Offset(w / 2, h - 1f), Offset(w - 1f, 1f), strokeWidth = 4f, cap = StrokeCap.Round)
    }
}

@Composable
private fun OhPickBox(text: String, modifier: Modifier, onClick: () -> Unit) {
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
        OhChev(t.accent)
    }
}

@Composable
private fun OhListDialog(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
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
private fun OhToggleBtn(text: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (on) t.accent else t.card)
            .border(1.dp, if (on) t.accent else t.line, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text,
            style = TextStyle(
                color = if (on) t.onAccent else t.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun OmrModeToggle(hijri: Boolean, lang: Int, onSet: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OhToggleBtn(oh("english", lang), !hijri, Modifier.weight(1f)) { onSet(false) }
        OhToggleBtn(oh("hijri", lang), hijri, Modifier.weight(1f)) { onSet(true) }
    }
}

@Composable
fun OmrHijriSection(app: AppState, selY: Int, selM: Int, selD: Int, onEnglish: () -> Unit, onPick: (Int, Int, Int) -> Unit) {
    val t = LocalTheme.current
    val lang = app.lang
    val adj = app.hijriAdj

    val sel = remember(selY, selM, selD, adj) { hFromG(selY, selM, selD, adj) }
    var hy by remember(selY, selM, selD, adj) { mutableStateOf(sel[0]) }
    var hm by remember(selY, selM, selD, adj) { mutableStateOf(sel[1]) }
    var dlg by remember { mutableStateOf(0) }
    var pk by remember { mutableStateOf(0) }

    val td = JC.getInstance()
    val th = hFromG(td.get(JC.YEAR), td.get(JC.MONTH) + 1, td.get(JC.DAY_OF_MONTH), adj)

    val dim = hDays(hy, hm)
    val g1 = gFromH(hy, hm, 1, adj)
    val first = JC.getInstance().apply { clear(); set(g1[0], g1[1] - 1, g1[2]) }.get(JC.DAY_OF_WEEK) - 1

    // Teen barabar khane: Day, Month, Year
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OhPickBox(if ((pk and 1) != 0) ud(sel[2]) else oh("day", lang), Modifier.weight(1f)) { dlg = 1 }
      OhPickBox(if ((pk and 2) != 0) OHM[hm - 1] else oh("month", lang), Modifier.weight(1f)) { dlg = 2 }
      OhPickBox(if ((pk and 4) != 0) ud(hy) else oh("year", lang), Modifier.weight(1f)) { dlg = 3 }
    }

    Spacer(Modifier.height(12.dp))

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(t.card)
            .border(1.dp, t.line, RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val match = JC.getInstance().apply { clear(); set(selY, selM - 1, selD, 12, 0) }.time
                Box(
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, t.accent, RoundedCornerShape(12.dp))
                        .clickable { onEnglish() }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    BasicText(
                        "⇄ " + java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.ENGLISH).format(match),
                        style = TextStyle(color = t.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                }
                BasicText(
                    "\u200F" + OHM[hm - 1] + " " + ud(hy),
                    modifier = Modifier.weight(1f).padding(6.dp),
                    style = TextStyle(color = t.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Right)
                )
            }
                }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            for (c in 0..6) {
                Box(Modifier.weight(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                    BasicText(
                        OHW[lang][c],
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
                        val isSel = sel[0] == hy && sel[1] == hm && sel[2] == d
                        val isT = th[0] == hy && th[1] == hm && th[2] == d
                        Box(
                            Modifier
                                .weight(1f)
                                .height(44.dp)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) t.accent else Color.Transparent)
                                .border(1.dp, t.line, RoundedCornerShape(10.dp))
                                .clickable {
                                    val g = gFromH(hy, hm, d, adj)
                                    onPick(g[0], g[1], g[2])
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            BasicText(
                                ud(d),
                                style = TextStyle(
                                    color = if (isSel) t.onAccent else if (isT) t.accent else t.text,
                                    fontSize = 17.sp,
                                    fontWeight = if (isSel || isT) FontWeight.Bold else FontWeight.Normal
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

    when (dlg) {
        1 -> OhListDialog(
            oh("day", lang),
            (1..dim).map { ud(it) },
            { i ->
              val g = gFromH(hy, hm, i + 1, adj)
                pk = pk or 1
                dlg = 0
                onPick(g[0], g[1], g[2])
            },
            { dlg = 0 }
        )
        2 -> OhListDialog(oh("month", lang), OHM, { hm = it + 1; pk = pk or 2; dlg = 0 }, { dlg = 0 })
        3 -> OhListDialog(
            oh("year", lang),
            (1440..1470).map { ud(it) },
            { hy = 1440 + it; pk = pk or 4; dlg = 0 },
            { dlg = 0 }
        )
    }
}
