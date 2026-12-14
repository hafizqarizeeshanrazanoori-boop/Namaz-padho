package com.namazpadho.app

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// lang: 0 English, 1 Hindi, 2 Urdu, 3 Arabic
private fun et(lang: Int, en: String, hi: String, ur: String, ar: String): String =
    listOf(en, hi, ur, ar)[lang]

@Composable
private fun EditCard(content: @Composable () -> Unit) {
    val th = LocalTheme.current
    Column(
        Modifier.fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(th.card)
            .border(1.dp, th.line, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun Stepper(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    val th = LocalTheme.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = th.text, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(th.line)
                .clickable { if (value > min) onChange(value - 1) },
            contentAlignment = Alignment.Center
        ) {
            Text("−", color = th.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            value.toString(),
            color = th.text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(48.dp)
        )
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(th.accent)
                .clickable { if (value < max) onChange(value + 1) },
            contentAlignment = Alignment.Center
        ) {
            Text("+", color = th.onAccent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AlarmEditPage(app: AppState, item: AlarmItem?, onDone: () -> Unit) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val defName = (app.first + " " + app.last).trim()

    var hour by remember { mutableStateOf(item?.hour ?: 6) }
    var minute by remember { mutableStateOf(item?.minute ?: 0) }
    var name by remember {
        mutableStateOf(if (item == null || item.name.isBlank()) defName else item.name)
    }
    var task by remember { mutableStateOf(item?.task ?: "") }
    var days by remember { mutableStateOf(item?.days ?: (1..7).toList()) }
    var vib by remember { mutableStateOf(item?.vibrate ?: true) }
    var sMin by remember { mutableStateOf(item?.snoozeMin ?: 3) }
    var sTimes by remember { mutableStateOf(item?.snoozeTimes ?: 3) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = th.text,
        unfocusedTextColor = th.text,
        focusedBorderColor = th.accent,
        unfocusedBorderColor = th.line,
        cursorColor = th.accent,
        focusedPlaceholderColor = th.subText,
        unfocusedPlaceholderColor = th.subText
    )

    Column(
        Modifier.fillMaxSize()
            .background(th.bg)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDone) {
                Text(et(lang, "Cancel", "रद्द करें", "منسوخ", "إلغاء"), color = th.accent, fontSize = 17.sp)
            }
            Text(
                if (item == null) et(lang, "New alarm", "नया अलार्म", "نیا الارم", "منبه جديد")
                else et(lang, "Edit alarm", "अलार्म बदलें", "الارم بدلیں", "تعديل المنبه"),
                color = th.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = {
                    if (task.isNotBlank()) {
                        val id = item?.id ?: AlarmStore.nextId(AlarmStore.load(ctx))
                        AlarmStore.upsert(
                            ctx,
                            AlarmItem(
                                id, hour, minute, task.trim(), days.sorted(),
                                item?.enabled ?: true, vib, sMin, sTimes, name.trim()
                            )
                        )
                        onDone()
                    }
                }
            ) {
                Text(
                    et(lang, "Done", "हो गया", "ہو گیا", "تم"),
                    color = if (task.isNotBlank()) th.accent else th.subText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
                // Next alarm
        var now by remember { mutableStateOf(System.currentTimeMillis()) }
        androidx.compose.runtime.LaunchedEffect(Unit) {
            while (true) {
                now = System.currentTimeMillis()
                kotlinx.coroutines.delay(1000)
            }
        }
        val next = (0..7).map { d ->
            java.util.Calendar.getInstance().apply {
                timeInMillis = now
                add(java.util.Calendar.DAY_OF_YEAR, d)
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }
        }.first {
            it.timeInMillis > now &&
                (days.isEmpty() || it.get(java.util.Calendar.DAY_OF_WEEK) in days)
        }
        val total = (next.timeInMillis - now + 59_999) / 60_000
        val dd = total / 1440
        val hh = total % 1440 / 60
        val mm = total % 60
        val left = listOfNotNull(
            if (dd > 0) "$dd " + et(lang, if (dd == 1L) "day" else "days", "दिन", "دن", "يوم") else null,
            if (hh > 0) "$hh " + et(lang, if (hh == 1L) "hour" else "hours", "घंटे", "گھنٹے", "ساعة") else null,
            if (mm > 0) "$mm " + et(lang, if (mm == 1L) "minute" else "minutes", "मिनट", "منٹ", "دقيقة") else null
        ).joinToString(" ")
        Text(
            et(lang, "Next alarm in $left", "अगला अलार्म $left बाद", "اگلا الارم $left بعد", "المنبه التالي بعد $left"),
            color = th.subText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        // Time
        EditCard {
            Text(et(lang, "Time", "समय", "وقت", "الوقت"), color = th.subText, fontSize = 13.sp)
            TimeWheel(hour, minute) { h, m -> hour = h; minute = m }
        }

        // Name
        EditCard {
            Text(et(lang, "Name", "नाम", "نام", "الاسم"), color = th.subText, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("Mr Saifi") },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Kaam
        EditCard {
            Text(
                et(lang, "Task (one word)", "काम (एक शब्द)", "کام (ایک لفظ)", "المهمة (كلمة واحدة)"),
                color = th.subText,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = task,
                onValueChange = { task = it },
                singleLine = true,
                placeholder = {
                    Text(
                        et(
                            lang, "Namaz, Medicine, Study", "नमाज़, दवा, पढ़ाई",
                            "نماز، دوا، پڑھائی", "الصلاة، الدواء، الدراسة"
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Repeat
        EditCard {
            Text(
                et(lang, "Repeat", "दोहराएँ", "دہرائیں", "التكرار"),
                color = th.text, fontSize = 17.sp, fontWeight = FontWeight.Bold
            )
            Text(
                if (days.isEmpty()) et(lang, "Once", "एक बार", "ایک بار", "مرة واحدة")
                else if (days.size == 7) et(lang, "Every day", "हर दिन", "ہر روز", "كل يوم")
                else et(lang, "Selected days", "चुने हुए दिन", "منتخب دن", "أيام محددة"),
                color = th.accent,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val letters = listOf(
                    listOf("S", "M", "T", "W", "T", "F", "S"),
                    listOf("र", "सो", "मं", "बु", "गु", "शु", "श"),
                    listOf("ا", "پ", "م", "ب", "ج", "ج", "ہ"),
                    listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
                )[lang]
                letters.forEachIndexed { i, l ->
                    val d = i + 1
                    val on = days.contains(d)
                    Box(
                        Modifier.size(40.dp)
                            .clip(CircleShape)
                            .background(if (on) th.accent else th.bg)
                            .border(1.dp, if (on) th.accent else th.line, CircleShape)
                            .clickable {
                                days = if (on) days.filter { it != d } else days + d
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            l,
                            color = if (on) th.onAccent else th.text,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Vibrate
        EditCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    et(lang, "Vibrate", "वाइब्रेट", "وائبریٹ", "الاهتزاز"),
                    color = th.text, fontSize = 17.sp, modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = vib,
                    onCheckedChange = { vib = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = th.onAccent,
                        checkedTrackColor = th.accent,
                        uncheckedThumbColor = th.subText,
                        uncheckedTrackColor = th.line
                    )
                )
            }
        }

        // Snooze
        EditCard {
            Text(
                et(lang, "Snooze", "स्नूज़", "اسنوز", "الغفوة"),
                color = th.text, fontSize = 17.sp, fontWeight = FontWeight.Bold
            )
            Text(
                et(
                    lang, "If you don't answer, the call will come again",
                    "जवाब न देने पर कॉल दोबारा आएगी",
                    "جواب نہ دینے پر کال دوبارہ آئے گی",
                    "إذا لم ترد ستتكرر المكالمة"
                ),
                color = th.subText,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Stepper(et(lang, "After minutes", "कितने मिनट बाद", "کتنے منٹ بعد", "بعد كم دقيقة"), sMin, 1, 30) { sMin = it }
            Stepper(et(lang, "How many times", "कितनी बार", "کتنی بار", "عدد المرات"), sTimes, 1, 10) { sTimes = it }
        }

        // Delete (sirf purane alarm par)
        if (item != null) {
            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(20.dp))
                    .clickable {
                        AlarmStore.delete(ctx, item.id)
                        onDone()
                    }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    et(lang, "Delete alarm", "अलार्म हटाएँ", "الارم حذف کریں", "حذف المنبه"),
                    color = th.accent, fontSize = 17.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}
