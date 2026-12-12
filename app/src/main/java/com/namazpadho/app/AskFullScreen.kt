package com.namazpadho.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AskFullScreen(onBack: () -> Unit) {
    val th = LocalTheme.current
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
            Spacer(Modifier.size(40.dp))
        }
        Box(Modifier.weight(1f)) { AskPage() }
    }
}
