package com.namazpadho.app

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

private val ODBT: Map<String, List<String>> = mapOf(
    "day" to listOf("Day", "दिन", "دن", "اليوم"),
    "month" to listOf("Month", "महीना", "مہینہ", "الشهر"),
    "year" to listOf("Year", "साल", "سال", "السنة")
)

private fun odb(k: String, lang: Int): String = ODBT[k]?.getOrNull(lang) ?: k

private val ODBM: List<List<String>> = listOf(
    listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
    listOf("جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
    listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
)

@Composable
private fun OdbChev(color: Color) {
    Canvas(Modifier.size(14.dp, 10.dp)) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(1f, 1f), Offset(w / 2, h - 1f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(color, Offset(w / 2, h - 1f), Offset(w - 1f, 1f), strokeWidth = 4f, cap = StrokeCap.Round)
    }
}

@Composable
private fun OdbBox(text: String, modifier: Modifier, onClick: () -> Unit) {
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
        OdbChev(t.accent)
    }
}

@Composable
private fun OdbList(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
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
fun OmrDateBoxes(
    app: AppState,
    year: Int,
    month: Int,
    day: Int,
    dim: Int,
    onDay: (Int) -> Unit,
    onMonth: (Int) -> Unit,
    onYear: (Int) -> Unit
) {
    val lang = app.lang
    var pk by remember { mutableStateOf(0) }
    var dlg by remember { mutableStateOf(0) }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OdbBox(if ((pk and 1) != 0) day.toString() else odb("day", lang), Modifier.weight(1f)) { dlg = 1 }
        OdbBox(if ((pk and 2) != 0) ODBM[lang][month - 1] else odb("month", lang), Modifier.weight(1f)) { dlg = 2 }
        OdbBox(if ((pk and 4) != 0) year.toString() else odb("year", lang), Modifier.weight(1f)) { dlg = 3 }
    }

    when (dlg) {
        1 -> OdbList(
            odb("day", lang),
            (1..dim).map { it.toString() },
            { onDay(it + 1); pk = pk or 1; dlg = 0 },
            { dlg = 0 }
        )
        2 -> OdbList(
            odb("month", lang),
            ODBM[lang],
            { onMonth(it + 1); pk = pk or 2; dlg = 0 },
            { dlg = 0 }
        )
        3 -> OdbList(
            odb("year", lang),
            (1988..2056).map { it.toString() },
            { onYear(1988 + it); pk = pk or 4; dlg = 0 },
            { dlg = 0 }
        )
    }
}
