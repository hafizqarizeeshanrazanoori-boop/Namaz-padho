package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private val NST: Map<String, List<String>> = mapOf(
    "title" to listOf("Notification", "नोटिफिकेशन", "نوٹیفکیشن", "الإشعارات"),
    "start" to listOf(
        "Namaz time start message",
        "नमाज़ का वक़्त शुरू होने का मैसेज",
        "نماز کا وقت شروع ہونے کا پیغام",
        "رسالة بداية وقت الصلاة"
    ),
    "end" to listOf(
        "Namaz time end message",
        "नमाज़ का वक़्त ख़त्म होने का मैसेज",
        "نماز کا وقت ختم ہونے کا پیغام",
        "رسالة نهاية وقت الصلاة"
    ),
    "date" to listOf(
        "Morning date message (at sunrise)",
        "सुबह की तारीख़ का मैसेज (तुलू-ए-आफ़ताब पर)",
        "صبح کی تاریخ کا پیغام (طلوعِ آفتاب پر)",
        "رسالة التاريخ صباحاً (عند الشروق)"
    ),
    "pre" to listOf(
        "Did you pray? before the time ends",
        "क्या नमाज़ पढ़ी? वक़्त ख़त्म होने से पहले",
        "کیا نماز پڑھی؟ وقت ختم ہونے سے پہلے",
        "هل صليت؟ قبل انتهاء الوقت"
    ),
    "post" to listOf(
        "Did you pray? after the time ends",
        "क्या नमाज़ पढ़ी? वक़्त ख़त्म होने के बाद",
        "کیا نماز پڑھی؟ وقت ختم ہونے کے بعد",
        "هل صليت؟ بعد انتهاء الوقت"
    ),
    "each" to listOf(
        "Notifications for each namaz",
        "हर नमाज़ के लिए नोटिफिकेशन",
        "ہر نماز کے لیے نوٹیفکیشن",
        "الإشعارات لكل صلاة"
    ),
    "min" to listOf("min", "मिनट", "منٹ", "دقيقة"),
    "close" to listOf("Close", "बंद करें", "بند کریں", "إغلاق")
)

private fun ns(k: String, lang: Int): String = NST[k]?.getOrNull(lang) ?: k

private val NSN = listOf(
    listOf("Fajr", "Zohar", "Asr", "Maghrib", "Isha"),
    listOf("फ़ज्र", "ज़ोहर", "असर", "मग़रिब", "इशा"),
    listOf("فجر", "ظہر", "عصر", "مغرب", "عشاء"),
    listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")
)

private val PRE_LIST = listOf(5, 10, 15, 20, 30, 45, 60)
private val POST_LIST = listOf(1, 2, 5, 10, 15, 20, 30)

private fun nsStep(list: List<Int>, cur: Int, d: Int): Int {
    var i = list.indexOf(cur)
    if (i < 0) {
        i = list.indexOfFirst { it >= cur }
        if (i < 0) i = list.size - 1
    }
    return list[(i + d).coerceIn(0, list.size - 1)]
}

@Composable
private fun NsToggle(on: Boolean, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        Modifier
            .width(48.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (on) t.accent else t.line)
            .clickable { onClick() }
            .padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (on) t.onAccent else t.card)
        )
    }
}

@Composable
private fun NsRow(label: String, on: Boolean, onClick: () -> Unit) {
    val t = LocalTheme.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            label,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            style = TextStyle(color = t.text, fontSize = 15.sp)
        )
        NsToggle(on, onClick)
    }
}

@Composable
private fun NsBtn(text: String, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .border(1.dp, t.line, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        BasicText(text, style = TextStyle(color = t.accent, fontSize = 20.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun NsStepper(value: Int, unit: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    val t = LocalTheme.current
    Row(
        Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NsBtn("−", onMinus)
        Box(Modifier.width(90.dp), contentAlignment = Alignment.Center) {
            BasicText(
                value.toString() + " " + unit,
                style = TextStyle(color = t.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            )
        }
        NsBtn("+", onPlus)
    }
}

@Composable
fun NotifSettingsDialog(app: AppState, onClose: () -> Unit) {
    val t = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current

    var sOn by remember { mutableStateOf(true) }
    var eOn by remember { mutableStateOf(true) }
    var dOn by remember { mutableStateOf(true) }
    var preOn by remember { mutableStateOf(true) }
    var postOn by remember { mutableStateOf(true) }
    var aOn by remember { mutableStateOf(true) }
    var pre by remember { mutableStateOf(10) }
    var post by remember { mutableStateOf(1) }
    val pr = remember { mutableStateListOf(true, true, true, true, true) }

    LaunchedEffect(Unit) {
        NotifCfg.loadSwitches(ctx)
        sOn = NotifCfg.onStart
        eOn = NotifCfg.onEnd
        dOn = NotifCfg.onDate
        preOn = NotifCfg.onPre
        postOn = NotifCfg.onPost
        aOn = NotifCfg.onAzan
        pre = NotifCfg.preMin
        post = NotifCfg.postMin
        for (i in 0..4) pr[i] = NotifCfg.pray[i]
    }

    fun apply() {
        NotifCfg.save(ctx, app)
        NotifSched.schedule(ctx)
    }

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.line, RoundedCornerShape(16.dp))
                .padding(18.dp)
        ) {
            BasicText(ns("title", lang), style = TextStyle(color = t.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
            Spacer(Modifier.height(6.dp))

            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                NsRow(ns("start", lang), sOn) {
                    sOn = !sOn
                    NotifCfg.setOnStart(ctx, sOn)
                    apply()
                }
                NsRow(ns("end", lang), eOn) {
                    eOn = !eOn
                    NotifCfg.setOnEnd(ctx, eOn)
                    apply()
                }
                NsRow(ns("date", lang), dOn) {
                    dOn = !dOn
                    NotifCfg.setOnDate(ctx, dOn)
                    apply()
                }

                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
                Spacer(Modifier.height(6.dp))

                                NsRow(
                    listOf(
                        "Azan 10 min after namaz time starts",
                        "नमाज़ का वक़्त शुरू होने के 10 मिनट बाद अज़ान",
                        "نماز کا وقت شروع ہونے کے 10 منٹ بعد اذان",
                        "الأذان بعد 10 دقائق من بداية وقت الصلاة"
                    )[lang],
                    aOn
                ) {
                    aOn = !aOn
                    NotifCfg.setOnAzan(ctx, aOn)
                    apply()
                }
                NsRow(ns("pre", lang), preOn) {
                    preOn = !preOn
                    NotifCfg.setOnPre(ctx, preOn)
                    apply()
                }
                if (preOn) {
                    NsStepper(
                        pre, ns("min", lang),
                        { pre = nsStep(PRE_LIST, pre, -1); NotifCfg.setPre(ctx, pre); apply() },
                        { pre = nsStep(PRE_LIST, pre, 1); NotifCfg.setPre(ctx, pre); apply() }
                    )
                }

                NsRow(ns("post", lang), postOn) {
                    postOn = !postOn
                    NotifCfg.setOnPost(ctx, postOn)
                    apply()
                }
                if (postOn) {
                    NsStepper(
                        post, ns("min", lang),
                        { post = nsStep(POST_LIST, post, -1); NotifCfg.setPost(ctx, post); apply() },
                        { post = nsStep(POST_LIST, post, 1); NotifCfg.setPost(ctx, post); apply() }
                    )
                }

                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
                Spacer(Modifier.height(10.dp))
                BasicText(
                    ns("each", lang),
                    style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                )
                for (i in 0..4) {
                    NsRow(NSN[lang][i], pr[i]) {
                        pr[i] = !pr[i]
                        NotifCfg.setPray(ctx, i, pr[i])
                        apply()
                    }
                }
            }

                        Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, t.accent, RoundedCornerShape(12.dp))
                    .clickable { NotifTest.send(ctx) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                BasicText("Test notification", style = TextStyle(color = t.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, t.line, RoundedCornerShape(12.dp))
                    .clickable { onClose() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                BasicText(ns("close", lang), style = TextStyle(color = t.text, fontSize = 15.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}
