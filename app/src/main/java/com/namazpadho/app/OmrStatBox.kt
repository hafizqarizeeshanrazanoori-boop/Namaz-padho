package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun SideChev(left: Boolean, color: Color) {
    Canvas(Modifier.size(10.dp, 14.dp)) {
        val w = size.width
        val h = size.height
        if (left) {
            drawLine(color, Offset(w - 1f, 1f), Offset(1f, h / 2), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(color, Offset(1f, h / 2), Offset(w - 1f, h - 1f), strokeWidth = 4f, cap = StrokeCap.Round)
        } else {
            drawLine(color, Offset(1f, 1f), Offset(w - 1f, h / 2), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(color, Offset(w - 1f, h / 2), Offset(1f, h - 1f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun OmrStatBox(
    text: String,
    modifier: Modifier,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTap: () -> Unit
) {
    val t = LocalTheme.current
    Row(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(t.bg)
            .border(1.dp, t.line, RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.clickable { onPrev() }.padding(horizontal = 10.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) { SideChev(true, t.accent) }
        Box(
            Modifier.weight(1f).clickable { onTap() }.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text,
                style = TextStyle(color = t.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            )
        }
        Box(
            Modifier.clickable { onNext() }.padding(horizontal = 10.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) { SideChev(false, t.accent) }
    }
}
