package com.namazpadho.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Calendar

private val ID: Map<String, List<String>> = mapOf(
    "title" to listOf("5. Iddat (ruling)", "5. इद्दत (का हुक्म)", "5. عدت (کا حکم)", "5. العدة (الحكم)"),
    "cat" to listOf("Woman's condition / category", "औरत की हालत / कैटेगरी", "عورت کی حالت / کیٹیگری", "حالة المرأة / الفئة"),
    "date" to listOf("Date of death / talaq", "इंतक़ाल / तलाक़ की तारीख़", "انتقال / طلاق کی تاریخ", "تاريخ الوفاة / الطلاق"),
    "day" to listOf("Day", "दिन", "دن", "اليوم"),
    "month" to listOf("Month", "महीना", "مہینہ", "الشهر"),
    "year" to listOf("Year", "साल", "سال", "السنة"),
    "lunar" to listOf("This is a moon (Islamic) date", "ये चाँद की तारीख़ है", "یہ چاند کی تاریخ ہے", "هذا تاريخ هجري"),
    "lunar4" to listOf(
        "Count by the moon: 4 months 10 days from this date.",
        "चाँद के हिसाब से गिनें: इस तारीख़ से 4 महीने 10 दिन।",
        "چاند کے حساب سے گنیں: اس تاریخ سے 4 مہینے 10 دن۔",
        "احسب بالهلال: أربعة أشهر وعشرة أيام من هذا التاريخ."
    ),
    "lunar3" to listOf(
        "Count by the moon: 3 months from this date.",
        "चाँद के हिसाब से गिनें: इस तारीख़ से 3 महीने।",
        "چاند کے حساب سے گنیں: اس تاریخ سے 3 مہینے۔",
        "احسب بالهلال: ثلاثة أشهر من هذا التاريخ."
    ),
    "end_on" to listOf("Iddat ends on", "इद्दत पूरी होगी", "عدت پوری ہوگی", "تنتهي العدة في"),
    "left" to listOf("days left", "दिन बाक़ी", "دن باقی", "يوماً متبقياً"),
    "done" to listOf("Iddat is complete", "इद्दत पूरी हो चुकी है", "عدت پوری ہو چکی ہے", "انتهت العدة"),
    "ask" to listOf(
        "Please ask a trusted aalim to confirm.",
        "किसी भरोसेमंद आलिम से तस्दीक़ कर लें।",
        "کسی معتبر عالم سے تصدیق کر لیں۔",
        "يُرجى التأكد من عالم موثوق."
    )
)

private fun idt(k: String, lang: Int): String = ID[k]?.getOrNull(lang) ?: k

private val CATS: List<List<String>> = listOf(
    listOf("1. Husband's death (not pregnant)", "1. शौहर का इंतक़ाल (बग़ैर हमल)", "1. شوہر کا انتقال (بغیر حمل)", "1. وفاة الزوج (غير حامل)"),
    listOf("2. Revocable talaq (woman with haiz)", "2. तलाक़-ए-रजई (हैज़ वाली बालिग़ा)", "2. طلاقِ رجعی (حیض والی بالغہ)", "2. طلاق رجعي (بالغة تحيض)"),
    listOf("3. Baina / Mughallaza talaq (woman with haiz)", "3. तलाक़-ए-बाइना / मुग़ल्लज़ा (हैज़ वाली)", "3. طلاقِ بائن / مغلظہ (حیض والی)", "3. طلاق بائن / مغلظة (تحيض)"),
    listOf("4. Minor or aayisa (no haiz)", "4. नाबालिग़ा या आयिसा (जिसे हैज़ नहीं आता)", "4. نابالغہ یا آئسہ (جسے حیض نہیں آتا)", "4. صغيرة أو آيسة (لا تحيض)"),
    listOf("5. Pregnant (talaq or death)", "5. हामिला (गर्भवती - तलाक़ या वफ़ात)", "5. حاملہ (طلاق یا وفات)", "5. حامل (طلاق أو وفاة)"),
    listOf("6. Before consummation (talaq)", "6. ग़ैर-मदख़ूला (रुख़सती से पहले तलाक़)", "6. غیر مدخولہ (رخصتی سے پہلے طلاق)", "6. غير مدخول بها (طلاق قبل الدخول)"),
    listOf("7. Mentally impaired (matooha / majnoona)", "7. मातूहा / मजनूना (दिमाग़ी माज़ूर)", "7. معتوہہ / مجنونہ (ذہنی معذور)", "7. معتوهة / مجنونة")
)

private val HUKM: List<List<String>> = listOf(
    listOf(
        "Iddat: 4 months 10 days from the day of death. Mourning (sog) is required.",
        "इद्दत: इंतक़ाल के दिन से 4 महीने 10 दिन। इस दौरान सोग (ज़ीनत से परहेज़) ज़रूरी है।",
        "عدت: وفات کے دن سے 4 مہینے 10 دن۔ اس دوران سوگ (زینت سے پرہیز) ضروری ہے۔",
        "العدة: أربعة أشهر وعشرة أيام من يوم الوفاة، ويجب الإحداد."
    ),
    listOf(
        "Iddat: 3 complete haiz. The husband can take her back during iddat. The date cannot be fixed in advance.",
        "इद्दत: पूरे 3 हैज़। इद्दत में शौहर रुजू कर सकता है। तारीख़ पहले से तय नहीं हो सकती।",
        "عدت: پورے 3 حیض۔ عدت میں شوہر رجوع کر سکتا ہے۔ تاریخ پہلے سے طے نہیں ہو سکتی۔",
        "العدة: ثلاث حيضات كاملة. للزوج الرجعة في العدة. لا يمكن تحديد التاريخ مسبقاً."
    ),
    listOf(
        "Iddat: 3 complete haiz. No rujoo; a new nikah is needed. The date cannot be fixed in advance.",
        "इद्दत: पूरे 3 हैज़। रुजू नहीं हो सकता, नया निकाह ज़रूरी है। तारीख़ पहले से तय नहीं हो सकती।",
        "عدت: پورے 3 حیض۔ رجوع نہیں ہو سکتا، نیا نکاح ضروری ہے۔ تاریخ پہلے سے طے نہیں ہو سکتی۔",
        "العدة: ثلاث حيضات كاملة. لا رجعة، ويلزم عقد جديد. لا يمكن تحديد التاريخ مسبقاً."
    ),
    listOf(
        "Iddat: 3 months from the day of talaq.",
        "इद्दत: तलाक़ के दिन से 3 महीने।",
        "عدت: طلاق کے دن سے 3 مہینے۔",
        "العدة: ثلاثة أشهر من يوم الطلاق."
    ),
    listOf(
        "Iddat: until the child is born (or the pregnancy ends).",
        "इद्दत: बच्चा पैदा होने तक (या हमल ख़त्म होने तक)।",
        "عدت: بچہ پیدا ہونے تک (یا حمل ختم ہونے تک)۔",
        "العدة: حتى وضع الحمل."
    ),
    listOf(
        "No iddat if talaq was given before consummation (and no khalwat-e-sahiha). If khalwat-e-sahiha happened, iddat applies.",
        "रुख़सती से पहले तलाक़ (और ख़लवत-ए-सहीहा नहीं हुई) तो इद्दत नहीं। ख़लवत-ए-सहीहा हो चुकी हो तो इद्दत है।",
        "رخصتی سے پہلے طلاق (اور خلوتِ صحیحہ نہ ہوئی) تو عدت نہیں۔ خلوتِ صحیحہ ہو چکی ہو تو عدت ہے۔",
        "لا عدة إن طُلقت قبل الدخول ولا خلوة صحيحة. فإن وقعت خلوة صحيحة وجبت العدة."
    ),
    listOf(
        "The iddat depends on her condition (haiz or age).",
        "इद्दत उसकी हालत (हैज़ या उम्र) पर है।",
        "عدت اس کی حالت (حیض یا عمر) پر ہے۔",
        "تتعلق العدة بحالها (الحيض أو السن)."
    )
)

private val IDM: List<List<String>> = listOf(
    listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    listOf("जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"),
    listOf("جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون", "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"),
    listOf("يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
)

@Composable
private fun IdBox(text: String, modifier: Modifier, onClick: () -> Unit) {
    val t = LocalTheme.current
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, t.line, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        BasicText(text + "  ▾", style = TextStyle(color = t.text, fontSize = 15.sp))
    }
}

@Composable
private fun IdListDialog(title: String, items: List<String>, onPick: (Int) -> Unit, onClose: () -> Unit) {
    val t = LocalTheme.current
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.line, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            BasicText(title, style = TextStyle(color = t.text, fontSize = 18.sp, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                items.forEachIndexed { i, s ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(i) }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        BasicText(s, style = TextStyle(color = t.text, fontSize = 16.sp))
                    }
                }
            }
        }
    }
}

@Composable
fun IddatCard(app: AppState) {
    val t = LocalTheme.current
    val lang = app.lang
    val now = remember { Calendar.getInstance() }

    var cat by remember { mutableStateOf(0) }
    var year by remember { mutableStateOf(now.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(now.get(Calendar.MONTH) + 1) }
    var day by remember { mutableStateOf(now.get(Calendar.DAY_OF_MONTH)) }
    var lunar by remember { mutableStateOf(false) }
    var dlg by remember { mutableStateOf(0) }

    val first = Calendar.getInstance().apply { clear(); set(year, month - 1, 1) }
    val dim = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val shownDay = minOf(day, dim)

    val dated = cat == 0 || cat == 3

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(t.card)
            .border(1.dp, t.line, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        BasicText(idt("title", lang), style = TextStyle(color = t.text, fontSize = 20.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
        Spacer(Modifier.height(12.dp))

        BasicText(idt("cat", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
        Spacer(Modifier.height(6.dp))
        IdBox(CATS[cat][lang], Modifier.fillMaxWidth()) { dlg = 1 }

        if (dated) {
            Spacer(Modifier.height(14.dp))
            BasicText(idt("date", lang), style = TextStyle(color = t.subText, fontSize = 13.sp, fontWeight = FontWeight.Medium))
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IdBox(shownDay.toString(), Modifier.weight(1f)) { dlg = 2 }
                IdBox(IDM[lang][month - 1], Modifier.weight(1.6f)) { dlg = 3 }
                IdBox(year.toString(), Modifier.weight(1.2f)) { dlg = 4 }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.clickable { lunar = !lunar },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (lunar) t.accent else Color.Transparent)
                        .border(1.dp, t.accent, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (lunar) BasicText("✓", style = TextStyle(color = t.onAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.width(8.dp))
                BasicText(idt("lunar", lang), style = TextStyle(color = t.text, fontSize = 14.sp))
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, t.line, RoundedCornerShape(10.dp))
        ) {
            Box(Modifier.width(5.dp).height(IntrinsicSize.Max).fillMaxHeight().background(t.accent))
            Column(Modifier.padding(12.dp)) {
                BasicText(HUKM[cat][lang], style = TextStyle(color = t.text, fontSize = 15.sp, lineHeight = 22.sp))

                if (dated) {
                    Spacer(Modifier.height(8.dp))
                    if (lunar) {
                        BasicText(
                            idt(if (cat == 0) "lunar4" else "lunar3", lang),
                            style = TextStyle(color = t.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        )
                    } else {
                        val start = Calendar.getInstance().apply { clear(); set(year, month - 1, shownDay) }
                        val end = start.clone() as Calendar
                        if (cat == 0) {
                            end.add(Calendar.DAY_OF_YEAR, 129)
                        } else {
                            end.add(Calendar.MONTH, 3)
                            end.add(Calendar.DAY_OF_YEAR, -1)
                        }
                        val td = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        val left = ((end.timeInMillis - td.timeInMillis) / 86400000L).toInt()
                        val endTxt = end.get(Calendar.DAY_OF_MONTH).toString() + " " +
                                IDM[lang][end.get(Calendar.MONTH)] + " " + end.get(Calendar.YEAR)
                        BasicText(
                            idt("end_on", lang) + ": " + endTxt,
                            style = TextStyle(color = t.accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(4.dp))
                        BasicText(
                            if (left >= 0) left.toString() + " " + idt("left", lang) else idt("done", lang),
                            style = TextStyle(color = t.text, fontSize = 14.sp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                BasicText(idt("ask", lang), style = TextStyle(color = t.subText, fontSize = 12.sp))
            }
        }
    }

    when (dlg) {
        1 -> IdListDialog(idt("cat", lang), CATS.map { it[lang] }, { cat = it; dlg = 0 }, { dlg = 0 })
        2 -> IdListDialog(idt("day", lang), (1..dim).map { it.toString() }, { day = it + 1; dlg = 0 }, { dlg = 0 })
        3 -> IdListDialog(idt("month", lang), IDM[lang], { month = it + 1; dlg = 0 }, { dlg = 0 })
        4 -> IdListDialog(idt("year", lang), (2000..2040).map { it.toString() }, { year = 2000 + it; dlg = 0 }, { dlg = 0 })
    }
}
