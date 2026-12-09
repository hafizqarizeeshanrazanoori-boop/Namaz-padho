package com.namazpadho.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

fun speakText(lang: Int, name: String, s: String, e: String): String = when (lang) {
    1 -> "आज $name का वक़्त $s से $e तक है"
    2 -> "آج $name کا وقت $s سے $e تک ہے"
    3 -> "وقت $name اليوم من $s إلى $e"
    else -> "Today's $name time is from $s to $e"
}

@Composable
fun PlayIcon(color: Color, dim: Dp = 18.dp) {
    Canvas(Modifier.size(dim)) {
        val p = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.1f)
            lineTo(size.width * 0.92f, size.height * 0.5f)
            lineTo(size.width * 0.2f, size.height * 0.9f)
            close()
        }
        drawPath(p, color)
        drawPath(p, color, style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun HomeContent(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val speaker = remember { Speaker(ctx) }
    DisposableEffect(Unit) { onDispose { speaker.stop() } }
    var now by remember { mutableStateOf(Date()) }
    var detail by remember { mutableStateOf(-1) }
    var showHijri by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(20000)
            now = Date()
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            showHijri = !showHijri
        }
    }
    val rows = remember(now.time / 3600000L, app.city, app.hanafi, app.method) {
        PrayerCalc.today()
    }
    val ni = PrayerCalc.nextIndex(rows, now)
    val nextKey = if (ni >= 0) rows[ni].key else "fajr"
    val nextStart = if (ni >= 0) rows[ni].start else rows[4].end
    val mins = ((nextStart.time - now.time) / 60000L).coerceAtLeast(0)
    val left = (mins / 60).toString() + "h " + (mins % 60).toString() + "m"
    val curIdx = rows.indexOfFirst { !now.before(it.start) && now.before(it.end) }
    val hi = if (curIdx >= 0) curIdx else if (ni >= 0) ni else 0
    val dateEn = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(now)
    val dateUr = Hijri.urdu(now, app.hijriAdj)
    val emoji = listOf("🌅", "☀️", "🌤️", "🌇", "🌙")
    val dark = th.bg.luminance() < 0.5f
    val startC = if (dark) Color(0xFF5BE3A0) else Color(0xFF168A57)
    val endC = if (dark) Color(0xFFFFB259) else Color(0xFFD9730D)
    val otherTitle = listOf("Other Time", "अन्य समय", "دوسرے اوقات", "أوقات أخرى")[lang]
    val sunrise = rows[0].end.time
    val zawalStart = rows[1].start.time - 10 * 60000L
    val others = listOf(
        Triple("🌌", listOf("Sehri", "सहरी", "سحری", "السحور"),
            Pair<Date?, Date?>(null, rows[0].start)),
        Triple("🌄", listOf("Ishraq", "इशराक़", "اشراق", "الإشراق"),
            Pair<Date?, Date?>(Date(sunrise + 15 * 60000L), Date(sunrise + 60 * 60000L))),
        Triple("🌞", listOf("Chasht", "चाश्त", "چاشت", "الضحى"),
            Pair<Date?, Date?>(Date(sunrise + 60 * 60000L), Date(zawalStart))),
        Triple("🕛", listOf("Zawal", "ज़वाल", "زوال", "الزوال"),
            Pair<Date?, Date?>(Date(zawalStart), rows[1].start)),
        Triple("🌆", listOf("Iftari", "इफ़्तारी", "افطاری", "الإفطار"),
            Pair<Date?, Date?>(null, rows[3].start))
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Box(
            Modifier.fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            Image(
                painter = painterResource(th.mosque),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.horizontalGradient(
                        listOf(th.accent.copy(alpha = 0.88f), Color.Transparent)
                    )
                )
            )
            Column(Modifier.padding(20.dp)) {
                Text(
                    L.t("next_prayer", lang),
                    color = th.onAccent.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
                Text(
                    L.t(nextKey, lang),
                    color = th.onAccent,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(PrayerCalc.fmt(nextStart), color = th.onAccent, fontSize = 20.sp)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        left + " " + L.t("time_left", lang),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                L.t("todays_timetable", lang),
                color = th.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Crossfade(targetState = showHijri, animationSpec = tween(600), label = "date") { h ->
                Text(
                    if (h) dateUr else dateEn,
                    color = th.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text("📍 " + app.city, color = th.subText, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Spacer(Modifier.width(30.dp))
            Text(
                L.t("name", lang), color = th.subText, fontSize = 13.sp,
                modifier = Modifier.weight(1.15f)
            )
            Text(
                L.t("start", lang), color = startC, fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
            Text(
                L.t("end", lang), color = endC, fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(66.dp))
        }
        rows.forEachIndexed { i, r ->
            val on = i == hi
            val fg = if (on) th.onAccent else th.text
            Row(
                Modifier.fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (on) th.accent else th.card)
                    .border(1.dp, th.line, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(emoji[i], fontSize = 20.sp, modifier = Modifier.width(30.dp))
                Text(
                    L.t(r.key, lang), color = fg, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.15f)
                )
                Text(
                    PrayerCalc.fmt(r.start),
                    color = if (on) th.onAccent else startC,
                    fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                )
                Text(
                    PrayerCalc.fmt(r.end),
                    color = if (on) th.onAccent.copy(alpha = 0.75f) else endC,
                    fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                )
                Box(
                    Modifier.size(34.dp).clip(CircleShape).clickable {
                        speaker.say(
                            speakText(
                                lang,
                                L.t(r.key, lang),
                                PrayerCalc.fmt(r.start),
                                PrayerCalc.fmt(r.end)
                            ),
                            lang
                        )
                    },
                    contentAlignment = Alignment.Center
                ) {
                    PlayIcon(fg.copy(alpha = 0.8f), 16.dp)
                }
                Box(
                    Modifier.size(32.dp).clip(CircleShape).clickable { detail = i },
                    contentAlignment = Alignment.Center
                ) {
                    Chevron(fg, 1, 16.dp)
                }
            }
        }
                Spacer(Modifier.height(18.dp))
        Text(otherTitle, color = th.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Spacer(Modifier.width(30.dp))
            Text(
                L.t("name", lang), color = th.subText, fontSize = 13.sp,
                modifier = Modifier.weight(1.15f)
            )
            Text(
                L.t("start", lang), color = startC, fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
            Text(
                L.t("end", lang), color = endC, fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
        }
        others.forEach { o ->
            Row(
                Modifier.fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(o.first, fontSize = 20.sp, modifier = Modifier.width(30.dp))
                Text(
                    o.second[lang], color = th.text, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.15f)
                )
                Text(
                    o.third.first?.let { PrayerCalc.fmt(it) } ?: "-",
                    color = startC, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                )
                Text(
                    o.third.second?.let { PrayerCalc.fmt(it) } ?: "-",
                    color = endC, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (detail >= 0) {
        val days = remember(detail, app.city) { PrayerCalc.nextDays(detail) }
        AlertDialog(
            onDismissRequest = { detail = -1 },
            containerColor = th.card,
            titleContentColor = th.text,
            textContentColor = th.text,
            title = { Text(L.t(rows[detail].key, lang)) },
            text = {
                Column {
                    days.forEach { (d, r) ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                PrayerCalc.fmtDay(d), fontSize = 14.sp,
                                modifier = Modifier.weight(1.3f)
                            )
                            Text(
                                PrayerCalc.fmt(r.start), fontSize = 14.sp, color = startC,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                PrayerCalc.fmt(r.end), fontSize = 14.sp, color = endC,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { detail = -1 }) {
                    Text(L.t("close", lang), color = th.accent)
                }
            }
        )
    }
}
