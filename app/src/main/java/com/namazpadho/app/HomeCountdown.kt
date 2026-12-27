package com.namazpadho.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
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

    // Photo saaf rahe, sirf aksharon ke peeche chhaya
    val shade = if (th.onAccent.luminance() > 0.5f) Color.Black else Color.White
    val soft = TextStyle(shadow = Shadow(shade.copy(alpha = 0.7f), Offset(0f, 2f), 12f))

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
        Column(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
                Text(L.t("next_prayer", lang), color = th.onAccent, fontSize = 13.sp, style = soft)
                Text(L.t(nextKey, lang), color = th.onAccent, fontSize = 30.sp, fontWeight = FontWeight.Bold, style = soft)
                Text(PrayerCalc.fmt(nextStart), color = th.onAccent, fontSize = 20.sp, style = soft)
            }
            PipeArea(fromKey, nextKey, progress, left, lang)
        }
    }
}

// Har phone mein ek jaisa size
@Composable
private fun fixed(d: Dp) = with(LocalDensity.current) { d.toSp() }

@Composable
private fun PipeArea(fromKey: String, toKey: String, progress: Float, left: String, lang: Int) {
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
        val big = if (maxWidth >= 360.dp) 23.dp else if (maxWidth >= 300.dp) 21.dp else 18.dp
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 12.dp)) {
            Box(Modifier.fillMaxWidth()) {
                EndName(fromKey, lang, Modifier.align(Alignment.BottomStart))
                EndName(toKey, lang, Modifier.align(Alignment.BottomEnd))
                Row(Modifier.align(Alignment.BottomCenter), verticalAlignment = Alignment.CenterVertically) {
                    Text("⏳", fontSize = fixed(big - 5.dp), modifier = Modifier.graphicsLayer { rotationZ = turn.value })
                    Spacer(Modifier.width(4.dp))
                    Text(
                        left,
                        color = th.text,
                        fontSize = fixed(big),
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(shadow = Shadow(th.bg, Offset.Zero, 18f))
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Pipe(progress, Modifier.fillMaxWidth().height(22.dp))
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun EndName(key: String, lang: Int, modifier: Modifier) {
    val th = LocalTheme.current
    Text(
        L.t(key, lang),
        modifier = modifier,
        color = th.text,
        fontSize = fixed(15.dp),
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        softWrap = false,
        style = TextStyle(shadow = Shadow(th.bg, Offset.Zero, 16f))
    )
}

@Composable
private fun Pipe(progress: Float, modifier: Modifier) {
    val th = LocalTheme.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val wave = rememberInfiniteTransition(label = "wave").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "move"
    )
    Canvas(modifier) {
        val gap = 3.dp.toPx()
        val w = size.width - 2 * gap
        val h = size.height - 2 * gap
        val round = CornerRadius(size.height / 2)
        val inner = Path().apply {
            addRoundRect(RoundRect(gap, gap, gap + w, gap + h, CornerRadius(h / 2)))
        }
        // Urdu / Arabic mein pipe daayein se bhare
        scale(scaleX = if (rtl) -1f else 1f, scaleY = 1f) {
            drawRoundRect(Color.White.copy(alpha = 0.85f), cornerRadius = round)
            drawRoundRect(th.subText.copy(alpha = 0.6f), cornerRadius = round, style = Stroke(1.5.dp.toPx()))
            clipPath(inner) {
                val inRed = progress >= RED_FROM
                val fill = w * progress
                if (!inRed) {
                    drawRect(RED, Offset(gap + w * RED_FROM, gap), Size(w * (1 - RED_FROM), h))
                }
                drawRect(if (inRed) RED else th.accent, Offset(gap, gap), Size(fill, h))
                clipRect(left = gap, right = gap + fill) {
                    val band = 70.dp.toPx()
                    val t = wave.value
                    val x = gap - band + (fill + band) * t
                    val glow = 0.6f * (1f - t * t * 0.7f)
                    drawRect(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = glow), Color.Transparent),
                            startX = x,
                            endX = x + band
                        ),
                        Offset(x, gap),
                        Size(band, h)
                    )
                }
            }
        }
    }
}
