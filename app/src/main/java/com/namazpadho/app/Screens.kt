package com.namazpadho.app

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

// Patla teer (chevron). dir: 0 = peeche, 1 = aage, 2 = neeche
@Composable
fun Chevron(color: Color, dir: Int, dim: Dp = 16.dp) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val right = if (rtl) dir == 0 else dir == 1
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val h = size.height
        val sw = 2.2.dp.toPx()
        if (dir == 2) {
            drawLine(color, Offset(w * 0.15f, h * 0.3f), Offset(w * 0.5f, h * 0.7f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.85f, h * 0.3f), strokeWidth = sw, cap = StrokeCap.Round)
        } else {
            val x1 = if (right) w * 0.3f else w * 0.7f
            val x2 = if (right) w * 0.7f else w * 0.3f
            drawLine(color, Offset(x1, h * 0.15f), Offset(x2, h * 0.5f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(color, Offset(x2, h * 0.5f), Offset(x1, h * 0.85f), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

fun speakText(lang: Int, name: String, s: String, e: String): String = when (lang) {
    1 -> "आज $name का वक़्त $s से $e तक है"
    2 -> "آج $name کا وقت $s سے $e تک ہے"
    3 -> "وقت $name اليوم من $s إلى $e"
    else -> "Today's $name time is from $s to $e"
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onDone()
    }
    Image(
        painter = painterResource(R.drawable.splash),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun LoginScreen(lang: Int, onLang: (Int) -> Unit, onGo: (String, String) -> Unit) {
    val th = LocalTheme.current
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = th.text,
        unfocusedTextColor = th.text,
        focusedBorderColor = th.accent,
        unfocusedBorderColor = th.line,
        cursorColor = th.accent,
        focusedPlaceholderColor = th.subText,
        unfocusedPlaceholderColor = th.subText
    )
    Box(Modifier.fillMaxSize().background(th.bg)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))
            Text("🕌", fontSize = 64.sp)
            Text("NAMAZ", color = th.text, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            Text("PADHO", color = th.accent, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier.clip(RoundedCornerShape(30.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(30.dp))
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            ) {
                Text(L.t("assalamu", lang), color = th.text, fontSize = 20.sp)
            }
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = first,
                onValueChange = { first = it },
                singleLine = true,
                placeholder = { Text(L.t("first_name", lang)) },
                shape = RoundedCornerShape(30.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = last,
                onValueChange = { last = it },
                singleLine = true,
                placeholder = { Text(L.t("last_name", lang)) },
                shape = RoundedCornerShape(30.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(th.card)
                        .border(1.dp, th.line, RoundedCornerShape(30.dp))
                        .clickable { open = true }
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        L.languages[lang],
                        color = th.text,
                        fontSize = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Chevron(th.subText, 2, 18.dp)
                }
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    L.languages.forEachIndexed { i, name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                onLang(i)
                                open = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
            Box(
                Modifier.align(Alignment.End)
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(th.accent)
                    .clickable(enabled = first.isNotBlank()) { onGo(first.trim(), last.trim()) },
                contentAlignment = Alignment.Center
            ) {
                Chevron(th.onAccent, 1, 28.dp)
            }
        }
    }
}

@Composable
fun PersonIcon(ring: Color, fill: Color) {
    Canvas(Modifier.size(40.dp).clip(CircleShape).border(2.dp, ring, CircleShape)) {
        drawCircle(
            fill,
            radius = size.minDimension * 0.17f,
            center = Offset(size.width / 2, size.height * 0.38f)
        )
        drawCircle(
            fill,
            radius = size.minDimension * 0.3f,
            center = Offset(size.width / 2, size.height * 0.95f)
        )
    }
}

@Composable
fun HomeScreen(
    lang: Int,
    first: String,
    last: String,
    themeMode: Int,
    onTheme: (Int) -> Unit,
    onLang: (Int) -> Unit
) {
    val th = LocalTheme.current
    var tab by remember { mutableStateOf(0) }
    var dlg by remember { mutableStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    val keys = listOf("home", "calling_alarm", "omr_calendar", "islamic_calc", "nearby_masjid")
    val icons = listOf("🏠", "⏰", "📅", "🧮", "📍")
    val title = if (tab == 1) L.t("my_calling_alarm", lang) else L.t(keys[tab], lang)
    val fullName = (first + " " + last).trim()

    Column(Modifier.fillMaxSize().background(th.bg)) {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(th.bar)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tab == 0) {
                Box(Modifier.size(40.dp).clickable { dlg = 1 }) {
                    PersonIcon(th.accent, th.text)
                }
            } else {
                Box(
                    Modifier.size(40.dp).clickable { tab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Chevron(th.text, 0, 22.dp)
                }
            }
            Text(
                if (tab == 0) "NAMAZ PADHO" else title,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = th.text,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            if (tab == 0) {
                Box {
                    Box(
                        Modifier.size(40.dp)
                            .clip(CircleShape)
                            .border(2.dp, th.line, CircleShape)
                            .clickable { menu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⋮", color = th.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(L.t("theme", lang)) },
                            onClick = {
                                menu = false
                                dlg = 2
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(L.t("about", lang)) },
                            onClick = {
                                menu = false
                                dlg = 3
                            }
                        )
                    }
                }
            } else {
                Spacer(Modifier.size(40.dp))
            }
        }
        Box(Modifier.weight(1f)) {
            if (tab == 0) HomeContent(lang) else PlaceholderPage(lang)
        }
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(th.bar)
                .padding(top = 8.dp, bottom = 10.dp)
        ) {
            keys.forEachIndexed { i, k ->
                val sel = tab == i
                Column(
                    Modifier.weight(1f).clickable { tab = i },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(54.dp).then(
                            if (sel) {
                                Modifier.background(
                                    Brush.radialGradient(
                                        listOf(
                                            th.accent.copy(alpha = 0.55f),
                                            th.accent.copy(alpha = 0.12f)
                                        )
                                    ),
                                    CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icons[i], fontSize = 24.sp)
                    }
                    Text(
                        L.t(k, lang),
                        color = if (sel) th.accent else th.subText,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }

    if (dlg != 0) {
        AlertDialog(
            onDismissRequest = { dlg = 0 },
            containerColor = th.card,
            titleContentColor = th.text,
            textContentColor = th.text,
            title = {
                Text(
                    when (dlg) {
                        1 -> L.t("profile", lang)
                        2 -> L.t("theme", lang)
                        else -> L.t("about", lang)
                    }
                )
            },
            text = {
                Column {
                    when (dlg) {
                        1 -> {
                            Text(L.t("your_name", lang), color = th.subText, fontSize = 13.sp)
                            Text(
                                if (fullName.isBlank()) "-" else fullName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(L.t("language", lang), color = th.subText, fontSize = 13.sp)
                            L.languages.forEachIndexed { i, n ->
                                Text(
                                    (if (i == lang) "✓ " else "") + n,
                                    color = if (i == lang) th.accent else th.text,
                                    fontSize = 18.sp,
                                    modifier = Modifier.fillMaxWidth()
                                        .clickable { onLang(i) }
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }
                        2 -> {
                            val names = listOf(L.t("theme_auto", lang)) + Themes.all.map { it.name }
                            names.forEachIndexed { j, n ->
                                val on = themeMode == j - 1
                                Text(
                                    (if (on) "✓ " else "") + n,
                                    color = if (on) th.accent else th.text,
                                    fontSize = 18.sp,
                                    modifier = Modifier.fillMaxWidth()
                                        .clickable { onTheme(j - 1) }
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }
                        else -> Text(L.t("about_text", lang))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { dlg = 0 }) {
                    Text(L.t("close", lang), color = th.accent)
                }
            }
        )
    }
}

@Composable
fun HomeContent(lang: Int) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    val speaker = remember { Speaker(ctx) }
    DisposableEffect(Unit) { onDispose { speaker.stop() } }
    var now by remember { mutableStateOf(Date()) }
    var detail by remember { mutableStateOf(-1) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(20000)
            now = Date()
        }
    }
    val rows = remember(now.time / 3600000L) { PrayerCalc.today() }
    val ni = PrayerCalc.nextIndex(rows, now)
    val nextKey = if (ni >= 0) rows[ni].key else "fajr"
    val nextStart = if (ni >= 0) rows[ni].start else rows[4].end
    val mins = ((nextStart.time - now.time) / 60000L).coerceAtLeast(0)
    val left = (mins / 60).toString() + "h " + (mins % 60).toString() + "m"
    val curIdx = rows.indexOfFirst { !now.before(it.start) && now.before(it.end) }
    val hi = if (curIdx >= 0) curIdx else if (ni >= 0) ni else 0
    val date = remember(now.time / 3600000L) {
        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(now)
    }
    val emoji = listOf("🌅", "☀️", "🌤️", "🌇", "🌙")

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
            Text(date, color = th.subText, fontSize = 13.sp)
        }
        Spacer(Modifier.height(2.dp))
        Text("📍 New Delhi", color = th.subText, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Spacer(Modifier.width(30.dp))
            Text(
                L.t("name", lang), color = th.subText, fontSize = 13.sp,
                modifier = Modifier.weight(1.15f)
            )
            Text(
                L.t("start", lang), color = th.subText, fontSize = 13.sp,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
            Text(
                L.t("end", lang), color = th.subText, fontSize = 13.sp,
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
                    PrayerCalc.fmt(r.start), color = fg, fontSize = 14.sp,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                )
                Text(
                    PrayerCalc.fmt(r.end), color = fg, fontSize = 14.sp,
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
                    Text("🔊", fontSize = 18.sp)
                }
                Box(
                    Modifier.size(32.dp).clip(CircleShape).clickable { detail = i },
                    contentAlignment = Alignment.Center
                ) {
                    Chevron(fg, 1, 16.dp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (detail >= 0) {
        val days = remember(detail) { PrayerCalc.nextDays(detail) }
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
                                PrayerCalc.fmt(r.start), fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                PrayerCalc.fmt(r.end), fontSize = 14.sp, color = th.accent,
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

@Composable
fun PlaceholderPage(lang: Int) {
    val th = LocalTheme.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            L.t("coming_soon", lang),
            color = th.accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
