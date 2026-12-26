package com.namazpadho.app

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.delay

// Sare anuvaad StringsMore2.kt me hain (sk_ se shuru hone wali chaabiyan)

// Dialog ka size: screen ke hisse me (0.04 = 4%)
private const val DLG_LEFT = 0.04f
private const val DLG_TOP = 0.39f   // sirf tab, jab skipAnchor na mile
private const val DLG_WIDTH = 0.58f
private const val DLG_HEIGHT = 0.35f

// "Next alarm" line ki screen par jagah
private var anchorY by mutableStateOf(0f)

@Composable
private fun Modifier.screenY(save: (Float) -> Unit): Modifier {
    val view = LocalView.current
    return onGloballyPositioned {
        val p = IntArray(2)
        view.getLocationOnScreen(p)
        save(p[1] + it.positionInRoot().y)
    }
}

// Ise CallingAlarm.kt me "Next alarm" wale Text par lagana hai
@Composable
fun Modifier.skipAnchor(): Modifier = screenY { anchorY = it }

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
    var dialogY by remember { mutableStateOf(0f) }
    var ready by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDone,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        // Dialog ki window poori screen par, bina animation
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.let {
                it.setWindowAnimations(0)
                it.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        }
        // Jagah tay hone ke baad hi dikhao
        LaunchedEffect(Unit) {
            delay(150)
            ready = true
        }
        BoxWithConstraints(
            Modifier.fillMaxSize()
                .screenY { dialogY = it }
                .clickable(interactionSource = none, indication = null) { onDone() },
            contentAlignment = AbsoluteAlignment.TopLeft
        ) {
            val top = if (anchorY > 0f)
                with(LocalDensity.current) { (anchorY - dialogY).toDp() }
            else maxHeight * DLG_TOP
            Column(
                Modifier
                    .absolutePadding(
                        left = maxWidth * DLG_LEFT,
                        top = top.coerceIn(0.dp, maxHeight * (1f - DLG_HEIGHT))
                    )
                    .width(maxWidth * DLG_WIDTH)
                    .height(maxHeight * DLG_HEIGHT)
                    .alpha(if (ready) 1f else 0f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(24.dp))
                    .clickable(interactionSource = none, indication = null) { }
                    .padding(vertical = 8.dp)
            ) {
                Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tr("sk_title", lang),
                        color = th.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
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
private fun ColumnScope.SkipOption(text: String, onClick: () -> Unit) {
    val th = LocalTheme.current
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(th.line)
    )
    Box(
        Modifier.fillMaxWidth().weight(1f).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = th.accent, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
