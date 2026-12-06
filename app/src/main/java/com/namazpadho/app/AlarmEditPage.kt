package com.namazpadho.app

import android.app.TimePickerDialog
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

private fun editTimeText(h: Int, m: Int): String {
    val h12 = if (h % 12 == 0) 12 else h % 12
    val ap = if (h < 12) "AM" else "PM"
    return h12.toString() + ":" + m.toString().padStart(2, '0') + " " + ap
}

@Composable
fun AlarmEditPage(app: AppState, item: AlarmItem?, onDone: () -> Unit) {
    val th = LocalTheme.current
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
            TextButton(onClick = onDone) { Text("Cancel", color = th.accent, fontSize = 17.sp) }
            Text(
                if (item == null) "Naya alarm" else "Alarm badlein",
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
                    "Done",
                    color = if (task.isNotBlank()) th.accent else th.subText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        // Time
        EditCard {
            Text("Time", color = th.subText, fontSize = 13.sp)
            Text(
                editTimeText(hour, minute),
                color = th.text,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().clickable {
                    TimePickerDialog(
                        ctx,
                        { _, h, m ->
                            hour = h
                            minute = m
                        },
                        hour, minute, false
                    ).show()
                }.padding(vertical = 6.dp)
            )
            Text("Badalne ke liye time par tap karein", color = th.subText, fontSize = 12.sp)
        }

        // Name
        EditCard {
            Text("Name", color = th.subText, fontSize = 13.sp)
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
            Text("Kaam (ek lafz)", color = th.subText, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = task,
                onValueChange = { task = it },
                singleLine = true,
                placeholder = { Text("Namaz, Dawai khana, Padhai karna") },
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Repeat
        EditCard {
            Text("Repeat", color = th.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                if (days.isEmpty()) "Ek baar" else if (days.size == 7) "Har din" else "Chune hue din",
                color = th.accent,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEachIndexed { i, l ->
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
                Text("Vibrate", color = th.text, fontSize = 17.sp, modifier = Modifier.weight(1f))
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
            Text("Snooze", color = th.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                "Answer na karne par call dobara aayegi",
                color = th.subText,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Stepper("Kitne minute baad", sMin, 1, 30) { sMin = it }
            Stepper("Kitni baar", sTimes, 1, 10) { sTimes = it }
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
                Text("Alarm delete karein", color = th.accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(40.dp))
    }
}
