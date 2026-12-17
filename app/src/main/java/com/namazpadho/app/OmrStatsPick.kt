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

private fun osp(k: String, lang: Int): String = tr("oc_$k", lang)

private fun ospm(lang: Int): List<String> = (1..12).map { tr("mon_$it", lang) }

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
        OspBox(if (mPicked) ospm(lang)[tm - 1] else osp("month_stats", lang), Modifier.weight(1f)) { dlg = 2 }
    }

    when (dlg) {
        1 -> OspList(
            osp("year_stats", lang),
            (1988..2056).map { it.toString() },
            { onYear(1988 + it); yPicked = true; dlg = 0 },
            { dlg = 0 }
        )
        2 -> OspList(
            osp("month_stats", lang),
            ospm(lang),
            { onMonth(it + 1); mPicked = true; dlg = 0 },
            { dlg = 0 }
        )
    }
}
