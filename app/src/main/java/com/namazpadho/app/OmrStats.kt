package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Calendar

private val OST: Map<String, List<String>> = mapOf(
    "year_stats" to listOf("Year Stats", "साल के आँकड़े", "سال کے اعداد", "إحصاء السنة"),
    "month_stats" to listOf("Month Stats", "महीने के आँकड़े", "مہینے کے اعداد", "إحصاء الشهر"),
    "padhi" to listOf("Padhi", "पढ़ी", "پڑھی", "صليت"),
    "nahi" to listOf("Nahi padhi", "नहीं पढ़ी", "نہیں پڑھی", "لم أصلِّ")
)

private fun os(k: String, lang: Int): String = OST[k]?.getOrNull(lang) ?: k

private val OSM: List<List<String>> = listOf(
    listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
    listOf("جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
    listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
)

@Composable
fun OmrLegendDot(state: Int, green: Color, red: Color) {
    val t = LocalTheme.current
    val bg = when (state) {
        1 -> green
        2 -> red
        else -> Color.Transparent
    }
    var m = Modifier.size(16.dp).clip(CircleShape).background(bg)
    if (state == 0) m = m.border(1.5.dp, t.line, CircleShape)
    Box(m)
}

@Composable
private fun OsListDialog(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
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
fun OmrStatsRow(app: AppState) {
    val t = LocalTheme.current
    val lang = app.lang
    val now = remember { Calendar.getInstance() }
    var sy by remember { mutableStateOf(now.get(Calendar.YEAR)) }
    var sm by remember { mutableStateOf(now.get(Calendar.MONTH) + 1) }
    var dlg by remember { mutableStateOf(0) }

    val yp = String.format("%04d", sy)
    val mp = String.format("%04d-%02d", sy, sm)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmrStatBox(
            os("year_stats", lang) + "\n" + sy,
            Modifier.weight(1f),
            { sy -= 1 },
            { sy += 1 }
        ) { dlg = 1 }
        OmrStatBox(
            os("month_stats", lang) + "\n" + OSM[lang][sm - 1],
            Modifier.weight(1f),
            { if (sm == 1) { sm = 12; sy -= 1 } else sm -= 1 },
            { if (sm == 12) { sm = 1; sy += 1 } else sm += 1 }
        ) { dlg = 2 }
    }

    Spacer(Modifier.height(8.dp))
    BasicText(
        sy.toString() + ":   " + os("padhi", lang) + " " + OmrData.count(yp, 1) +
                "    " + os("nahi", lang) + " " + OmrData.count(yp, 2),
        style = TextStyle(color = t.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    )
    Spacer(Modifier.height(4.dp))
    BasicText(
        OSM[lang][sm - 1] + " " + sy + ":   " + os("padhi", lang) + " " + OmrData.count(mp, 1) +
                "    " + os("nahi", lang) + " " + OmrData.count(mp, 2),
        style = TextStyle(color = t.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    )

    when (dlg) {
        1 -> OsListDialog(
            os("year_stats", lang),
            (1988..2056).map { it.toString() },
            { sy = 1988 + it; dlg = 0 },
            { dlg = 0 }
        )
        2 -> OsListDialog(
            os("month_stats", lang),
            OSM[lang],
            { sm = it + 1; dlg = 0 },
            { dlg = 0 }
        )
    }
}
