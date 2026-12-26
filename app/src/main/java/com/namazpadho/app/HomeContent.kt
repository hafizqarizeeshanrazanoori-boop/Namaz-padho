package com.namazpadho.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import android.view.Gravity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

fun speakText(lang: Int, name: String, s: String, e: String): String =
    tr("hm_speak", lang).replace("{n}", name).replace("{s}", s).replace("{e}", e)

// Other Times mein jahan shuru ya khatam ka ek hi waqt hota hai
fun otherSpeak(lang: Int, name: String, s: String?, e: String?): String {
    if (s != null && e != null) return speakText(lang, name, s, e)
    return tr("hm_speak_one", lang).replace("{n}", name).replace("{s}", e ?: s ?: "")
}

// k: 0 Sehri, 1 Ishraq, 2 Chasht, 3 Zawal, 4 Iftari
fun otherTimes(k: Int, r: List<PrayerRow>): Pair<Date?, Date?> {
    val sr = r[0].end.time
    val zs = r[1].start.time - 10 * 60000L
    return when (k) {
        0 -> Pair<Date?, Date?>(null, r[0].start)
        1 -> Pair<Date?, Date?>(Date(sr + 15 * 60000L), Date(sr + 60 * 60000L))
        2 -> Pair<Date?, Date?>(Date(sr + 60 * 60000L), Date(zs))
        3 -> Pair<Date?, Date?>(Date(zs), r[1].start)
        else -> Pair<Date?, Date?>(null, r[3].start)
    }
}

// Dialog ko har phone mein screen ke beech mein rakhta hai
@Composable
fun CenterDialog() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    SideEffect { window?.setGravity(Gravity.CENTER) }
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
@OptIn(ExperimentalFoundationApi::class)
fun HomeContent(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val speaker = remember { Speaker(ctx) }
    DisposableEffect(Unit) { onDispose { speaker.stop() } }
    var now by remember { mutableStateOf(Date()) }
    var detail by remember { mutableStateOf(-1) }
    var otherDetail by remember { mutableStateOf(-1) }
    var showOther by remember { mutableStateOf(false) }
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

    val farzLabel = tr("hm_farz", lang)
    val otherLabel = tr("hm_other", lang)
    val footerLine = tr("hm_footer", lang)
    val oEmoji = listOf("🌌", "🌄", "🌞", "🕛", "🌆")
    val oNames = (0..4).map { tr("hm_o$it", lang) }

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
        Text(
            "📍 " + (if (app.address.isNotBlank()) app.address else app.city),
            color = th.subText,
            fontSize = 13.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE)
        )
        Spacer(Modifier.height(10.dp))

        // Farz Times | Other Times switch
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Row(
                Modifier.clip(RoundedCornerShape(24.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(24.dp))
                    .padding(4.dp)
            ) {
                listOf(farzLabel, otherLabel).forEachIndexed { i, lab ->
                    val sel = (i == 1) == showOther
                    Box(
                        Modifier.clip(RoundedCornerShape(20.dp))
                            .background(if (sel) th.accent else Color.Transparent)
                            .clickable { showOther = (i == 1) }
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            lab,
                            color = if (sel) th.onAccent else th.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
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

        if (!showOther) {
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
            Text(
                footerLine,
                color = th.subText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        } else {
            for (k in 0..4) {
                val t = otherTimes(k, rows)
                val sTxt = t.first?.let { PrayerCalc.fmt(it) }
                val eTxt = t.second?.let { PrayerCalc.fmt(it) }
                val on = k == (0..4).indexOfFirst { val p = otherTimes(it, rows); now.before((p.second ?: p.first)!!) }.coerceAtLeast(0)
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
                    Text(oEmoji[k], fontSize = 20.sp, modifier = Modifier.width(30.dp))
                    Text(
                        oNames[k], color = fg, fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.15f)
                    )
                    Text(
                        sTxt ?: "-",
                        color = if (on) th.onAccent else startC,
                        fontSize = 14.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                    )
                    Text(
                        eTxt ?: "-",
                        color = if (on) th.onAccent.copy(alpha = 0.75f) else endC,
                        fontSize = 14.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                    )
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).clickable {
                            speaker.say(otherSpeak(lang, oNames[k], sTxt, eTxt), lang)
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        PlayIcon(fg.copy(alpha = 0.8f), 16.dp)
                    }
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).clickable { otherDetail = k },
                        contentAlignment = Alignment.Center
                    ) {
                        Chevron(fg, 1, 16.dp)
                    }
                }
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
                CenterDialog()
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

    if (otherDetail >= 0) {
        val k = otherDetail
        val days = remember(k, app.city) {
            (0..6).map { off ->
                val c = java.util.Calendar.getInstance()
                c.add(java.util.Calendar.DAY_OF_YEAR, off)
                Pair(c.time, otherTimes(k, PrayerCalc.forDay(off)))
            }
        }
        AlertDialog(
            onDismissRequest = { otherDetail = -1 },
            containerColor = th.card,
            titleContentColor = th.text,
            textContentColor = th.text,
            title = { Text(oNames[k]) },
            text = {
                CenterDialog()
                Column {
                    days.forEach { (d, t) ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).format(d),
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1.3f)
                            )
                            Text(
                                t.first?.let { PrayerCalc.fmt(it) } ?: "-",
                                fontSize = 14.sp, color = startC,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                t.second?.let { PrayerCalc.fmt(it) } ?: "-",
                                fontSize = 14.sp, color = endC,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { otherDetail = -1 }) {
                    Text(L.t("close", lang), color = th.accent)
                }
            }
        )
    }
}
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
    val left = String.format(Locale.ENGLISH, "%dh %02dm %02ds", secs / 3600, secs / 60 % 60, secs % 60)
    val total = (nextStart.time - fromStart.time).coerceAtLeast(1L)
    val progress = ((now.time - fromStart.time).toFloat() / total).coerceIn(0f, 1f)

    val turn by rememberInfiniteTransition(label = "glass").animateFloat(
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
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⏳", fontSize = 14.sp, modifier = Modifier.graphicsLayer { rotationZ = turn })
                    Spacer(Modifier.width(8.dp))
                    Text(
                        left + " " + L.t("time_left", lang),
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EndLabel(tr("hm_from", lang), fromKey, lang)
                Column(
                    Modifier.weight(1f).padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tr("hm_progress", lang), color = Color.White, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    ProgressLine(progress)
                }
                EndLabel(tr("hm_to", lang), nextKey, lang)
            }
        }
    }
}

@Composable
private fun EndLabel(word: String, key: String, lang: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(word, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
        Text(
            (icons[key] ?: "🕌") + " " + L.t(key, lang),
            color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ProgressLine(progress: Float) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val y = size.height / 2
        val r = y
        val a = if (rtl) size.width - r else r
        val b = if (rtl) r else size.width - r
        val x = a + (b - a) * progress
        val gold = Color(0xFFFFC83D)
        drawLine(Color.White.copy(alpha = 0.3f), Offset(a, y), Offset(b, y), 6.dp.toPx(), StrokeCap.Round)
        drawLine(gold, Offset(a, y), Offset(x, y), 6.dp.toPx(), StrokeCap.Round)
        drawCircle(gold, r, Offset(x, y))
    }
}

