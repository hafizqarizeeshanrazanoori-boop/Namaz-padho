package com.namazpadho.app

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private data class QA(
    val id: String,
    val text: String,
    val status: String,
    val answer: String,
    val time: Long
)

@Composable
fun AskPage() {
    val th = LocalTheme.current
    val db = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    var uid by remember { mutableStateOf(auth.currentUser?.uid) }
    var chat by remember { mutableStateOf<List<QA>>(emptyList()) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        if (uid == null) {
            auth.signInAnonymously()
                .addOnSuccessListener { uid = it.user?.uid }
                .addOnFailureListener { error = "Login nahi ho paya: " + it.message }
        }
    }

    DisposableEffect(uid) {
        val u = uid
        val reg = if (u == null) null else db.collection("questions")
            .whereEqualTo("userId", u)
            .addSnapshotListener { snap, e ->
                if (e != null) { error = e.message; return@addSnapshotListener }
                chat = snap?.documents?.map { d ->
                    QA(
                        d.id,
                        d.getString("text") ?: "",
                        d.getString("status") ?: "pending",
                        d.getString("answer") ?: "",
                        d.getTimestamp("createdAt")?.toDate()?.time ?: Long.MAX_VALUE
                    )
                }?.sortedBy { it.time } ?: emptyList()
            }
        onDispose { reg?.remove() }
    }

    LaunchedEffect(chat.size) {
        if (chat.isNotEmpty()) listState.animateScrollToItem(chat.size - 1)
    }

    val mic = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val t = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!t.isNullOrBlank()) input = (input + " " + t).trim()
    }

    fun send() {
        val t = input.trim()
        val u = uid
        if (t.isEmpty() || u == null) return
        db.collection("questions").add(
            hashMapOf(
                "text" to t,
                "userId" to u,
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).addOnFailureListener { error = "Sawal nahi bhej paye: " + it.message }
        input = ""
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (chat.isEmpty()) {
                Text(
                    "Islam se juda apna sawal likhein.\nJawab manzoori ke baad yahan aayega.",
                    color = th.subText, fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
            }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                items(chat, key = { it.id }) { q ->
                    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                q.text, color = th.onAccent, fontSize = 16.sp,
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(th.accent)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val reply = when (q.status) {
                            "approved" -> q.answer
                            "rejected" -> "Is sawal ka jawab abhi nahi diya ja saka. Aap sawal badal kar dobara poochh sakte hain."
                            else -> "Aapka sawal mil gaya. Jawab manzoori ke baad yahan aayega."
                        }
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                reply,
                                color = if (q.status == "approved") th.text else th.subText,
                                fontSize = 16.sp,
                                modifier = Modifier
                                    .widthIn(max = 300.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(th.card)
                                    .border(1.5.dp, th.accent, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (error != null) {
            Text(error!!, color = th.subText, fontSize = 13.sp, modifier = Modifier.padding(4.dp))
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(th.card)
                .border(1.5.dp, th.accent, RoundedCornerShape(30.dp))
                .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                if (input.isEmpty()) {
                    Text("Type your message...", color = th.subText, fontSize = 16.sp)
                }
                BasicTextField(
                    value = input,
                    onValueChange = { if (it.length <= 1000) input = it },
                    textStyle = TextStyle(color = th.text, fontSize = 16.sp),
                    cursorBrush = SolidColor(th.accent),
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, th.accent, CircleShape)
                    .clickable {
                        try {
                            mic.launch(
                                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                            )
                        } catch (e: Exception) {
                            error = "Is phone par voice input nahi mila"
                        }
                    },
                contentAlignment = Alignment.Center
            ) { Text("🎤", fontSize = 20.sp) }
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(th.accent)
                    .clickable { send() },
                contentAlignment = Alignment.Center
            ) { Text("➤", color = th.onAccent, fontSize = 18.sp) }
        }
    }
}
