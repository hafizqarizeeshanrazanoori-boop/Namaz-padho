package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Calendar

// lang: 0 English, 1 Hindi, 2 Urdu, 3 Arabic, 4 Marathi, 5 Telugu, 6 Kannada, 7 Gujarati
// Sare anuvaad StringsMore.kt me hain (id_ se shuru hone wali chaabiyan)

private fun idt(k: String, lang: Int): String = tr("id_" + k, lang)

private val CATS: List<List<String>> =
    (1..7).map { i -> (0..7).map { l -> tr("id_cat$i", l) } }

private val HUKM: List<List<String>> =
    (1..7).map { i -> (0..7).map { l -> tr("id_hukm$i", l) } }

// Mahino ke naam Android khud sahi bhasha me deta hai
private val IDM: List<List<String>> =
    listOf("en", "hi", "ur", "ar", "mr", "te", "kn", "gu").map { tag ->
        java.text.DateFormatSymbols.getInstance(java.util.Locale.forLanguageTag(tag)).months.take(12)
    }

@Composable
private fun IdBox(text: String, modifier: Modifier, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, t.line, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        BasicText(text + "  ▾", style = TextStyle(color = t.text, fontSize = 15.sp))
    }
}

@Composable
private fun IdListDialog(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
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
                        BasicText(s, style = TextStyle(color = t.text, fontSize = 16.sp))
                    }
                }
            }
        }
    }
}

@Composable
fun IddatCard(app: AppState) {
    val t = LocalTheme.current
    val lang = app.lang
    val now = remember { Calendar.getInstance() }

    var cat by remember { mutableStateOf(0) }
    var year by remember { mutableStateOf(now.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(now.get(Calendar.MONTH) + 1) }
    var day by remember { mutableStateOf(now.get(Calendar.DAY_OF_MONTH)) }
    var lunar by remember { mutableStateOf(false) }
    var dlg by remember { mutableStateOf(0) }

    val first = Calendar.getInstance().apply { clear(); set(year, month - 1, 1) }
    val dim = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val shownDay = minOf(day, dim)

    val dated = cat == 0 || cat == 3

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(t.card)
            .border(1.dp, t.line, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        BasicText(idt("title", lang), style = TextStyle(color = t.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
        Spacer(Modifier.height(12.dp))

        BasicText(idt("cat", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
        Spacer(Modifier.height(6.dp))
        IdBox(CATS[cat][lang], Modifier.fillMaxWidth()) { dlg = 1 }

        if (dated) {
            Spacer(Modifier.height(14.dp))
            BasicText(idt("date", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IdBox(shownDay.toString(), Modifier.weight(1f)) { dlg = 2 }
                IdBox(IDM[lang][month - 1], Modifier.weight(1.6f)) { dlg = 3 }
                IdBox(year.toString(), Modifier.weight(1.2f)) { dlg = 4 }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.clickable { lunar = !lunar },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (lunar) t.accent else Color.Transparent)
                        .border(1.dp, t.accent, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (lunar) BasicText("✓", style = TextStyle(color = t.onAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.width(8.dp))
                BasicText(idt("lunar", lang), style = TextStyle(color = t.text, fontSize = 14.sp))
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, t.line, RoundedCornerShape(10.dp))
        ) {
            Box(Modifier.width(5.dp).height(IntrinsicSize.Max).fillMaxHeight().background(t.accent))
            Column(Modifier.padding(12.dp)) {
                BasicText(HUKM[cat][lang], style = TextStyle(color = t.text, fontSize = 15.sp, lineHeight = 22.sp))

                if (dated) {
                    Spacer(Modifier.height(8.dp))
                    if (lunar) {
                        BasicText(
                            idt(if (cat == 0) "lunar4" else "lunar3", lang),
                            style = TextStyle(color = t.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        )
                    } else {
                        val start = Calendar.getInstance().apply { clear(); set(year, month - 1, shownDay) }
                        val end = start.clone() as Calendar
                        if (cat == 0) {
                            end.add(Calendar.DAY_OF_YEAR, 129)
                        } else {
                            end.add(Calendar.MONTH, 3)
                            end.add(Calendar.DAY_OF_YEAR, -1)
                        }
                        val td = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        val left = ((end.timeInMillis - td.timeInMillis) / 86400000L).toInt()
                        val endTxt = end.get(Calendar.DAY_OF_MONTH).toString() + " " +
                                IDM[lang][end.get(Calendar.MONTH)] + " " + end.get(Calendar.YEAR)
                        BasicText(
                            idt("end_on", lang) + ": " + endTxt,
                            style = TextStyle(color = t.accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(4.dp))
                        BasicText(
                            if (left >= 0) left.toString() + " " + idt("left", lang) else idt("done", lang),
                            style = TextStyle(color = t.text, fontSize = 14.sp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                BasicText(idt("ask", lang), style = TextStyle(color = t.subText, fontSize = 12.sp))
            }
        }
    }

    when (dlg) {
        1 -> IdListDialog(idt("cat", lang), CATS.map { it[lang] }, { cat = it; dlg = 0 }, { dlg = 0 })
        2 -> IdListDialog(idt("day", lang), (1..dim).map { it.toString() }, { day = it + 1; dlg = 0 }, { dlg = 0 })
        3 -> IdListDialog(idt("month", lang), IDM[lang], { month = it + 1; dlg = 0 }, { dlg = 0 })
        4 -> IdListDialog(idt("year", lang), (2000..2040).map { it.toString() }, { year = 2000 + it; dlg = 0 }, { dlg = 0 })
    }
}
