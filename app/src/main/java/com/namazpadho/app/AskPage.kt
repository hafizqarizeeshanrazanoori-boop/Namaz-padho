package com.namazpadho.app

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private const val WORKER = "https://namazaii.hafizqarizeeshanrazanoori.workers.dev"

private data class QA(
    val id: String,
    val text: String,
    val status: String,
    val answer: String,
    val time: Long,
    val by: String = ""
)

private fun tx(l: Int, en: String, hi: String, ur: String, ar: String): String =
    when (l) { 1 -> hi; 2 -> ur; 3 -> ar; else -> en }

// ---- Hi / Salam pehchaan ----
private val strongWords = setOf(
    "hi", "hii", "hiii", "hello", "hey", "heyy", "helo", "hallo", "namaste", "namaskar",
    "ok", "okay", "thanks", "thank", "thankyou", "shukriya", "shukria", "kaise", "kese",
    "kaisay", "how", "morning", "evening", "night", "afternoon", "bye", "wasalam",
    "khuda", "hafiz", "jazakallah", "jazakallahu", "khair", "khairan",
    "हाय", "हैलो", "हेलो", "नमस्ते", "शुक्रिया", "धन्यवाद", "कैसे", "सलाम", "अस्सलामु",
    "अस्सलाम", "अलैकुम", "वालेकुम", "वअलैकुम", "रहमतुल्लाह", "बरकातुहु",
    "ہیلو", "ہائے", "سلام", "السلام", "علیکم", "رحمۃ", "شکریہ", "کیسے",
    "مرحبا", "عليكم", "شكرا", "أهلا", "اهلا", "كيف"
)
private val fillerWords = setOf(
    "ho", "hai", "hain", "aap", "kya", "haal", "hal", "you", "are", "good", "wa", "wo",
    "ji", "jee", "han", "haan", "bhai", "allah", "and",
    "हो", "है", "हैं", "आप", "क्या", "हाल", "जी", "हाँ", "भाई", "अल्लाह",
    "ہو", "ہے", "ہیں", "آپ", "کیا", "حال", "جی", "بھائی", "اللہ", "و",
    "حالك", "الله"
)
private val salamBits = listOf(
    "alaikum", "alaykum", "aleikum", "alikum", "salam", "salaam", "rahmatullah", "barakat"
)
private val salamNative = setOf(
    "सलाम", "अस्सलामु", "अस्सलाम", "अलैकुम", "वालेकुम", "वअलैकुम",
    "سلام", "السلام", "علیکم", "عليكم"
)

private fun words(t: String): List<String> =
    Regex("[\\p{L}\\p{M}\\p{N}]+").findAll(t.lowercase()).map { it.value }.toList()

private fun isSalamWord(w: String) = w in salamNative || salamBits.any { w.contains(it) }

private fun isGreeting(t: String): Boolean {
    val w = words(t)
    if (w.isEmpty() || w.size > 8) return false
    val strongs = w.count { it in strongWords || isSalamWord(it) || it.contains("jazak") || it.contains("shukr") }
    return strongs > 0 && w.all {
        it in strongWords || it in fillerWords || isSalamWord(it) || it.contains("jazak") || it.contains("shukr")
    }
}

private fun greetReply(t: String, l: Int): String {
    val salam = words(t).any { isSalamWord(it) }
    val head = if (salam) {
        tx(
            l,
            "Walaikum Assalam wa rahmatullahi wa barakatuhu!",
            "व अलैकुम अस्सलाम व रहमतुल्लाहि व बरकातुहु!",
            "وعلیکم السلام ورحمۃ اللہ وبرکاتہ!",
            "وعليكم السلام ورحمة الله وبركاته!"
        )
    } else {
        tx(l, "Assalamu Alaikum!", "अस्सलामु अलैकुम!", "السلام علیکم!", "السلام عليكم!")
    }
    val tail = tx(
        l,
        "Aap mujhse Islam se juda kuch bhi pooch sakte hain.",
        "आप मुझसे इस्लाम से जुड़ा कुछ भी पूछ सकते हैं।",
        "آپ مجھ سے اسلام سے متعلق کچھ بھی پوچھ سکتے ہیں۔",
        "يمكنك أن تسألني عن أي شيء يتعلق بالإسلام."
    )
    return head + "\n\n" + tail
}

// ---- ** wagairah saaf karke bold banana ----
private fun niceText(raw: String): AnnotatedString {
    val s = raw
        .replace(Regex("(?m)^#{1,6}\\s*"), "")
        .replace(Regex("(?m)^\\s*[*-]\\s+"), "• ")
    return buildAnnotatedString {
        s.split("**").forEachIndexed { i, p ->
            if (i % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(p) }
            else append(p)
        }
    }
}

private fun loadMap(p: android.content.SharedPreferences): Map<String, String> =
    (p.getStringSet("ask_map", emptySet()) ?: emptySet()).mapNotNull { s ->
        val i = s.indexOf('|')
        if (i > 0) s.substring(0, i) to s.substring(i + 1) else null
    }.toMap()

private fun fmtTime(t: Long): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(t))

// ---- Aalim ke page ka link ----
private fun aalimLink(name: String): String {
    val skip = setOf("molana", "maulana", "mufti", "qari", "hafiz", "maulvi", "mr")
    val k = words(name).firstOrNull { it !in skip } ?: ""
    return "https://hafizqarizeeshanrazanoori-boop.github.io/Namaz-Aalim-/aalim.html?naam=" +
        java.net.URLEncoder.encode(k, "UTF-8")
}

// ---- Login ka token lena ----
private suspend fun idToken(u: FirebaseUser?): String? = suspendCoroutine { cont ->
    if (u == null) {
        cont.resume(null)
    } else {
        u.getIdToken(false).addOnCompleteListener {
            cont.resume(if (it.isSuccessful) it.result?.token else null)
        }
    }
}

// ---- Worker se poochna: Islami masla hai ya aam baat ----
// Jawab: Pair(islamic, reply). Koi bhi gadbad ho to null (sawal admin ke paas jayega).
private suspend fun classify(token: String, q: String, lang: Int): Pair<Boolean, String>? =
    withContext(Dispatchers.IO) {
        try {
            val c = URL(WORKER).openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.connectTimeout = 10000
            c.readTimeout = 15000
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject()
                .put("token", token)
                .put("action", "classify")
                .put("question", q)
                .put("lang", lang)
                .toString()
            c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (c.responseCode != 200) return@withContext null
            val s = c.inputStream.bufferedReader().use { it.readText() }
            val j = JSONObject(s)
            Pair(j.optBoolean("islamic", true), "")
        } catch (e: Exception) {
            null
        }
    }

// ---- Naya sawal aaya: Worker ko khabar (mufti sahab ko Telegram alert) ----
private suspend fun notifyNewQ(token: String, qid: String) {
    withContext(Dispatchers.IO) {
        try {
            val c = URL(WORKER).openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.connectTimeout = 10000
            c.readTimeout = 15000
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject()
                .put("token", token)
                .put("action", "newq")
                .put("qid", qid)
                .toString()
            c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            c.responseCode
            c.disconnect()
        } catch (e: Exception) {
        }
    }
}

@Composable
fun AskPage(app: AppState, cmd: Int = 0, cmdNo: Int = 0) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("namaz", Context.MODE_PRIVATE) }
    val db = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()
    var uid by remember { mutableStateOf(auth.currentUser?.uid) }
    var remote by remember { mutableStateOf<List<QA>>(emptyList()) }
    var local by remember { mutableStateOf<List<QA>>(emptyList()) }
    var chatId by remember { mutableStateOf(prefs.getString("ask_chat", "legacy") ?: "legacy") }
    var chatMap by remember { mutableStateOf(loadMap(prefs)) }
    var hidden by remember {
        mutableStateOf<Set<String>>(prefs.getStringSet("ask_hidden", emptySet())?.toSet() ?: emptySet())
    }
    var showHistory by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val fm = androidx.compose.ui.platform.LocalFocusManager.current

    fun chatOf(id: String): String = chatMap[id] ?: "legacy"

    fun link(id: String, c: String, persist: Boolean) {
        chatMap = chatMap + (id to c)
        if (persist) {
            val s = (prefs.getStringSet("ask_map", emptySet()) ?: emptySet()).toMutableSet()
            s.add("$id|$c")
            prefs.edit().putStringSet("ask_map", s).apply()
        }
    }

    fun hideIds(ids: List<String>) {
        hidden = hidden + ids
        prefs.edit().putStringSet("ask_hidden", HashSet(hidden)).apply()
    }

    val chat = (remote + local)
        .filter { chatOf(it.id) == chatId && it.id !in hidden }
        .sortedBy { it.time }

    // Is page ke khule rehte notification na aaye
    DisposableEffect(Unit) {
        AskNotify.visible = true
        onDispose { AskNotify.visible = false }
    }
    LaunchedEffect(Unit) {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token.addOnSuccessListener {
            prefs.edit().putString("fcm_token", it).apply()
        }
    }
    LaunchedEffect(Unit) {
        if (uid == null) {
            auth.signInAnonymously()
                .addOnSuccessListener { uid = it.user?.uid }
                .addOnFailureListener {
                    error = tx(lang, "Login failed: ", "लॉगिन नहीं हो पाया: ", "لاگ اِن نہیں ہو سکا: ", "تعذّر تسجيل الدخول: ") + it.message
                }
        }
    }

    DisposableEffect(uid) {
        val u = uid
        val reg = if (u == null) null else db.collection("questions")
            .whereEqualTo("userId", u)
            .addSnapshotListener { snap, e ->
                if (e != null) { error = e.message; return@addSnapshotListener }
                remote = snap?.documents?.map { d ->
                    QA(
                        d.id,
                        d.getString("text") ?: "",
                        d.getString("status") ?: "pending",
                        d.getString("answer") ?: "",
                        d.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.toDate()?.time ?: Long.MAX_VALUE,
                        d.getString("reviewerName") ?: ""
                    )
                } ?: emptyList()
            }
        onDispose { reg?.remove() }
    }

    LaunchedEffect(chat.size) {
        if (chat.isNotEmpty()) listState.animateScrollToItem(chat.size - 1)
    }

    // Teen dot menu ke hukm: 1 = Clear chat, 2 = New chat, 3 = History
    LaunchedEffect(cmdNo) {
        if (cmdNo == 0) return@LaunchedEffect
        when (cmd) {
            1 -> {
                hideIds(chat.map { it.id })
                local = local.filter { it.id !in hidden }
            }
            2 -> if (chat.isNotEmpty()) {
                val n = "c" + System.currentTimeMillis()
                chatId = n
                prefs.edit().putString("ask_chat", n).apply()
            }
            3 -> showHistory = true
        }
    }

    val mic = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val t = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!t.isNullOrBlank()) input = (input + " " + t).trim()
    }

    // Sawal admin ke paas bhejna
    fun submit(t: String, u: String, cid: String) {
        val ref = db.collection("questions").document()
        link(ref.id, cid, true)
        ref.set(
            hashMapOf(
                "text" to t,
                "userId" to u,
                "status" to "pending",
                "fcmToken" to (prefs.getString("fcm_token", "") ?: ""),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).addOnSuccessListener {
            scope.launch {
                val tk = idToken(auth.currentUser)
                if (tk != null) notifyNewQ(tk, ref.id)
            }
        }.addOnFailureListener {
            error = tx(lang, "Could not send the question: ", "सवाल नहीं भेज पाए: ", "سوال نہیں بھیج سکے: ", "تعذّر إرسال السؤال: ") + it.message
        }
    }

    fun send() {
        val t = input.trim()
        if (t.isEmpty()) return
        val now = System.currentTimeMillis()
        val cid = chatId
        // Hi / Salam: app khud jawab deta hai
        if (isGreeting(t)) {
            val id = "local-$now"
            link(id, cid, false)
            local = local + QA(id, t, "auto", greetReply(t, lang), now)
            input = ""
            fm.clearFocus()
            return
        }
        val u = uid ?: return
        input = ""
        fm.clearFocus()
        val wid = "wait-$now"
        link(wid, cid, false)
        local = local + QA(wid, t, "wait", "", now)
        scope.launch {
            val tok = idToken(auth.currentUser)
            val r = if (tok == null) null else classify(tok, t, lang)
            if (r != null && !r.first) {
                // Aam baat: AI ka jawab, admin tak nahi jayega
                local = local.map {
                    if (it.id == wid) it.copy(
                        status = "auto",
                        answer = tx(
                            lang,
                            "Aap yahan Islam se related masail pooch sakte hain.",
                            "आप यहाँ इस्लाम से जुड़े मसाइल पूछ सकते हैं।",
                            "آپ یہاں اسلام سے متعلق مسائل پوچھ سکتے ہیں۔",
                            "يمكنك أن تسأل هنا عن المسائل المتعلقة بالإسلام."
                        )
                    ) else it
                }
            } else {
                // Islami masla (ya koi gadbad): admin ke paas
                local = local.filter { it.id != wid }
                submit(t, u, cid)
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (chat.isEmpty()) {
                Text(
                    tx(
                        lang,
                        "Write your question related to Islam.\nThe answer will appear here after Islamic scholar approval.",
                        "इस्लाम से जुड़ा अपना सवाल लिखें।\nइस्लामिक स्कॉलर की मंज़ूरी के बाद जवाब यहाँ आएगा।",
                        "اسلام سے متعلق اپنا سوال لکھیں۔\nاسلامک اسکالر کی منظوری کے بعد جواب یہاں آئے گا۔",
                        "اكتب سؤالك المتعلق بالإسلام.\nسيظهر الجواب هنا بعد موافقة العالم الإسلامي."
                    ),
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
                        val shown = q.status == "approved" || q.status == "auto"
                        val reply: AnnotatedString = when (q.status) {
                            "approved" -> niceText(q.answer)
                            "auto" -> niceText(q.answer)
                            "wait" -> AnnotatedString("…")
                            "rejected" -> AnnotatedString(
                                tx(
                                    lang,
                                    "This question could not be answered right now. You can change your question and ask again.",
                                    "इस सवाल का जवाब अभी नहीं दिया जा सका। आप सवाल बदलकर दोबारा पूछ सकते हैं।",
                                    "اس سوال کا جواب ابھی نہیں دیا جا سکا۔ آپ سوال بدل کر دوبارہ پوچھ سکتے ہیں۔",
                                    "تعذّر الرد على هذا السؤال الآن. يمكنك تعديل سؤالك وإعادة طرحه."
                                )
                            )
                            else -> AnnotatedString(
                                tx(
                                    lang,
                                    "Your question has been received. The answer will appear here after Islamic scholar approval.",
                                    "आपका सवाल मिल गया। इस्लामिक स्कॉलर की मंज़ूरी के बाद जवाब यहाँ आएगा।",
                                    "آپ کا سوال مل گیا۔ اسلامک اسکالر کی منظوری کے بعد جواب یہاں آئے گا۔",
                                    "تم استلام سؤالك. سيظهر الجواب هنا بعد موافقة العالم الإسلامي."
                                )
                            )
                        }
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                reply,
                                color = if (shown) th.text else th.subText,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }
                        if (q.status == "approved" && q.by.isNotBlank()) {
                            Row(Modifier.padding(top = 4.dp)) {
                                Text(
                                    tx(lang, "Approved by: ", "अप्रूव करने वाले: ", "منظور کرنے والے: ", "تمت الموافقة من: "),
                                    color = th.subText, fontSize = 15.sp
                                )
                                Text(
                                    q.by,
                                    color = th.accent, fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                                    modifier = Modifier.clickable {
                                        ctx.startActivity(
                                            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(aalimLink(q.by)))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                )
                            }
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
                    Text(
                        tx(lang, "Type your message...", "अपना मैसेज लिखें...", "اپنا پیغام لکھیں...", "اكتب رسالتك..."),
                        color = th.subText, fontSize = 16.sp
                    )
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
                            error = tx(
                                lang,
                                "Voice input not available on this phone",
                                "इस फ़ोन पर वॉइस इनपुट नहीं मिला",
                                "اس فون پر وائس ان پٹ نہیں ملا",
                                "الإدخال الصوتي غير متاح على هذا الهاتف"
                            )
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

    if (showHistory) {
        val groups = (remote + local)
            .filter { it.id !in hidden }
            .groupBy { chatOf(it.id) }
            .map { (cid, list) ->
                val s = list.sortedBy { it.time }
                Triple(cid, s.first().text, s.last().time)
            }
            .sortedByDescending { it.third }
        AppDialog(
            tx(lang, "History", "हिस्ट्री", "ہسٹری", "السجل"),
            L.t("close", lang),
            { showHistory = false }
        ) {
            if (groups.isEmpty()) {
                Text(
                    tx(lang, "No chats yet", "अभी कोई चैट नहीं", "ابھی کوئی چیٹ نہیں", "لا توجد محادثات بعد"),
                    color = th.subText, fontSize = 15.sp
                )
            }
            groups.forEach { (cid, title, tm) ->
                Column(
                    Modifier.fillMaxWidth()
                        .clickable {
                            chatId = cid
                            prefs.edit().putString("ask_chat", cid).apply()
                            showHistory = false
                        }
                        .padding(vertical = 10.dp)
                ) {
                    Text(
                        (if (cid == chatId) "✓ " else "") + title.take(60),
                        color = if (cid == chatId) th.accent else th.text,
                        fontSize = 16.sp,
                        maxLines = 2
                    )
                    if (tm < Long.MAX_VALUE / 2) {
                        Text(fmtTime(tm), color = th.subText, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
          
