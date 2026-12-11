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

private val OSPT: Map<String, List<String>> = mapOf(
    "year_stats" to listOf("Year Stats", "साल के आँकड़े", "سال کے اعداد", "إحصاء السنة"),
    "month_stats" to listOf("Month Stats", "महीने के आँकड़े", "مہینے کے اعداد", "إحصاء الشهر")
)

private fun osp(k: String, lang: Int): String = OSPT[k]?.getOrNull(lang) ?: k

private val OSPM: List<List<String>> = listOf(
    listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
    listOf("جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
    listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
)

@Composable
private fun OspChev(color: Color) {
    Canvas(Modifier.size(14.dp, 10.dp)) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(1f, 1f), Offset(w / 2, h - 1f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(color, Offset(w / 2, h - 1f), Offset(w - 1f, 1f), strokeWidth = 4f, cap = StrokeCap.Round)
    }
}

@Composable
private fun OspBox(text: String, modifier: Modifier, onClick: () -> Unit) {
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
        OspChev(t.accent)
    }
}

@Composable
private fun OspList(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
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
fun OmrStatsPick(app: AppState, ty: Int, tm: Int, onYear: (Int) -> Unit, onMonth: (Int) -> Unit) {
    val lang = app.lang
    var yPicked by remember { mutableStateOf(false) }
    var mPicked by remember { mutableStateOf(false) }
    var dlg by remember { mutableStateOf(0) }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OspBox(if (yPicked) ty.toString() else osp("year_stats", lang), Modifier.weight(1f)) { dlg = 1 }
        OspBox(if (mPicked) OSPM[lang][tm - 1] else osp("month_stats", lang), Modifier.weight(1f)) { dlg = 2 }
    }

    when (dlg) {
        1 -> OspList(
            osp("year_stats", lang),
            (2088..2056).map { it.toString() },
            { onYear(1988 + it); yPicked = true; dlg = 0 },
            { dlg = 0 }
        )
        2 -> OspList(
            osp("month_stats", lang),
            OSPM[lang],
            { onMonth(it + 1); mPicked = true; dlg = 0 },
            { dlg = 0 }
        )
    }
}
