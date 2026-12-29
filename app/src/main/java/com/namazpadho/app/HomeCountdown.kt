package com.namazpadho.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

// Laal hissa kahan se shuru hota hai
private const val RED_FROM = 0.76f
private val RED = Color(0xFFE53935)

// Sirf pipe ke kono wale naam ke liye
private val WHITE_TEXT = TextStyle(
    shadow = Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 1.5f), 10f)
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

    val fajrEnd = rows[0].end
    val fajrOn = now.time >= rows[0].start.time && now.time < fajrEnd.time
    val gapOn = now.time >= fajrEnd.time && now.time < rows[1].start.time
    val target = if (fajrOn) fajrEnd else nextStart

    val secs = ((target.time - now.time) / 1000L).coerceAtLeast(0)
    val total = (target.time - fromStart.time).coerceAtLeast(1L)
    // Fajr khatam hone ke baad Zohr tak pipe khaali
    val progress = if (gapOn) 0f else ((now.time - fromStart.time).toFloat() / total).coerceIn(0f, 1f)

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
                OutlineText(if (fajrOn) endWord(L.t("fajr", lang)) else L.t("next_prayer", lang), 13.sp)
                OutlineText(L.t(if (fajrOn) "fajr" else nextKey, lang), 30.sp, FontWeight.Bold)
                OutlineText(PrayerCalc.fmt(target), 19.sp)
                CountDown(secs)
            }
            PipeArea(fromKey, if (fajrOn) "fajr" else nextKey, progress, lang)
        }
    }
}

// Har phone mein ek jaisa size
@Composable
private fun fixed(d: Dp) = with(LocalDensity.current) { d.toSp() }

// Safed akshar, patli kaali kinari, bina shadow
@Composable
private fun OutlineText(
    text: String,
    size: TextUnit,
    weight: FontWeight = FontWeight.Normal,
    edge: Dp = 2.5.dp,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    val line = with(LocalDensity.current) { edge.toPx() }
    Box {
        Text(
            text,
            color = Color.Black,
            fontSize = size,
            fontWeight = weight,
            lineHeight = lineHeight,
            maxLines = 1,
            softWrap = false,
            style = LocalTextStyle.current.merge(
                TextStyle(drawStyle = Stroke(width = line, join = StrokeJoin.Round))
            )
        )
        Text(
            text,
            color = Color.White,
            fontSize = size,
            fontWeight = weight,
            lineHeight = lineHeight,
            maxLines = 1,
            softWrap = false
        )
    }
}

// Ghante, minute ya second, neeche uska naam
@Composable
private fun TimeBox(value: Long, label: String) {
    Column(Modifier.width(29.4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        OutlineText(
            String.format(Locale.ENGLISH, "%02d", value),
            fixed(17.85.dp), FontWeight.ExtraBold, 2.dp, fixed(21.dp)
        )
        OutlineText(label, fixed(6.1.dp), FontWeight.Bold, 1.2.dp, fixed(7.35.dp))
    }
}

@Composable
private fun Colon() {
    OutlineText(":", fixed(15.75.dp), FontWeight.ExtraBold, 2.dp, fixed(21.dp))
}

@Composable
private fun CountDown(secs: Long) {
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
    // Har bhasha mein ghante pehle, ghadi aakhir mein
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
            TimeBox(secs / 3600, "HOURS")
            Colon()
            TimeBox(secs / 60 % 60, "MINUTES")
            Colon()
            TimeBox(secs % 60, "SECONDS")
            Spacer(Modifier.width(3.dp))
            Text(
                "⏳",
                fontSize = fixed(13.65.dp),
                modifier = Modifier.padding(top = 3.5.dp).graphicsLayer { rotationZ = turn.value }
            )
        }
    }
}

@Composable
private fun PipeArea(fromKey: String, toKey: String, progress: Float, lang: Int) {
    Box(Modifier.fillMaxWidth().height(100.dp)) {
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 12.dp)) {
            Box(Modifier.fillMaxWidth()) {
                EndName(fromKey, lang, Modifier.align(Alignment.BottomStart))
                EndName(toKey, lang, Modifier.align(Alignment.BottomEnd))
            }
            Spacer(Modifier.height(5.dp))
            Pipe(progress, Modifier.fillMaxWidth().height(18.dp))
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun EndName(key: String, lang: Int, modifier: Modifier) {
    Text(
        L.t(key, lang),
        modifier = modifier,
        color = Color.White,
        fontSize = fixed(15.dp),
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        softWrap = false,
        style = WHITE_TEXT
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
        val gap = 2.5.dp.toPx()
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
                    // Halka laal sirf nishaan ke liye
                    drawRect(RED.copy(alpha = 0.35f), Offset(gap + w * RED_FROM, gap), Size(w * (1 - RED_FROM), h))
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

// "Aakhri waqt" har bhasha ki lipi ke hisaab se
private fun endWord(name: String): String = when (name.firstOrNull()?.code ?: 0) {
    in 0x0600..0x06FF -> "آخر وقت"
    in 0x0900..0x097F -> "समाप्त"
    in 0x0A80..0x0AFF -> "સમાપ્ત"
    in 0x0C00..0x0C7F -> "ముగింపు"
    in 0x0C80..0x0CFF -> "ಮುಕ್ತಾಯ"
    else -> "Ends"
}
