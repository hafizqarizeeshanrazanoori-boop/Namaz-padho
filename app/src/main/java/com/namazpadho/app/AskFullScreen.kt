package com.namazpadho.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AskFullScreen(app: AppState, onBack: () -> Unit) {
    val th = LocalTheme.current
    val lang = app.lang
    var menu by remember { mutableStateOf(false) }
    var cmd by remember { mutableStateOf(0) }
    var cmdNo by remember { mutableStateOf(0) }
    val labels = listOf(
        listOf("Clear chat", "चैट साफ़ करें", "چیٹ صاف کریں", "مسح المحادثة"),
        listOf("New chat", "नई चैट", "نئی چیٹ", "محادثة جديدة"),
        listOf("History", "हिस्ट्री", "ہسٹری", "السجل")
    )
    BackHandler { onBack() }
    Column(
        Modifier.fillMaxSize().background(th.bg).navigationBarsPadding().imePadding()
    ) {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(th.bar)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Chevron(th.text, 0, 22.dp)
            }
            Text(
                "Ask : Related to Islam",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = th.text,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Box {
                Box(
                    Modifier.size(40.dp)
                        .clip(CircleShape)
                        .border(2.dp, th.line, CircleShape)
                        .clickable { menu = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⋮", color = th.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                DropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                    modifier = Modifier.background(th.card)
                ) {
                    labels.forEachIndexed { i, l ->
                        DropdownMenuItem(
                            text = { Text(l[lang], color = th.text, fontSize = 16.sp) },
                            onClick = {
                                menu = false
                                cmd = i + 1
                                cmdNo += 1
                            }
                        )
                    }
                }
            }
        }
        Box(Modifier.weight(1f)) { AskPage(app, cmd, cmdNo) }
    }
}
