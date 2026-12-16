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

// lang: 0 English, 1 Hindi, 2 Urdu, 3 Arabic, 4 Marathi, 5 Telugu, 6 Kannada, 7 Gujarati
// Sare anuvaad StringsMore.kt me hain (ae_ se shuru hone wali chaabiyan)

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
                Text(tr("ae_cancel", lang), color = th.accent, fontSize = 17.sp)
            }
            Text(
                if (item == null) tr("ae_new", lang) else tr("ae_edit", lang),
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
                    tr("ae_done", lang),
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
        val total = ((next.timeInMillis - now + 59_999) / 60_000).toInt()
        // timeLeftText CallingAlarm.kt me hai, 8 languages me
        val left = timeLeftText(total, lang)
        Text(
            tr("ca_next_in", lang).format(left),
            color = th.subText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        // Time
        EditCard {
            Text(tr("ae_time", lang), color = th.subText, fontSize = 13.sp)
            TimeWheel(hour, minute) { h, m -> hour = h; minute = m }
        }

        // Name
        EditCard {
            Text(L.t("name", lang), color = th.subText, fontSize = 13.sp)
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
                tr("ae_task", lang),
                color = th.subText,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = task,
                onValueChange = { task = it },
                singleLine = true,
                placeholder = { Text(tr("ae_task_ph", lang)) },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Repeat
        EditCard {
            Text(
                tr("ae_repeat", lang),
                color = th.text, fontSize = 17.sp, fontWeight = FontWeight.Bold
            )
            Text(
                if (days.isEmpty()) tr("ca_once", lang)
                else if (days.size == 7) tr("ca_everyday", lang)
                else tr("ae_selected", lang),
                color = th.accent,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val letters = listOf(
                    listOf("S", "M", "T", "W", "T", "F", "S"),
                    listOf("र", "सो", "मं", "बु", "गु", "शु", "श"),
                    listOf("ا", "پ", "م", "ب", "ج", "ج", "ہ"),
                    listOf("ح", "ن", "ث", "ر", "خ", "ج", "س"),
                    listOf("र", "सो", "मं", "बु", "गु", "शु", "श"),
                    listOf("ఆ", "సో", "మం", "బు", "గు", "శు", "శ"),
                    listOf("ಭಾ", "ಸೋ", "ಮಂ", "ಬು", "ಗು", "ಶು", "ಶ"),
                    listOf("ર", "સો", "મં", "બુ", "ગુ", "શુ", "શ")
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
                    tr("ae_vibrate", lang),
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
                tr("ae_snooze", lang),
                color = th.text, fontSize = 17.sp, fontWeight = FontWeight.Bold
            )
            Text(
                tr("ae_snooze_note", lang),
                color = th.subText,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Stepper(tr("ae_after_min", lang), sMin, 1, 30) { sMin = it }
            Stepper(tr("ae_how_many", lang), sTimes, 1, 10) { sTimes = it }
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
                    tr("ae_delete", lang),
                    color = th.accent, fontSize = 17.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}
