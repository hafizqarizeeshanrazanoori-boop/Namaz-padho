package com.namazpadho.app

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class Tx(
    val key: String,
    val arg: String = "",
    val nameKey: String = "",
    val link: String = ""
) {
    fun at(l: Int) = if (key.isEmpty()) arg else tr(key, l).replace("%s", arg)
    fun all() = (0..7).map { at(it) }
}
private class Opt(val title: Tx, val answer: Tx)
private class Topic(val title: Tx, val intro: Tx, val opts: List<Opt>)
private class Chip(val label: Tx, val go: () -> Unit)

private val soon = Tx("coming_soon")
private val choose = Tx("cb_choose")
private val backTx = Tx("cb_back")
private val hint = Tx("cb_hint")
private val notFound = Tx("cb_not_found")
private val linkZ = Tx("cb_tap_link", nameKey = "cb_zeeshan", link = aalimLink("zeeshan"))
private val linkS = Tx("cb_tap_link", nameKey = "cb_n_saifi", link = aalimLink("zeeshan"))
private val linkA = Tx("cb_tap_link", nameKey = "cb_arif")

private fun welcome(n: String) = Tx("cb_welcome", n)

private fun op(title: String, answer: String = "${title}_a") = Opt(Tx(title), Tx(answer))

private val topics = listOf(
    Topic(Tx("home"), choose, listOf(
        op("cb_menu"), op("profile", "cb_profile_a"), op("cb_farz"),
        op("other_times", "cb_other_a"), op("oc_date", "cb_date_a")
    )),
    Topic(Tx("calling_alarm"), choose, listOf(op("cb_card"), op("cb_edit"), op("cb_call"))),
    Topic(Tx("omr_calendar"), choose, listOf(op("cb_cal"), op("cb_match"), op("cb_circles"), op("cb_yesno"))),
    Topic(Tx("islamic_calc"), choose, listOf(
        op("cb_zakat"), op("cb_ushr"), op("cb_fitra"), op("cb_meher"), op("cb_iddat")
    )),
    Topic(Tx("cb_ask"), choose, listOf(op("cb_askq"), op("cb_how"), op("cb_notif"))),
    Topic(Tx("cb_ulama"), Tx("cb_ulama_a"), listOf(
        Opt(Tx("cb_zeeshan"), linkZ),
        Opt(Tx("cb_arif"), linkA)
    )),
    Topic(Tx("cb_saifi"), linkS, emptyList())
)

@Composable
fun ChatBotScreen(app: AppState, onBack: () -> Unit) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    val fullName = (app.first + " " + app.last).trim()
    val msgs = remember { mutableStateListOf(false to welcome(fullName)) }
    var cur by remember { mutableStateOf(-1) }
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val title = Tx("cb_title")

    androidx.activity.compose.BackHandler(onBack = onBack)
    LaunchedEffect(msgs.size, cur) { listState.animateScrollToItem(msgs.size) }

    fun openTopic(i: Int) {
        cur = i
        msgs.add(false to topics[i].intro)
    }
    fun pickTopic(i: Int) {
        msgs.add(true to topics[i].title)
        if (topics[i].opts.isEmpty()) {
            msgs.add(false to topics[i].intro)
            cur = -1
        } else openTopic(i)
    }
    fun pickOpt(i: Int, j: Int) {
        msgs.add(true to topics[i].opts[j].title)
        msgs.add(false to topics[i].opts[j].answer)
    }
    fun send() {
        val q = text.trim()
        if (q.isEmpty()) return
        text = ""
        focus.clearFocus()
        msgs.add(true to Tx("", q))
        val s = q.lowercase()
        if (s.length >= 2) {
            val ti = topics.indexOfFirst { t -> t.title.all().any { it.lowercase().contains(s) } }
            if (ti >= 0) {
                if (topics[ti].opts.isEmpty()) {
                    msgs.add(false to topics[ti].intro)
                    cur = -1
                } else openTopic(ti)
                return
            }
            for (i in topics.indices) {
                for (j in topics[i].opts.indices) {
                    if (topics[i].opts[j].title.all().any { it.lowercase().contains(s) }) {
                        msgs.add(false to topics[i].opts[j].answer)
                        return
                    }
                }
            }
        }
        msgs.add(false to notFound)
        cur = -1
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = th.text,
        unfocusedTextColor = th.text,
        focusedBorderColor = th.accent,
        unfocusedBorderColor = th.line,
        cursorColor = th.accent,
        focusedPlaceholderColor = th.subText,
        unfocusedPlaceholderColor = th.subText
    )

    Column(Modifier.fillMaxSize().background(th.bg).imePadding()) {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(th.bar)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(40.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
                Chevron(th.text, 0, 22.dp)
            }
            Text(
                title.at(lang),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = th.text,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.size(40.dp))
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(msgs.size) { k ->
                val m = msgs[k]
                val t = m.second.at(lang)
                val lk = m.second.link
                val nk = m.second.nameKey
                if (m.first) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            t, color = th.onAccent, fontSize = 16.sp,
                            modifier = Modifier.widthIn(max = 280.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(th.accent)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                } else if (nk.isNotEmpty()) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(t, color = th.text, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr(nk, lang), color = th.accent, fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable(enabled = lk.isNotEmpty()) {
                                runCatching {
                                    ctx.startActivity(
                                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse(lk))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                    }
                } else {
                    Text(t, color = th.text, fontSize = 16.sp, modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                val chips: List<Chip> = if (cur < 0) {
                    topics.mapIndexed { i, t -> Chip(t.title) { pickTopic(i) } }
                } else {
                    topics[cur].opts.mapIndexed { j, o -> Chip(o.title) { pickOpt(cur, j) } } +
                        listOf(Chip(backTx) { cur = -1 })
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chips.forEach { c ->
                        Text(
                            c.label.at(lang), color = th.accent, fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, th.line, RoundedCornerShape(16.dp))
                                .background(th.card)
                                .clickable { c.go() }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text(hint.at(lang)) },
                shape = RoundedCornerShape(30.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(th.accent).clickable { send() },
                contentAlignment = Alignment.Center
            ) {
                Chevron(th.onAccent, 1, 24.dp)
            }
        }
    }
}
