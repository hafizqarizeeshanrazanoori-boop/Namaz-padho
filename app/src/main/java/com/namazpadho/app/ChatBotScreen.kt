package com.namazpadho.app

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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Bhasha: 0 English, 1 Hindi, 2 Urdu, 3 Arabic
private class Tx(val en: String, val hi: String, val ur: String, val ar: String) {
    fun at(l: Int) = when (l) { 1 -> hi; 2 -> ur; 3 -> ar; else -> en }
    fun all() = listOf(en, hi, ur, ar)
}
private class Opt(val title: Tx, val answer: Tx)
private class Topic(val title: Tx, val intro: Tx, val opts: List<Opt>)
private class Chip(val label: Tx, val go: () -> Unit)

private val soon = Tx("Coming soon", "जल्द आ रहा है", "جلد آ رہا ہے", "قريباً")
private val choose = Tx("Choose one:", "एक चुनें:", "ایک منتخب کریں:", "اختر واحداً:")
private val backTx = Tx("Back to list", "सूची पर वापस", "فہرست پر واپس", "العودة للقائمة")
private val hint = Tx("Type your question...", "अपना सवाल लिखें...", "اپنا سوال لکھیں...", "اكتب سؤالك...")
private val notFound = Tx(
    "I could not find this. Please choose from the list:",
    "यह मुझे नहीं मिला। कृपया लिस्ट से चुनें:",
    "یہ نہیں ملا۔ براہ کرم فہرست سے منتخب کریں:",
    "لم أجد ذلك. اختر من القائمة:"
)

private fun welcome(n: String) = Tx(
    "Assalamu Alaikum $n, what would you like to know?",
    "अस्सलामु अलैकुम $n, किस बारे में जानना है?",
    "السلام علیکم $n، کس بارے میں جاننا ہے؟",
    "السلام عليكم $n، عن ماذا تريد أن تعرف؟"
)

private val topics = listOf(
    Topic(Tx("Home", "होम", "ہوم", "الرئيسية"), choose, listOf(
        Opt(Tx("Menu", "मेन्यू", "مینو", "القائمة"),
            Tx("Tap the three dots on Home to open the Menu: Theme, Location, Notification, Feedback & Contact, Chat Bot, Share App, Review App and About.",
                "होम पर तीन डॉट दबाने से मेन्यू खुलता है: थीम, लोकेशन, नोटिफ़िकेशन, फ़ीडबैक और संपर्क, चैट बॉट, शेयर ऐप, रिव्यू ऐप और अबाउट।",
                "ہوم پر تین نقطوں پر ٹیپ کریں تو مینو کھلتا ہے: تھیم، لوکیشن، نوٹیفکیشن، فیڈبیک اور رابطہ، چیٹ بوٹ، ایپ شیئر کریں، ریویو اور ایپ کے بارے میں۔",
                "اضغط على النقاط الثلاث في الرئيسية لفتح القائمة: المظهر، الموقع، الإشعارات، الملاحظات والتواصل، روبوت الدردشة، مشاركة التطبيق، تقييم التطبيق وحول التطبيق.")),
        Opt(Tx("Profile", "प्रोफ़ाइल", "پروفائل", "الملف الشخصي"),
            Tx("Tap the profile icon on the top left of Home to see your name, change language, open Follow us or log out.",
                "होम पर ऊपर बाईं तरफ़ प्रोफ़ाइल आइकन दबाएँ। यहाँ आपका नाम, भाषा बदलना, फ़ॉलो करें और लॉग आउट मिलता है।",
                "ہوم پر اوپر بائیں طرف پروفائل آئیکن پر ٹیپ کریں۔ یہاں آپ کا نام، زبان بدلنا، ہمیں فالو کریں اور لاگ آؤٹ ملتا ہے۔",
                "اضغط على أيقونة الملف الشخصي أعلى يسار الرئيسية لترى اسمك، وتغيّر اللغة، وتفتح «تابعنا» أو تسجّل الخروج.")),
        Opt(Tx("Farz Times", "फ़र्ज़ टाइम", "فرض اوقات", "أوقات الفرائض"),
            Tx("Shows the five namaz with their start and end time. Start is in green and End is in orange.",
                "पाँच नमाज़ों का शुरू और ख़त्म होने का वक़्त दिखता है। शुरू हरे और ख़त्म नारंगी रंग में है।",
                "پانچ نمازوں کے شروع اور ختم ہونے کا وقت دکھاتا ہے۔ شروع سبز اور ختم نارنجی رنگ میں ہے۔",
                "يعرض الصلوات الخمس مع وقت البداية والنهاية. البداية باللون الأخضر والنهاية باللون البرتقالي.")),
        Opt(Tx("Other Times", "अदर टाइम", "دیگر اوقات", "أوقات أخرى"),
            Tx("Shows Sehri, Ishraq, Chasht, Zawal and Iftari times.",
                "सहरी, इशराक़, चाश्त, ज़वाल और इफ़्तारी के वक़्त दिखते हैं।",
                "سحری، اشراق، چاشت، زوال اور افطاری کے اوقات دکھاتا ہے۔",
                "يعرض أوقات السحور والإشراق والضحى والزوال والإفطار.")),
        Opt(Tx("Date", "तारीख़", "تاریخ", "التاريخ"),
            Tx("The date changes every 2 seconds between the English date and the Urdu Hijri date.",
                "तारीख़ हर 2 सेकंड में अंग्रेज़ी और उर्दू हिजरी के बीच बदलती रहती है।",
                "تاریخ ہر 2 سیکنڈ میں انگریزی اور اردو ہجری کے درمیان بدلتی رہتی ہے۔",
                "يتبدل التاريخ كل ثانيتين بين التاريخ الميلادي والتاريخ الهجري."))
    )),
    Topic(Tx("Calling Alarm", "कॉलिंग अलार्म", "کالنگ الارم", "منبه الاتصال"), choose, listOf(
        Opt(Tx("Alarm card", "अलार्म कार्ड", "الارم کارڈ", "بطاقة المنبه"),
            Tx("Each card shows the time, days and task word, with a switch to turn it on or off.",
                "हर कार्ड पर समय, दिन और काम का शब्द दिखता है, और चालू/बंद करने का स्विच होता है।",
                "ہر کارڈ پر وقت، دن اور کام کا لفظ نظر آتا ہے، اور چالو/بند کرنے کا سوئچ ہوتا ہے۔",
                "تعرض كل بطاقة الوقت والأيام وكلمة المهمة، مع مفتاح للتشغيل أو الإيقاف.")),
        Opt(Tx("+ button and Edit page", "+ बटन और एडिट पेज", "+ بٹن اور ایڈٹ پیج", "زر + وصفحة التعديل"),
            Tx("The + button opens the edit page: set Time, Name, one task word, Repeat days, Vibrate and Snooze.",
                "+ बटन से एडिट पेज खुलता है: समय, नाम, एक काम का शब्द, दोहराने के दिन, वाइब्रेट और स्नूज़ तय करें।",
                "+ بٹن سے ایڈٹ پیج کھلتا ہے: وقت، نام، کام کا ایک لفظ، دہرانے کے دن، وائبریٹ اور سنوز طے کریں۔",
                "يفتح زر + صفحة التعديل: حدد الوقت والاسم وكلمة مهمة واحدة وأيام التكرار والاهتزاز والغفوة.")),
        Opt(Tx("Call screen", "कॉल स्क्रीन", "کال اسکرین", "شاشة الاتصال"),
            Tx("At alarm time your phone rings like a call. Answer it and the reminder message is spoken to you.",
                "अलार्म के वक़्त फ़ोन कॉल की तरह बजता है। Answer करने पर याद दिलाने वाला मैसेज बोलकर सुनाया जाता है।",
                "الارم کے وقت فون کال کی طرح بجتا ہے۔ جواب دینے پر یاد دہانی کا پیغام بول کر سنایا جاتا ہے۔",
                "عند وقت المنبه يرن الهاتف كمكالمة. عند الرد يُنطق لك رسالة التذكير."))
    )),
    Topic(Tx("OMR Calendar", "OMR कैलेंडर", "OMR کیلنڈر", "تقويم OMR"), choose, listOf(
        Opt(Tx("English / Urdu calendar", "अंग्रेज़ी / उर्दू कैलेंडर", "انگریزی / اردو کیلنڈر", "التقويم الميلادي / الهجري"),
            Tx("You can switch between the English calendar and the Urdu Hijri calendar.",
                "आप अंग्रेज़ी कैलेंडर और उर्दू हिजरी कैलेंडर के बीच बदल सकते हैं।",
                "آپ انگریزی کیلنڈر اور اردو ہجری کیلنڈر کے درمیان بدل سکتے ہیں۔",
                "يمكنك التبديل بين التقويم الميلادي والتقويم الهجري.")),
        Opt(Tx("Date match button", "तारीख़ मिलान बटन", "تاریخ ملان بٹن", "زر مطابقة التاريخ"),
            Tx("Pick a date, then tap the button next to the month title to see the same date in the other calendar.",
                "कोई तारीख़ चुनें, फिर महीने के नाम के पास वाला बटन दबाएँ। दूसरे कैलेंडर में वही तारीख़ दिखेगी।",
                "کوئی تاریخ چنیں، پھر مہینے کے نام کے پاس والا بٹن دبائیں۔ دوسرے کیلنڈر میں وہی تاریخ نظر آئے گی۔",
                "اختر تاريخاً ثم اضغط الزر بجانب اسم الشهر لترى التاريخ نفسه في التقويم الآخر.")),
        Opt(Tx("Namaz record circles", "नमाज़ रिकॉर्ड के गोले", "نماز ریکارڈ کے دائرے", "دوائر سجل الصلاة"),
            Tx("The circles on each date show which namaz you prayed.",
                "हर तारीख़ पर बने गोले दिखाते हैं कि आपने कौन-सी नमाज़ पढ़ी।",
                "ہر تاریخ پر بنے دائرے دکھاتے ہیں کہ آپ نے کون سی نماز پڑھی۔",
                "تُظهر الدوائر على كل تاريخ أي صلاة صليتها.")),
        Opt(Tx("Yes / No reminder", "हाँ / ना रिमाइंडर", "ہاں / نہیں ریمائنڈر", "تذكير نعم / لا"),
            Tx("A notification asks if you prayed. Tap Yes or No and your record is updated.",
                "नोटिफ़िकेशन पूछता है कि नमाज़ पढ़ी या नहीं। हाँ या ना दबाएँ, आपका रिकॉर्ड बदल जाएगा।",
                "نوٹیفکیشن پوچھتا ہے کہ نماز پڑھی یا نہیں۔ ہاں یا نہیں دبائیں، آپ کا ریکارڈ بدل جائے گا۔",
                "يسألك الإشعار هل صليت. اضغط نعم أو لا وسيتحدث سجلك."))
    )),
    Topic(Tx("Islamic Calculation", "इस्लामी हिसाब", "اسلامی حساب", "الحساب الإسلامي"), choose, listOf(
        Opt(Tx("Zakat", "ज़कात", "زکوٰۃ", "الزكاة"),
            Tx("Calculates your Zakat. The rates can be edited.",
                "आपकी ज़कात निकालता है। रेट बदले जा सकते हैं।",
                "آپ کی زکوٰۃ نکالتا ہے۔ ریٹ بدلے جا سکتے ہیں۔",
                "يحسب زكاتك. يمكن تعديل الأسعار.")),
        Opt(Tx("Ushr", "उश्र", "عشر", "العشر"),
            Tx("Calculates Ushr on your farm produce.",
                "खेती की पैदावार पर उश्र निकालता है।",
                "کھیتی کی پیداوار پر عشر نکالتا ہے۔",
                "يحسب العشر على محصولك الزراعي.")),
        Opt(Tx("Fitra", "फ़ित्रा", "فطرہ", "الفطرة"),
            Tx("Calculates Fitra for each person.",
                "हर शख़्स का फ़ित्रा निकालता है।",
                "ہر شخص کا فطرہ نکالتا ہے۔",
                "يحسب الفطرة لكل شخص.")),
        Opt(Tx("Meher", "महर", "مہر", "المهر"),
            Tx("Calculates Meher with the silver rate. The default is 33 gram of silver.",
                "चाँदी के रेट से महर निकालता है। डिफ़ॉल्ट 33 ग्राम चाँदी है।",
                "چاندی کے ریٹ سے مہر نکالتا ہے۔ ڈیفالٹ 33 گرام چاندی ہے۔",
                "يحسب المهر بسعر الفضة. الافتراضي 33 غراماً من الفضة.")),
        Opt(Tx("Iddat", "इद्दत", "عدت", "العدة"),
            Tx("Calculates the Iddat period.",
                "इद्दत की मुद्दत निकालता है।",
                "عدت کی مدت نکالتا ہے۔",
                "يحسب مدة العدة."))
    )),
    Topic(Tx("Ask", "पूछें", "پوچھیں", "اسأل"), choose, listOf(
        Opt(Tx("Ask a question", "सवाल पूछना", "سوال پوچھنا", "طرح سؤال"),
            Tx("Open Ask and type your question about Islam. It is sent for Islamic scholar approval.",
                "पूछें पेज खोलकर इस्लाम से जुड़ा सवाल लिखें। वो आलिम की मंज़ूरी के लिए भेज दिया जाता है।",
                "پوچھیں پیج کھول کر اسلام سے متعلق سوال لکھیں۔ وہ عالم کی منظوری کے لیے بھیج دیا جاتا ہے۔",
                "افتح صفحة اسأل واكتب سؤالك عن الإسلام. يُرسل لموافقة العالم.")),
        Opt(Tx("How approval works", "अप्रूवल कैसे होता है", "منظوری کیسے ہوتی ہے", "كيف تتم الموافقة"),
            Tx("An answer is prepared and an Islamic scholar approves it before you see it.",
                "जवाब तैयार होता है और आलिम के अप्रूव करने के बाद ही आपको दिखता है।",
                "جواب تیار ہوتا ہے اور عالم کے منظور کرنے کے بعد ہی آپ کو نظر آتا ہے۔",
                "يُجهَّز الجواب ولا يظهر لك إلا بعد أن يعتمده العالم.")),
        Opt(Tx("Answer notification", "जवाब की नोटिफ़िकेशन", "جواب کی نوٹیفکیشن", "إشعار الجواب"),
            Tx("When your answer is approved you get a notification, even if the app is closed.",
                "जवाब अप्रूव होते ही नोटिफ़िकेशन आती है, ऐप बंद हो तब भी।",
                "جواب منظور ہوتے ہی نوٹیفکیشن آتا ہے، ایپ بند ہو تب بھی۔",
                "يصلك إشعار فور اعتماد الجواب، حتى لو كان التطبيق مغلقاً."))
    )),
    Topic(
        Tx("Approving Ulama", "अप्रूव करने वाले उलमा", "منظور کرنے والے علماء", "العلماء المعتمدون"),
        Tx("These Ulama approve our masail:", "ये उलमा हमारे मसाइल को अप्रूव करने वाले हैं:",
            "یہ علماء ہمارے مسائل کو منظور کرنے والے ہیں:", "هؤلاء العلماء يعتمدون مسائلنا:"),
        listOf(
            Opt(Tx("Maulana Zeeshan", "मौलाना ज़ीशान", "مولانا ذیشان", "مولانا ذيشان"), soon),
            Opt(Tx("Maulana Arif", "मौलाना आरिफ़", "مولانا عارف", "مولانا عارف"), soon)
        )
    ),
    Topic(
        Tx("Who is Mr Saifi", "मिस्टर सैफ़ी कौन हैं", "مسٹر سیفی کون ہیں", "من هو مستر سيفي"),
        soon, emptyList()
    )
)

@Composable
fun ChatBotScreen(app: AppState, onBack: () -> Unit) {
    val th = LocalTheme.current
    val lang = app.lang
    val focus = LocalFocusManager.current
    val fullName = (app.first + " " + app.last).trim()
    val msgs = remember { mutableStateListOf(false to welcome(fullName)) }
    var cur by remember { mutableStateOf(-1) }
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val title = Tx("Chat Bot", "चैट बॉट", "چیٹ بوٹ", "روبوت الدردشة")

    androidx.activity.compose.BackHandler(onBack = onBack)
    LaunchedEffect(msgs.size, cur) { listState.animateScrollToItem(msgs.size) }

    fun openTopic(i: Int) {
        cur = i
        msgs.add(false to topics[i].intro)
    }
    fun pickTopic(i: Int) {
        msgs.add(true to topics[i].title)
        if (topics[i].opts.isEmpty()) {
            msgs.add(false to soon)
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
        msgs.add(true to Tx(q, q, q, q))
        val s = q.lowercase()
        if (s.length >= 2) {
            val ti = topics.indexOfFirst { t -> t.title.all().any { it.lowercase().contains(s) } }
            if (ti >= 0) {
                if (topics[ti].opts.isEmpty()) {
                    msgs.add(false to soon)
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
