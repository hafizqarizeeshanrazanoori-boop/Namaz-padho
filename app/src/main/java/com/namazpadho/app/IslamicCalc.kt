package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val extra = mapOf(
    "updated" to listOf("Last update", "आख़िरी अपडेट", "آخری اپڈیٹ", "آخر تحديث", "शेवटचे अपडेट", "చివరి అప్‌డేట్", "ಕೊನೆಯ ಅಪ್‌ಡೇಟ್", "છેલ્લું અપડેટ"),
        "days_ago" to listOf("days ago", "दिन पहले", "دن پہلے", "أيام مضت", "दिवसांपूर्वी", "రోజుల క్రితం", "ದಿನಗಳ ಹಿಂದೆ", "દિવસ પહેલાં"),
    "confirm_rate" to listOf(
        "Please confirm the rate once in your own area.",
        "अपने इलाक़े से एक मरतबा रेट कन्फ़र्म कर लें।",
        "اپنے علاقے سے ایک مرتبہ ریٹ کنفرم کر لیں۔",
        "يرجى التأكد من السعر في منطقتك مرة واحدة.",
        "आपल्या भागात एकदा दर तपासून घ्या.",
        "మీ ప్రాంతంలో ఒకసారి ధరను నిర్ధారించుకోండి.",
        "ನಿಮ್ಮ ಪ್ರದೇಶದಲ್ಲಿ ಒಮ್ಮೆ ದರವನ್ನು ಖಚಿತಪಡಿಸಿಕೊಳ್ಳಿ.",
        "તમારા વિસ્તારમાં એક વાર ભાવની ખાતરી કરી લો."
    )
)

private fun ct(k: String, lang: Int): String =
    if (k == "today") L.t("today", lang)
    else extra[k]?.getOrNull(lang) ?: tr("ic_" + k, lang)

private fun num(s: String): Double = s.replace(",", ".").toDoubleOrNull() ?: 0.0

private fun fmt(d: Double): String = String.format(java.util.Locale.US, "%.2f", d)

private fun show(d: Double): String =
    if (d % 1.0 == 0.0) d.toLong().toString() else fmt(d)

@Composable
private fun CalcCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val t = LocalTheme.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(t.card)
            .border(1.dp, t.line, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        BasicText(title, style = TextStyle(color = t.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val t = LocalTheme.current
    Column(modifier) {
        Row(Modifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                label,
                modifier = Modifier.weight(1f),
                style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            )
            if (trailing != null) trailing()
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, t.line, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = t.text, fontSize = 17.sp),
                cursorBrush = SolidColor(t.accent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }
    }
}

@Composable
private fun ResultBox(text: String, modifier: Modifier = Modifier) {
    val t = LocalTheme.current
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, t.line, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val empty = text.none { it in '1'..'9' }
        BasicText(if (empty) "Result" else text, style = TextStyle(color = if (empty) t.subText else t.text, fontSize = 17.sp))
    }
}

@Composable
private fun SyncChip(text: String, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, t.accent, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        BasicText(text, style = TextStyle(color = t.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun DateNote(place: String, date: String, lang: Int) {
    if (date.isEmpty()) return
    val t = LocalTheme.current
    val d = Rates.daysAgo(date)
    val col = when {
        d < 0 -> t.subText
        d <= 1 -> Color(0xFF2E9E5B)
        d <= 3 -> Color(0xFFE08A00)
        else -> Color(0xFFD64545)
    }
    val ago = if (d == 0) ct("today", lang) else if (d > 0) d.toString() + " " + ct("days_ago", lang) else ""
    val txt = ct("updated", lang) + ": " +
        (if (place.isNotEmpty()) place + " · " else "") + date +
        (if (ago.isNotEmpty()) " (" + ago + ")" else "")
    Spacer(Modifier.height(8.dp))
    BasicText(txt, style = TextStyle(color = col, fontSize = 12.sp, fontWeight = FontWeight.Medium))
}

@Composable
private fun Picker(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val t = LocalTheme.current
    var open by remember { mutableStateOf(false) }
    Column {
        BasicText(label, style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, t.line, RoundedCornerShape(10.dp))
                .clickable { open = !open }
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            BasicText(options[selected] + "  ▾", style = TextStyle(color = t.text, fontSize = 17.sp))
        }
        if (open) {
            options.forEachIndexed { i, o ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(i); open = false }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    BasicText(o, style = TextStyle(color = t.text, fontSize = 16.sp))
                }
            }
        }
    }
}

@Composable
fun IslamicCalcPage(app: AppState) {
    val t = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var syncMsg by remember { mutableStateOf("") }

    var zAmt by remember { mutableStateOf("") }
    var zRate by remember { mutableStateOf("2.5") }

    var uCrop by remember { mutableStateOf("") }
    var uType by remember { mutableStateOf(0) }

    var fPersons by remember { mutableStateOf("1") }
    var fWeight by remember { mutableStateOf("2.047") }
    var wTxt by remember { mutableStateOf(show(Rates.wheatPerKg)) }

    var mGram by remember { mutableStateOf("33") }
    var sTxt by remember { mutableStateOf(show(Rates.silverPerGram)) }

    fun doSync() {
        scope.launch {
            val ok = Rates.sync(ctx)
            if (ok) {
                wTxt = show(Rates.wheatPerKg)
                sTxt = show(Rates.silverPerGram)
                syncMsg = ""
            } else {
                syncMsg = ct("sync_no", lang)
            }
        }
    }

    LaunchedEffect(Unit) {
        Rates.load(ctx)
        wTxt = show(Rates.wheatPerKg)
        sTxt = show(Rates.silverPerGram)
        doSync()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(t.bg)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
    ) {
        CalcCard("1. " + ct("zakat", lang)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Field(ct("amount", lang), zAmt, { zAmt = it }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                ResultBox("= " + fmt(num(zAmt) * num(zRate) / 100), Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Field(ct("rate", lang), zRate, { zRate = it }, Modifier.fillMaxWidth(0.5f))
        }

        CalcCard("2. " + ct("ushr", lang)) {
            val factor = if (uType == 0) 0.10 else 0.05
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Field(ct("crop", lang), uCrop, { uCrop = it }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                ResultBox("= " + fmt(num(uCrop) * factor) + " kg", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Picker(
                ct("irrig", lang),
                listOf(ct("rain", lang), ct("paid", lang)),
                uType
            ) { uType = it }
        }

        CalcCard("3. " + ct("fitra", lang)) {
            Row(Modifier.fillMaxWidth()) {
                Field(ct("persons", lang), fPersons, { fPersons = it }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Field(
                    ct("wheat_rate", lang), wTxt,
                    { wTxt = it; Rates.wheatPerKg = num(it) },
                    Modifier.weight(1f),
                    trailing = { SyncChip(ct("sync", lang)) { doSync() } }
                )
            }
            DateNote(Rates.wheatPlace, Rates.wheatDate, lang)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Field(ct("weight", lang), fWeight, { fWeight = it }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                ResultBox(
                    "= " + fmt(num(fPersons) * num(fWeight) * Rates.wheatPerKg),
                    Modifier.weight(1f)
                )
            }
        }

               BasicText(
            ct("confirm_rate", lang),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            style = TextStyle(color = Color(0xFFE08A00), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        )
        CalcCard("4. " + ct("meher", lang)) {
            Row(Modifier.fillMaxWidth()) {
                Field(ct("silver", lang), mGram, { mGram = it }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Field(
                    ct("silver_rate", lang), sTxt,
                    { sTxt = it; Rates.silverPerGram = num(it) },
                    Modifier.weight(1f),
                    trailing = { SyncChip(ct("sync", lang)) { doSync() } }
                )
            }
            DateNote("", Rates.silverDate, lang)
            Spacer(Modifier.height(12.dp))
            ResultBox(
                ct("result", lang) + ": " + fmt(num(mGram) * Rates.silverPerGram),
                Modifier.fillMaxWidth()
            )
        }

        IddatCard(app)
        if (syncMsg.isNotEmpty()) {
            Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                BasicText(syncMsg, style = TextStyle(color = t.subText, fontSize = 13.sp))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
