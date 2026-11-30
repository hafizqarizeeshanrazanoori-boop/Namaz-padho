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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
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
fun LoginScreen(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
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
            Modifier.fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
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
                                app.chooseLang(i)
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
                    .clickable(enabled = first.isNotBlank()) {
                        app.login(first.trim(), last.trim())
                    },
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
fun AppDialog(title: String, closeText: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    val th = LocalTheme.current
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = th.card,
        titleContentColor = th.text,
        textContentColor = th.text,
        title = { Text(title) },
        text = { Column { content() } },
        confirmButton = {
            TextButton(onClick = onClose) { Text(closeText, color = th.accent) }
        }
    )
}

@Composable
fun DlgRow(text: String, color: Color, onClick: () -> Unit) {
    Text(
        text,
        color = color,
        fontSize = 18.sp,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 10.dp)
    )
}

@Composable
fun MenuItem(text: String, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text) }, onClick = onClick)
}

@Composable
fun HomeScreen(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var dlg by remember { mutableStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    var langOpen by remember { mutableStateOf(false) }
    val keys = listOf("home", "calling_alarm", "omr_calendar", "islamic_calc", "nearby_masjid")
    val icons = listOf("🏠", "⏰", "📅", "🧮", "📍")
    val title = if (tab == 1) L.t("my_calling_alarm", lang) else L.t(keys[tab], lang)
    val fullName = (app.first + " " + app.last).trim()
    val followLabel = listOf("Follow us", "फ़ॉलो करें", "ہمیں فالو کریں", "تابعنا")[lang]
    val close = L.t("close", lang)

    Column(Modifier.fillMaxSize().background(th.bg)) {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(th.bar)
                .statusBarsPadding()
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
                        MenuItem(L.t("theme", lang)) { menu = false; dlg = 2 }
                        MenuItem(tr("location", lang)) { menu = false; dlg = 4 }
                        MenuItem(tr("notification", lang)) { menu = false; dlg = 5 }
                        MenuItem(tr("feedback", lang)) { menu = false; Links.mail(ctx, "Feedback") }
                        MenuItem(tr("contact_mail", lang)) { menu = false; Links.mail(ctx, "Contact / Suggestion") }
                        MenuItem(tr("share_app", lang)) { menu = false; Links.share(ctx) }
                        MenuItem(tr("review", lang)) { menu = false; Links.review(ctx) }
                        MenuItem(L.t("about", lang)) { menu = false; dlg = 3 }
                    }
                }
            } else {
                Spacer(Modifier.size(40.dp))
            }
        }
        Box(Modifier.weight(1f)) {
            if (tab == 0) HomeContent(app) else PlaceholderPage(lang)
        }
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(th.bar)
                .navigationBarsPadding()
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

    when (dlg) {
        1 -> AppDialog(L.t("profile", lang), close, { dlg = 0 }) {
            Text(L.t("your_name", lang), color = th.subText, fontSize = 13.sp)
            Text(
                if (fullName.isBlank()) "-" else fullName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            DlgRow("🌐  " + L.t("language", lang) + ": " + L.languages[lang], th.text) {
                langOpen = !langOpen
            }
            if (langOpen) {
                L.languages.forEachIndexed { i, n ->
                    DlgRow(
                        (if (i == lang) "✓ " else "    ") + n,
                        if (i == lang) th.accent else th.subText
                    ) { app.chooseLang(i) }
                }
            }
            DlgRow("🔗  " + followLabel, th.text) { dlg = 7 }
            DlgRow("⎋  " + tr("logout", lang), th.accent) {
                dlg = 0
                app.logout()
            }
        }
        2 -> AppDialog(L.t("theme", lang), close, { dlg = 0 }) {
            val names = listOf(L.t("theme_auto", lang)) + Themes.all.map { it.name }
            names.forEachIndexed { j, n ->
                val on = app.themeMode == j - 1
                DlgRow((if (on) "✓ " else "") + n, if (on) th.accent else th.text) {
                    app.chooseTheme(j - 1)
                }
            }
        }
        3 -> AppDialog(L.t("about", lang), close, { dlg = 0 }) {
            Text(L.t("about_text", lang))
        }
        4 -> LocationDialog(app) { dlg = 0 }
        5 -> AppDialog(tr("notification", lang), close, { dlg = 0 }) {
            Text(tr("soon_note", lang))
        }
        7 -> AppDialog(followLabel, close, { dlg = 0 }) {
            var soon by remember { mutableStateOf(false) }
            val socials = listOf(
                Triple("Facebook", "f", Color(0xFF3B5998)),
                Triple("Instagram", "i", Color(0xFFC13584)),
                Triple("Twitter (X)", "X", Color(0xFF1DA1F2)),
                Triple("YouTube", "▶", Color(0xFFE62117))
            )
            socials.forEach { (name, letter, c) ->
                Row(
                    Modifier.fillMaxWidth().clickable { soon = true }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(c),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(letter, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(name, fontSize = 18.sp)
                }
            }
            if (soon) {
                Spacer(Modifier.height(6.dp))
                Text(L.t("coming_soon", lang), color = th.accent, fontWeight = FontWeight.Bold)
            }
        }
        else -> {}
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
