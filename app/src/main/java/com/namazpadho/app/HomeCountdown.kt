package com.namazpadho.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

// Laal hissa kahan se shuru hota hai
private const val RED_FROM = 0.76f
private val RED = Color(0xFFE53935)

@Composable
fun NextNamazCard(rows: List<PrayerRow>, lang: Int) {
    val th = LocalTheme.current
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    val ni = PrayerCalc.nextIndex(rows, now)
    val nextKey = if (ni >= 0) rows[ni].key else "fajr"
    val nextStart = if (ni >= 0) rows[ni].start else rows[4].end
    val lastIsha = remember(rows) { PrayerCalc.forDay(-1)[4].start }
    val fromKey = if (ni > 0) rows[ni - 1].key else rows[4].key
    val fromStart = when {
        ni > 0 -> rows[ni - 1].start
        ni == 0 -> lastIsha
        else -> rows[4].start
    }

    val secs = ((nextStart.time - now.time) / 1000L).coerceAtLeast(0)
    val left = String.format(Locale.ENGLISH, "%02dh %02dm %02ds", secs / 3600, secs / 60 % 60, secs % 60)
    val total = (nextStart.time - fromStart.time).coerceAtLeast(1L)
    val progress = ((now.time - fromStart.time).toFloat() / total).coerceIn(0f, 1f)

    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .border(1.5.dp, th.accent, RoundedCornerShape(26.dp))
    ) {
        Image(
            painter = painterResource(th.mosque),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.matchParentSize()
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(listOf(th.accent.copy(alpha = 0.88f), Color.Transparent))
            )
        )
        Column(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
                Text(L.t("next_prayer", lang), color = th.onAccent, fontSize = 13.sp)
                Text(L.t(nextKey, lang), color = th.onAccent, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(PrayerCalc.fmt(nextStart), color = th.onAccent, fontSize = 20.sp)
            }
            ArcArea(fromKey, nextKey, progress, left, lang)
        }
    }
}

// Har phone mein ek jaisa size
@Composable
private fun fixed(d: Dp) = with(LocalDensity.current) { d.toSp() }

@Composable
private fun ArcArea(fromKey: String, toKey: String, progress: Float, left: String, lang: Int) {
    val th = LocalTheme.current
    val turn = rememberInfiniteTransition(label = "glass").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2400
                0f at 0
                0f at 800
                180f at 1200
                180f at 2000
                360f at 2400
            }
        ),
        label = "turn"
    )
    BoxWithConstraints(Modifier.fillMaxWidth().height(130.dp)) {
        val big = if (maxWidth >= 340.dp) 24.dp else 21.dp
        ArcLine(progress, Modifier.matchParentSize())
        EndName(
            tr("hm_from", lang), fromKey, lang,
            Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 24.dp)
        )
        EndName(
            tr("hm_to", lang), toKey, lang,
            Modifier.align(Alignment.TopEnd).padding(end = 12.dp, top = 24.dp)
        )
        Row(
            Modifier.align(Alignment.TopCenter).padding(top = 76.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⏳", fontSize = fixed(big - 4.dp), modifier = Modifier.graphicsLayer { rotationZ = turn.value })
            Spacer(Modifier.width(6.dp))
            Text(
                left,
                color = th.text,
                fontSize = fixed(big),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                style = TextStyle(shadow = Shadow(th.bg, Offset.Zero, 14f))
            )
        }
    }
}

@Composable
private fun EndName(word: String, key: String, lang: Int, modifier: Modifier) {
    val th = LocalTheme.current
    val glow = TextStyle(shadow = Shadow(th.bg, Offset.Zero, 12f))
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(word, color = th.text.copy(alpha = 0.7f), fontSize = fixed(12.dp), maxLines = 1, style = glow)
        Text(
            L.t(key, lang),
            color = th.text,
            fontSize = fixed(16.dp),
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            style = glow
        )
    }
}

@Composable
private fun ArcLine(progress: Float, modifier: Modifier) {
    val th = LocalTheme.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier) {
        val side = 14.dp.toPx()
        val a = if (rtl) size.width - side else side
        val b = if (rtl) side else size.width - side
        val low = size.height - 16.dp.toPx()
        val peak = low - 70.dp.toPx()
        val top = 2 * peak - low
        fun point(t: Float) = Offset(
            a + (b - a) * t,
            (1 - t) * (1 - t) * low + 2 * (1 - t) * t * top + t * t * low
        )
        fun part(from: Float, to: Float, color: Color) {
            if (to <= from) return
            val path = Path().apply {
                val s = point(from)
                moveTo(s.x, s.y)
                for (i in 1..40) {
                    val p = point(from + (to - from) * i / 40f)
                    lineTo(p.x, p.y)
                }
            }
            drawPath(path, color, style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
        }
        val inRed = progress >= RED_FROM
        if (inRed) {
            part(0f, 1f, RED.copy(alpha = 0.35f))
            part(0f, progress, RED)
        } else {
            part(0f, RED_FROM, th.subText.copy(alpha = 0.45f))
            part(RED_FROM, 1f, RED)
            part(0f, progress, th.accent)
        }
        val knobColor = if (inRed) RED else th.accent
        val knob = point(progress)
        drawCircle(knobColor.copy(alpha = 0.3f), 10.dp.toPx(), knob)
        drawCircle(knobColor, 7.dp.toPx(), knob)
        drawCircle(Color.White, 3.dp.toPx(), knob)
    }
}
