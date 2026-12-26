package com.namazpadho.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val icons = mapOf(
    "fajr" to "🌅", "zohr" to "☀️", "zuhr" to "☀️", "dhuhr" to "☀️",
    "asr" to "🌤️", "maghrib" to "🌇", "isha" to "🌙"
)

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
            Spacer(Modifier.height(40.dp))
            TimePatti(fromKey, nextKey, progress, left, lang)
        }
    }
}

@Composable
private fun TimePatti(fromKey: String, toKey: String, progress: Float, left: String, lang: Int) {
    val th = LocalTheme.current
    val shape = GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val c = h * 0.32f
        val d = c * 0.4f
        moveTo(c, 0f)
        lineTo(w - c, 0f)
        quadraticBezierTo(w - d, 0f, w - d, h * 0.25f)
        quadraticBezierTo(w - d, h * 0.45f, w, h * 0.5f)
        quadraticBezierTo(w - d, h * 0.55f, w - d, h * 0.75f)
        quadraticBezierTo(w - d, h, w - c, h)
        lineTo(c, h)
        quadraticBezierTo(d, h, d, h * 0.75f)
        quadraticBezierTo(d, h * 0.55f, 0f, h * 0.5f)
        quadraticBezierTo(d, h * 0.45f, d, h * 0.25f)
        quadraticBezierTo(d, 0f, c, 0f)
        close()
    }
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
    BoxWithConstraints(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp)) {
        val wide = maxWidth >= 330.dp
        Row(
            Modifier.fillMaxWidth()
                .height(78.dp)
                .clip(shape)
                .background(th.bar.copy(alpha = 0.65f))
                .border(1.5.dp, th.accent, shape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (wide) {
                Text(icons[fromKey] ?: "🕌", fontSize = 20.sp)
                Spacer(Modifier.width(5.dp))
            }
            EndLabel(tr("hm_from", lang), fromKey, lang)
            Spacer(Modifier.width(6.dp))
            Box(Modifier.width(1.dp).height(38.dp).background(th.line))
            Column(
                Modifier.weight(1f).fillMaxHeight().padding(start = 4.dp, end = 4.dp, top = 7.dp, bottom = 1.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⏳", fontSize = 12.sp, modifier = Modifier.graphicsLayer { rotationZ = turn.value })
                    Spacer(Modifier.width(4.dp))
                    Text(left, color = th.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                ProgressLine(progress, Modifier.fillMaxWidth().weight(1f))
            }
            Box(Modifier.width(1.dp).height(38.dp).background(th.line))
            Spacer(Modifier.width(6.dp))
            EndLabel(tr("hm_to", lang), toKey, lang)
            if (wide) {
                Spacer(Modifier.width(5.dp))
                Text(icons[toKey] ?: "🕌", fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun EndLabel(word: String, key: String, lang: Int) {
    val th = LocalTheme.current
    Column {
        Text(word, color = th.subText, fontSize = 11.sp, maxLines = 1)
        Text(L.t(key, lang), color = th.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun ProgressLine(progress: Float, modifier: Modifier) {
    val th = LocalTheme.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier) {
        val r = 6.dp.toPx()
        val a = if (rtl) size.width - r else r
        val b = if (rtl) r else size.width - r
        val low = size.height - 7.dp.toPx()
        val peak = 11.dp.toPx()
        val top = 2 * peak - low
        fun point(t: Float) = Offset(
            a + (b - a) * t,
            (1 - t) * (1 - t) * low + 2 * (1 - t) * t * top + t * t * low
        )
        fun curve(end: Float, color: Color) {
            for (i in 0 until 40) {
                drawLine(color, point(end * i / 40f), point(end * (i + 1) / 40f), 5.dp.toPx(), StrokeCap.Round)
            }
        }
        curve(1f, th.subText.copy(alpha = 0.35f))
        curve(progress, th.accent)
        val p = point(progress)
        drawCircle(th.accent.copy(alpha = 0.3f), r * 1.5f, p)
        drawCircle(th.accent, r, p)
        drawCircle(Color.White, r * 0.45f, p)
    }
}
