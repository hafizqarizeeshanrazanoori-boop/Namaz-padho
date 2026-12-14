package com.namazpadho.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TutState {
    // true hone ke baad app process band hone tak video khud dobara nahi chalega
    var shown = false
    // video ke peeche dikhne wala frame (flicker rokne ke liye)
    var thumb: android.graphics.Bitmap? = null
}

// lang: 0 English, 1 Hindi, 2 Urdu, 3 Arabic
private fun tx(lang: Int, en: String, hi: String, ur: String, ar: String): String =
    listOf(en, hi, ur, ar)[lang]

private fun alarmIcon(task: String): String {
    val t = task.lowercase()
    return when {
        t.contains("namaz") || t.contains("नमाज") -> "🕌"
        t.contains("dawa") || t.contains("दवा") || t.contains("medicine") -> "💊"
        t.contains("padh") || t.contains("पढ") || t.contains("study") -> "📖"
        else -> "⏰"
    }
}

private fun timeText(h: Int, m: Int): String {
    val h12 = if (h % 12 == 0) 12 else h % 12
    val ap = if (h < 12) "AM" else "PM"
    return h12.toString() + ":" + m.toString().padStart(2, '0') + " " + ap
}

private fun daysText(days: List<Int>, lang: Int): String {
    if (days.isEmpty()) return tx(lang, "Once", "एक बार", "ایک بار", "مرة واحدة")
    if (days.size == 7) return tx(lang, "Every day", "हर दिन", "ہر روز", "كل يوم")
    val n = listOf(
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
        listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि"),
        listOf("اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"),
        listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
    )[lang]
    val sep = if (lang >= 2) "، " else ", "
    return days.sorted().joinToString(sep) { n[it - 1] }
}

private fun nextText(a: AlarmItem, lang: Int): String {
    val t = AlarmPlanner.nextTime(a)
    val today = java.util.Calendar.getInstance()
    today.set(java.util.Calendar.HOUR_OF_DAY, 0)
    today.set(java.util.Calendar.MINUTE, 0)
    today.set(java.util.Calendar.SECOND, 0)
    today.set(java.util.Calendar.MILLISECOND, 0)
    val d = (t - today.timeInMillis) / 86_400_000L
    return when (d) {
        0L -> tx(lang, "today", "आज", "آج", "اليوم")
        1L -> tx(lang, "tomorrow", "कल", "کل", "غدًا")
        else -> tx(lang, "in $d days", "$d दिन बाद", "$d دن بعد", "بعد $d أيام")
    }
}

// "8 hours 5 minutes" jaisa baaki waqt ka text (Edit page me bhi yahi istemal hoga)
fun timeLeftText(minsIn: Int, lang: Int): String {
    val mins = minsIn.coerceAtLeast(0)
    val d = mins / 1440
    val h = (mins % 1440) / 60
    val m = mins % 60
    val parts = ArrayList<String>()
    if (d > 0) parts.add("$d " + tx(lang, if (d == 1) "day" else "days", "दिन", "دن", "يوم"))
    if (h > 0) parts.add("$h " + tx(lang, if (h == 1) "hour" else "hours", "घंटे", "گھنٹے", "ساعة"))
    if (m > 0 || parts.isEmpty()) {
        parts.add("$m " + tx(lang, if (m == 1) "minute" else "minutes", "मिनट", "منٹ", "دقيقة"))
    }
    return parts.joinToString(if (lang == 3) " و" else " ")
}

private fun nextAlarmLine(
    ctx: android.content.Context,
    list: List<AlarmItem>,
    lang: Int,
    now: Long
): String {
    var best = Long.MAX_VALUE
    list.forEach { a ->
        if (a.enabled) best = minOf(best, AlarmPlanner.nextTime(a))
        // Agli snooze call (agar lagi hai) bhi "next alarm" me ginti jati hai
        val s = AlarmPlanner.pendingSnooze(ctx, a.id)
        if (s > 0L) best = minOf(best, s)
    }
    if (best == Long.MAX_VALUE) return tx(
        lang, "No alarm is on", "कोई अलार्म चालू नहीं है",
        "کوئی الارم آن نہیں ہے", "لا يوجد منبه مفعّل"
    )
    val mins = ((best - now + 59999L) / 60000L).toInt().coerceAtLeast(0)
    val time = timeLeftText(mins, lang)
    return tx(
        lang, "Next alarm in $time", "अगला अलार्म $time में",
        "اگلا الارم $time میں", "المنبه التالي بعد $time"
    )
}

@Composable
fun CallingAlarmPage(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(AlarmStore.load(ctx)) }
    var editing by remember { mutableStateOf<AlarmItem?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { AlarmPlanner.rescheduleAll(ctx) }
    // "Next alarm in ..." har second apne aap badalta rahe
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1_000)
            now = System.currentTimeMillis()
        }
    }

    if (showEdit) {
        AlarmEditPage(app, editing) {
            list = AlarmStore.load(ctx)
            showEdit = false
        }
    } else {
        Box(Modifier.fillMaxSize().background(th.bg)) {
            Column(
                Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                var crash by remember {
                    mutableStateOf(ctx.getSharedPreferences("crash", 0).getString("last", null))
                }
                if (crash != null) {
                    Text(crash!!.take(1200), color = th.accent, fontSize = 10.sp)
                    Text(
                        tx(lang, "Clear error", "एरर हटाएँ", "ایرر ہٹائیں", "مسح الخطأ"),
                        color = th.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            ctx.getSharedPreferences("crash", 0).edit().clear().apply()
                            crash = null
                        }.padding(vertical = 10.dp)
                    )
                }
                // Pehli baar app khulne par video khud chalega.
                // Uske baad sirf thumbnail dikhega, tap karne par chalega.
                // App band karke dobara kholne par phir se khud chalega.
                var playing by remember {
                    val sp = ctx.getSharedPreferences("tut", 0)
                    val first = !TutState.shown
                    TutState.shown = true
                    if (first) sp.edit().putBoolean("seen", true).apply()
                    mutableStateOf(first)
                }
                // Video ke peeche dikhne wala frame, taaki shuru me pardaa na jhapke
                var thumb by remember { mutableStateOf<android.graphics.Bitmap?>(TutState.thumb) }
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    if (thumb != null) return@LaunchedEffect
                    val bmp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val r = android.media.MediaMetadataRetriever()
                            val afd = ctx.resources.openRawResourceFd(R.raw.alarm_tutorial)
                            r.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                            val bm = r.getFrameAtTime(1_000_000L)
                            r.release()
                            afd.close()
                            bm
                        } catch (e: Exception) {
                            null
                        }
                    }
                    TutState.thumb = bmp
                    thumb = bmp
                }
                Box(
                    Modifier.fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(th.card)
                        .border(1.dp, th.line, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (playing) {
                        val tb = thumb
                        if (tb != null) {
                            Image(
                                bitmap = tb.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { c ->
                                val tv = android.view.TextureView(c)
                                var mp: android.media.MediaPlayer? = null
                                tv.surfaceTextureListener =
                                    object : android.view.TextureView.SurfaceTextureListener {
                                        override fun onSurfaceTextureAvailable(
                                            st: android.graphics.SurfaceTexture, w: Int, h: Int
                                        ) {
                                            try {
                                                val afd = c.resources.openRawResourceFd(R.raw.alarm_tutorial)
                                                val p = android.media.MediaPlayer()
                                                p.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                                afd.close()
                                                p.setSurface(android.view.Surface(st))
                                                p.setOnPreparedListener { it.start() }
                                                p.setOnCompletionListener { playing = false }
                                                p.prepareAsync()
                                                mp = p
                                            } catch (e: Exception) {
                                                playing = false
                                            }
                                        }

                                        override fun onSurfaceTextureSizeChanged(
                                            st: android.graphics.SurfaceTexture, w: Int, h: Int
                                        ) {
                                        }

                                        override fun onSurfaceTextureDestroyed(
                                            st: android.graphics.SurfaceTexture
                                        ): Boolean {
                                            try {
                                                mp?.release()
                                            } catch (e: Exception) {
                                            }
                                            mp = null
                                            playing = false
                                            return true
                                        }

                                        override fun onSurfaceTextureUpdated(
                                            st: android.graphics.SurfaceTexture
                                        ) {
                                        }
                                    }
                                tv.setOnClickListener {
                                    val p = mp
                                    if (p != null) {
                                        try {
                                            if (p.isPlaying) p.pause() else p.start()
                                        } catch (e: Exception) {
                                        }
                                    }
                                }
                                tv
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Video khatam hone ke baad (ya dobara aane par) thumbnail aur
                        // uske beech me play button dikhta hai. Tap karne par video chalta hai.
                        Box(
                            Modifier.fillMaxSize().clickable { playing = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.alarm_thumb),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            PlayButton()
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    nextAlarmLine(ctx, list, lang, now),
                    color = th.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                list.forEach { a ->
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .alpha(if (a.enabled) 1f else 0.5f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(th.card)
                            .border(1.dp, th.line, RoundedCornerShape(20.dp))
                            .clickable {
                                editing = a
                                showEdit = true
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(alarmIcon(a.task), fontSize = 32.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                timeText(a.hour, a.minute),
                                color = th.text,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val status = if (a.enabled) {
                                tx(lang, "Next: ", "अगला: ", "اگلا: ", "التالي: ") + nextText(a, lang)
                            } else {
                                tx(lang, "Off", "बंद", "بند", "متوقف")
                            }
                            Text(
                                daysText(a.days, lang) + " | " + a.task + " | " + status,
                                color = th.subText,
                                fontSize = 14.sp
                            )
                        }
                        Switch(
                            checked = a.enabled,
                            onCheckedChange = { on ->
                                AlarmStore.toggle(ctx, a.id, on)
                                list = AlarmStore.load(ctx)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = th.onAccent,
                                checkedTrackColor = th.accent,
                                uncheckedThumbColor = th.subText,
                                uncheckedTrackColor = th.subText.copy(alpha = 0.35f)
                            )
                        )
                    }
                }

                // Test 1: pehla alarm 1 minute baad (asli raaste se)
                Box(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, th.line, RoundedCornerShape(16.dp))
                        .clickable {
                            val c = java.util.Calendar.getInstance()
                            c.add(java.util.Calendar.MINUTE, 1)
                            AlarmStore.upsert(
                                ctx,
                                AlarmItem(
                                    1,
                                    c.get(java.util.Calendar.HOUR_OF_DAY),
                                    c.get(java.util.Calendar.MINUTE),
                                    "Namaz", (1..7).toList(), true, true, 3, 3, "Mr Saifi"
                                )
                            )
                            list = AlarmStore.load(ctx)
                            android.widget.Toast.makeText(
                                ctx,
                                tx(
                                    lang, "First alarm set for 1 minute from now",
                                    "पहला अलार्म 1 मिनट बाद का लग गया",
                                    "پہلا الارم 1 منٹ بعد کا لگ گیا",
                                    "تم ضبط المنبه الأول بعد دقيقة"
                                ),
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tx(
                            lang, "Test 1: first alarm in 1 minute",
                            "टेस्ट 1: पहला अलार्म 1 मिनट बाद",
                            "ٹیسٹ 1: پہلا الارم 1 منٹ بعد",
                            "اختبار 1: المنبه الأول بعد دقيقة"
                        ),
                        color = th.accent
                    )
                }
                Spacer(Modifier.height(100.dp))
            }
            // + button
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(th.accent)
                    .clickable {
                        editing = null
                        showEdit = true
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = th.onAccent, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Thumbnail ke beech wala asli play button (gol ghera + tikona)
@Composable
private fun PlayButton() {
    Box(
        Modifier.size(72.dp)
            .clip(CircleShape)
            .background(androidx.compose.ui.graphics.Color(0x66000000))
            .border(3.dp, androidx.compose.ui.graphics.Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(Modifier.size(28.dp)) {
            val p = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.18f, 0f)
                lineTo(size.width, size.height / 2f)
                lineTo(size.width * 0.18f, size.height)
                close()
            }
            drawPath(p, androidx.compose.ui.graphics.Color.White)
        }
    }
}
