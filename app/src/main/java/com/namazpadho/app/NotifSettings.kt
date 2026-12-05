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
    "time" to listOf(
        "Namaz time messages (start and end)",
        "नमाज़ के वक़्त के मैसेज (शुरू और ख़त्म)",
        "نماز کے وقت کے پیغام (شروع اور ختم)",
        "رسائل أوقات الصلاة (البداية والنهاية)"
    ),
    "check" to listOf(
        "Did you pray? reminder (Han / Na)",
        "क्या नमाज़ पढ़ी? रिमाइंडर (हाँ / नहीं)",
        "کیا نماز پڑھی؟ ریمائنڈر (ہاں / نہیں)",
        "تذكير: هل صليت؟ (نعم / لا)"
    ),
    "date" to listOf(
        "Morning date message (at sunrise)",
        "सुबह की तारीख़ का मैसेज (तुलू-ए-आफ़ताब पर)",
        "صبح کی تاریخ کا پیغام (طلوعِ آفتاب پر)",
        "رسالة التاريخ صباحاً (عند الشروق)"
    ),
    "pre" to listOf(
        "Remind before the time ends",
        "वक़्त ख़त्म होने से पहले याद दिलाएं",
        "وقت ختم ہونے سے پہلے یاد دلائیں",
        "التذكير قبل انتهاء الوقت"
    ),
    "min" to listOf("min", "मिनट", "منٹ", "دقيقة"),
    "close" to listOf("Close", "बंद करें", "بند کریں", "إغلاق")
)

private fun ns(k: String, lang: Int): String = NST[k]?.getOrNull(lang) ?: k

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
fun NotifSettingsDialog(app: AppState, onClose: () -> Unit) {
    val t = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    var pre by remember { mutableStateOf(10) }
    var a by remember { mutableStateOf(true) }
    var b by remember { mutableStateOf(true) }
    var d by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        NotifCfg.loadSwitches(ctx)
        pre = NotifCfg.preMin
        a = NotifCfg.onTime
        b = NotifCfg.onCheck
        d = NotifCfg.onDate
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

            NsRow(ns("time", lang), a) {
                a = !a
                NotifCfg.setOnTime(ctx, a)
                NotifCfg.save(ctx, app)
                NotifSched.schedule(ctx)
            }
            NsRow(ns("check", lang), b) {
                b = !b
                NotifCfg.setOnCheck(ctx, b)
                NotifCfg.save(ctx, app)
                NotifSched.schedule(ctx)
            }
            NsRow(ns("date", lang), d) {
                d = !d
                NotifCfg.setOnDate(ctx, d)
                NotifCfg.save(ctx, app)
                NotifSched.schedule(ctx)
            }

            Spacer(Modifier.height(10.dp))
            BasicText(ns("pre", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30).forEach { m ->
                    val sel = pre == m
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) t.accent else t.card)
                            .border(1.dp, if (sel) t.accent else t.line, RoundedCornerShape(12.dp))
                            .clickable {
                                pre = m
                                NotifCfg.setPre(ctx, m)
                                NotifCfg.save(ctx, app)
                                NotifSched.schedule(ctx)
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicText(
                            m.toString() + " " + ns("min", lang),
                            style = TextStyle(
                                color = if (sel) t.onAccent else t.text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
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
