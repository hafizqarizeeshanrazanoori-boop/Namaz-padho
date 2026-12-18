package com.namazpadho.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

// Sare anuvaad StringsMore2.kt me hain (sk_ se shuru hone wali chaabiyan)

// Alarm ON hai lekin abhi skip chal raha hai
fun AlarmItem.isSkipped(now: Long): Boolean = enabled && skipAt > now

// Card par chhota text
fun skipLabel(a: AlarmItem, lang: Int): String {
    val c = java.util.Calendar.getInstance()
    c.set(java.util.Calendar.HOUR_OF_DAY, 23)
    c.set(java.util.Calendar.MINUTE, 59)
    c.set(java.util.Calendar.SECOND, 59)
    val today = a.skipAt <= c.timeInMillis
    return tr(if (today) "sk_until" else "sk_tmrw", lang)
}

@Composable
fun SkipDialog(app: AppState, a: AlarmItem, onDone: () -> Unit) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val none = remember { MutableInteractionSource() }
    Dialog(
        onDismissRequest = onDone,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            Modifier.fillMaxSize()
                .clickable(interactionSource = none, indication = null) { onDone() }
                .padding(16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(28.dp))
                    .clickable(interactionSource = none, indication = null) { }
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 20.dp)
            ) {
                Text(
                    tr("sk_title", lang),
                    color = th.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
                SkipOption(tr("sk_today", lang)) {
                    AlarmStore.skip(ctx, a.id, false)
                    onDone()
                }
                SkipOption(tr("sk_tomorrow", lang)) {
                    AlarmStore.skip(ctx, a.id, true)
                    onDone()
                }
                SkipOption(tr("sk_off", lang)) {
                    AlarmStore.toggle(ctx, a.id, false)
                    onDone()
                }
                SkipOption(tr("sk_cancel", lang)) { onDone() }
            }
        }
    }
}

@Composable
private fun SkipOption(text: String, onClick: () -> Unit) {
    val th = LocalTheme.current
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(1.dp).background(th.line)
    )
    Box(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = th.accent, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}
