package com.namazpadho.app

import android.content.Intent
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

private fun daysText(days: List<Int>): String {
    if (days.isEmpty()) return "Ek baar"
    if (days.size == 7) return "Har din"
    val n = listOf("Ravi", "Som", "Mangal", "Budh", "Jumerat", "Juma", "Shani")
    return days.sorted().joinToString(", ") { n[it - 1] }
}

@Composable
fun CallingAlarmPage(app: AppState) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    var list by remember { mutableStateOf(AlarmStore.load(ctx)) }
    var editing by remember { mutableStateOf<AlarmItem?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { AlarmPlanner.rescheduleAll(ctx) }
    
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
                        "Error hatao",
                        color = th.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            ctx.getSharedPreferences("crash", 0).edit().clear().apply()
                            crash = null
                        }.padding(vertical = 10.dp)
                    )
                }
                // Tutorial video ki khali jagah (video baad mein lagegi)
                Box(
                    Modifier.fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(th.card)
                        .border(1.dp, th.line, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶", color = th.accent, fontSize = 40.sp)
                }
                Spacer(Modifier.height(16.dp))
                list.forEach { a ->
                    Row(
                        Modifier.fillMaxWidth()
                            .padding(bottom = 12.dp)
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
                            Text(
                                daysText(a.days) + " | " + a.task,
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
                                uncheckedTrackColor = th.line
                            )
                        )
                    }
                }
                                Box(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, th.line, RoundedCornerShape(16.dp))
                        .clickable {
                            try {
                                ctx.startActivity(
                                    Intent(ctx, CallActivity::class.java)
                                        .putExtra("id", 999)
                                        .putExtra("task", "Namaz")
                                        .putExtra("name", "Mr Saifi")
                                        .putExtra("vibrate", true)
                                )
                            } catch (e: Throwable) {
                                android.widget.Toast.makeText(
                                    ctx, e.toString(), android.widget.Toast.LENGTH_LONG
                                ).show()
                            }
                                                }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Test 1: call screen seedha kholo", color = th.accent)
                }
                Box(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, th.line, RoundedCornerShape(16.dp))
                        .clickable {
                            AlarmPlanner.showCall(
                                ctx,
                                AlarmItem(999, 0, 0, "Namaz", emptyList(), true, true, 3, 3, "Mr Saifi")
                            )
                        }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Test 2: notification wali call", color = th.accent)
                }
                                Box(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, th.line, RoundedCornerShape(16.dp))
                        .clickable {
                            val i = Intent(ctx, AlarmReceiver::class.java)
                                .putExtra("id", -2)
                                .putExtra("round", 99)
                            val p = android.app.PendingIntent.getBroadcast(
                                ctx, 4242, i,
                                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                                    android.app.PendingIntent.FLAG_IMMUTABLE
                            )
                            (ctx.getSystemService(android.content.Context.ALARM_SERVICE)
                             as android.app.AlarmManager)
                                .setExactAndAllowWhileIdle(
                                    android.app.AlarmManager.RTC_WAKEUP,
                                    System.currentTimeMillis() + 15000,
                                    p
                                )
                            android.widget.Toast.makeText(
                                ctx, "15 second mein alarm bajega", android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Test 3: 15 second baad alarm", color = th.accent)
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
