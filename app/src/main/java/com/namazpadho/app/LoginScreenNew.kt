package com.namazpadho.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object NameCheck {
    private const val VOWELS = "aeiouyAEIOUY"

    private fun isMark(c: Char): Boolean {
        val ty = Character.getType(c)
        return ty == Character.NON_SPACING_MARK.toInt() ||
                ty == Character.COMBINING_SPACING_MARK.toInt() ||
                ty == Character.ENCLOSING_MARK.toInt()
    }

    fun valid(s: String): Boolean {
        val t = s.trim()
        if (t.length < 2) return false
        for (c in t) {
            val ok = c.isLetter() || isMark(c) || c == ' ' || c == '.' || c == '\'' || c == '-'
            if (!ok) return false
        }
        val letters = t.filter { it.isLetter() }
        if (letters.length < 2) return false

        // Ek hi akshar 3 ya zyada baar lagatar
        var run = 1
        for (i in 1 until letters.length) {
            if (letters[i].lowercaseChar() == letters[i - 1].lowercaseChar()) {
                run++
                if (run >= 3) return false
            } else {
                run = 1
            }
        }

        // English naam mein 3 ya zyada akshar hon to kam se kam ek swar chahiye
        val allLatin = letters.all { it in 'a'..'z' || it in 'A'..'Z' }
        val okWord = t.lowercase().replace(".", "").trim() in setOf("mr", "mrs", "ms", "dr", "md", "mst", "sk", "sr", "jr", "st")
        if (allLatin && !okWord && letters.none { it in VOWELS }) return false
        return true
    }
}

private val WRONG = listOf(
    "Please write a correct name",
    "कृपया सही नाम लिखें",
    "براہ کرم صحیح نام لکھیں",
    "يرجى كتابة اسم صحيح"
)
private val HINT1 = listOf("Mr", "मिस्टर", "مسٹر", "السيد")
private val HINT2 = listOf("Saifi", "सैफ़ी", "سیفی", "سيفي")

@Composable
private fun NameBox(label: String, hint: String, value: String, wrong: String, onChange: (String) -> Unit) {
    val th = LocalTheme.current
    val shown = value.isNotBlank()
    val ok = NameCheck.valid(value)
    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = th.text,
        unfocusedTextColor = th.text,
        focusedBorderColor = th.accent,
        unfocusedBorderColor = th.line,
        cursorColor = th.accent,
        focusedPlaceholderColor = th.subText,
        unfocusedPlaceholderColor = th.subText
    )
    Text(
        label,
        color = th.subText,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
    )
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        placeholder = { Text(hint) },
        trailingIcon = {
            if (shown) {
                Text(if (ok) "✅" else "❌", fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
            }
        },
        shape = RoundedCornerShape(30.dp),
        colors = colors,
        modifier = Modifier.fillMaxWidth()
    )
    if (shown && !ok) {
        Text(
            wrong,
            color = Color(0xFFD32F2F),
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 12.dp, top = 4.dp)
        )
    }
}

@Composable
fun LoginScreenNew(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }
    val ready = NameCheck.valid(first) && NameCheck.valid(last)

    Box(Modifier.fillMaxSize().background(th.bg)) {
        Column(
            Modifier.fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            Text("🕌", fontSize = 64.sp)
            Text("NAMAZ", color = th.text, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            Text("PADHO", color = th.accent, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier.clip(RoundedCornerShape(30.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(30.dp))
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            ) {
                Text(L.t("assalamu", lang), color = th.text, fontSize = 20.sp)
            }
            Spacer(Modifier.height(28.dp))

            Column(Modifier.fillMaxWidth()) {
                NameBox(L.t("first_name", lang), HINT1[lang], first, WRONG[lang]) { first = it }
                Spacer(Modifier.height(14.dp))
                NameBox(L.t("last_name", lang), HINT2[lang], last, WRONG[lang]) { last = it }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(th.card)
                    .border(1.dp, th.line, RoundedCornerShape(30.dp))
                    .clickable { open = true }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    L.languages[lang],
                    color = th.text,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
                Chevron(th.subText, 2, 18.dp)
            }
            Spacer(Modifier.height(32.dp))
            Box(
                Modifier.align(Alignment.End)
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(if (ready) th.accent else th.accent.copy(alpha = 0.35f))
                    .clickable(enabled = ready) {
                        app.login(first.trim(), last.trim())
                    },
                contentAlignment = Alignment.Center
            ) {
                Chevron(th.onAccent, 1, 28.dp)
            }
        }
    }
    if (open) {
        AppDialog(L.t("language", lang), L.t("close", lang), { open = false }) {
            L.languages.forEachIndexed { i, n ->
                DlgRow(
                    (if (i == lang) "✓ " else "") + n,
                    if (i == lang) th.accent else th.text
                ) {
                    app.chooseLang(i)
                    open = false
                }
            }
        }
    }
}
