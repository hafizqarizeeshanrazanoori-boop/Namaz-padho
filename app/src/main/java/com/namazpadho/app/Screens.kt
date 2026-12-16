package com.namazpadho.app

import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.StarBorder
import android.view.Gravity
import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector

// Patla teer (chevron). dir: 0 = peeche, 1 = aage, 2 = neeche
@Composable
fun Chevron(color: Color, dir: Int, dim: Dp = 16.dp) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val right = if (rtl) dir == 0 else dir == 1
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val h = size.height
        val sw = 2.2.dp.toPx()
        if (dir == 2) {
            drawLine(color, Offset(w * 0.15f, h * 0.3f), Offset(w * 0.5f, h * 0.7f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(color, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.85f, h * 0.3f), strokeWidth = sw, cap = StrokeCap.Round)
        } else {
            val x1 = if (right) w * 0.3f else w * 0.7f
            val x2 = if (right) w * 0.7f else w * 0.3f
            drawLine(color, Offset(x1, h * 0.15f), Offset(x2, h * 0.5f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(color, Offset(x2, h * 0.5f), Offset(x1, h * 0.85f), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onDone()
    }
    Image(
        painter = painterResource(R.drawable.splash),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

// Apna popup box: hamesha screen ke beech mein khulta hai
@Composable
fun AppDialog(title: String, closeText: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    val th = LocalTheme.current
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val win = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            win?.setGravity(Gravity.CENTER)
            win?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        CompositionLocalProvider(LocalContentColor provides th.text) {
            Column(
                Modifier.padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(th.card)
                    .padding(24.dp)
            ) {
                Text(title, color = th.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier.fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    content()
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                    TextButton(onClick = onClose) { Text(closeText, color = th.accent) }
                }
            }
        }
    }
}

@Composable
fun DlgRow(text: String, color: Color, onClick: () -> Unit) {
    Text(
        text,
        color = color,
        fontSize = 17.sp,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 10.dp)
    )
}

@Composable
fun LoginScreen(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = th.text,
        unfocusedTextColor = th.text,
        focusedBorderColor = th.accent,
        unfocusedBorderColor = th.line,
        cursorColor = th.accent,
        focusedPlaceholderColor = th.subText,
        unfocusedPlaceholderColor = th.subText
    )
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
            OutlinedTextField(
                value = first,
                onValueChange = { first = it },
                singleLine = true,
                placeholder = { Text(L.t("first_name", lang)) },
                shape = RoundedCornerShape(30.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = last,
                onValueChange = { last = it },
                singleLine = true,
                placeholder = { Text(L.t("last_name", lang)) },
                shape = RoundedCornerShape(30.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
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
                    .background(th.accent)
                    .clickable(enabled = first.isNotBlank()) {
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

@Composable
fun PersonIcon(ring: Color, fill: Color) {
    Canvas(Modifier.size(40.dp).clip(CircleShape).border(2.dp, ring, CircleShape)) {
        drawCircle(
            fill,
            radius = size.minDimension * 0.17f,
            center = Offset(size.width / 2, size.height * 0.38f)
        )
        drawCircle(
            fill,
            radius = size.minDimension * 0.3f,
            center = Offset(size.width / 2, size.height * 0.95f)
        )
    }
}

@Composable
fun HomeScreen(app: AppState) {
    val th = LocalTheme.current
    val lang = app.lang
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var dlg by remember { mutableStateOf(0) }
    var langOpen by remember { mutableStateOf(false) }
    var askOpen by remember { mutableStateOf(false) }
    var botOpen by remember { mutableStateOf(false) }
    val keys = listOf("home", "calling_alarm", "omr_calendar", "islamic_calc", "ask")
    val icons = listOf("🏠", "⏰", "📅", "🧮", "💬")
    val title = if (tab == 1) L.t("my_calling_alarm", lang) else tabName(keys[tab], lang)
    val fullName = (app.first + " " + app.last).trim()
    // lang: 0 English, 1 Hindi, 2 Urdu, 3 Arabic, 4 Marathi, 5 Telugu, 6 Kannada, 7 Gujarati
    val followLabel = listOf(
        "Follow us", "फ़ॉलो करें", "ہمیں فالو کریں", "تابعنا",
        "फॉलो करा", "ఫాలో అవ్వండి", "ಫಾಲೋ ಮಾಡಿ", "ફોલો કરો"
    )[lang]
    val menuLabel = listOf(
        "Menu", "मेन्यू", "مینو", "القائمة",
        "मेनू", "మెనూ", "ಮೆನು", "મેનૂ"
    )[lang]
    val feedbackLabel = listOf(
        "Feedback & Contact", "फ़ीडबैक और संपर्क", "فیڈبیک اور رابطہ", "ملاحظات والتواصل",
        "अभिप्राय आणि संपर्क", "అభిప్రాయం & సంప్రదింపు", "ಪ್ರತಿಕ್ರಿಯೆ ಮತ್ತು ಸಂಪರ್ಕ", "પ્રતિભાવ અને સંપર્ક"
    )[lang]
    val botLabel = listOf(
        "Chat Bot", "चैट बॉट", "چیٹ بوٹ", "روبوت الدردشة",
        "चॅट बॉट", "చాట్ బాట్", "ಚಾಟ್ ಬಾಟ್", "ચેટ બોટ"
    )[lang]
    val close = L.t("close", lang)
    androidx.activity.compose.BackHandler(enabled = tab != 0) {
        tab = 0
    }
    LaunchedEffect(Unit) { AskNotify.start(ctx, app) }

    if (botOpen) ChatBotScreen(app) { botOpen = false } else if (askOpen) AskFullScreen(app) { askOpen = false } else
    Column(Modifier.fillMaxSize().background(th.bg).imePadding()) {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(th.bar)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tab == 0) {
                Box(Modifier.size(40.dp).clickable { dlg = 1 }) {
                    PersonIcon(th.accent, th.text)
                }
            } else {
                Box(
                    Modifier.size(40.dp).clickable { tab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Chevron(th.text, 0, 22.dp)
                }
            }
            Text(
                if (tab == 0) "NAMAZ PADHO" else title,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = th.text,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            if (tab == 0) {
                Box(
                    Modifier.size(40.dp)
                        .clip(CircleShape)
                        .border(2.dp, th.line, CircleShape)
                        .clickable { dlg = 8 },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⋮", color = th.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(Modifier.size(40.dp))
            }
        }
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> HomeContent(app)
                1 -> CallingAlarmPage(app)
                2 -> OmrCalendarPage(app)
                3 -> IslamicCalcPage(app)
                4 -> AskPage(app)
                else -> PlaceholderPage(lang)
            }
        }
        if (WindowInsets.ime.getBottom(LocalDensity.current) == 0) Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(th.bar)
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 10.dp)
        ) {
            keys.forEachIndexed { i, k ->
                val sel = tab == i
                Column(
                    Modifier.weight(1f).clickable { if (i == 4) askOpen = true else tab = i },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(54.dp).then(
                            if (sel) {
                                Modifier.background(
                                    Brush.radialGradient(
                                        listOf(
                                            th.accent.copy(alpha = 0.55f),
                                            th.accent.copy(alpha = 0.12f)
                                        )
                                    ),
                                    CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icons[i], fontSize = 24.sp)
                    }
                    Text(
                        tabName(k, lang),
                        color = if (sel) th.accent else th.subText,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.padding(horizontal = 4.dp),
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
    when (dlg) {
        1 -> AppDialog(L.t("profile", lang), close, { dlg = 0 }) {
            Text(L.t("your_name", lang), color = th.subText, fontSize = 13.sp)
            Text(
                if (fullName.isBlank()) "-" else fullName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            DlgRow("🌐  " + L.t("language", lang) + ": " + L.languages[lang], th.text) {
                langOpen = !langOpen
            }
            if (langOpen) {
                L.languages.forEachIndexed { i, n ->
                    DlgRow(
                        (if (i == lang) "✓ " else "    ") + n,
                        if (i == lang) th.accent else th.subText
                    ) { app.chooseLang(i) }
                }
            }
            DlgRow("🔗  " + followLabel, th.text) { dlg = 7 }
            DlgRow("⎋  " + tr("logout", lang), th.accent) {
                dlg = 0
                app.logout()
            }
        }
        2 -> AppDialog(L.t("theme", lang), close, { dlg = 0 }) {
            val names = listOf(L.t("theme_auto", lang)) + Themes.all.map { it.name }
            names.forEachIndexed { j, n ->
                val on = app.themeMode == j - 1
                DlgRow((if (on) "✓ " else "") + n, if (on) th.accent else th.text) {
                    app.chooseTheme(j - 1)
                }
            }
        }
        3 -> AppDialog(L.t("about", lang), close, { dlg = 0 }) {
            val about = listOf(
                """
                Assalamu Alaikum!

                Namaz Padho is a free app that reminds you of every namaz on time and makes daily religious tasks easy.

                In this app:
                • Namaz times, Sehri, Iftari and Ishraq
                • Calling Alarm: a reminder that rings like a phone call
                • Namaz notifications and azan
                • OMR Calendar: your namaz record
                • Islamic Calculation: Zakat, Ushr, Fitra, Meher and Iddat
                • Ask: questions about Islam

                Please check namaz times with your local masjid. For matters like Zakat and Iddat, consult an Aalim.

                Made by: Mr Saifi
                Suggestions or complaints: support.namazpadho@gmail.com

                Remember us in your duas. JazakAllah Khair!
                Version 1.0
                """,
                """
                अस्सलामु अलैकुम!

                नमाज़ पढ़ो एक मुफ़्त ऐप है, जो हर नमाज़ वक़्त पर याद दिलाता है और दीन के रोज़ाना काम आसान करता है।

                इस ऐप में:
                 • नमाज़ के वक़्त, सहरी, इफ़्तारी और इशराक़
                • कॉलिंग अलार्म: फ़ोन कॉल जैसा याद दिलाने वाला अलार्म
                • नमाज़ के वक़्त नोटिफ़िकेशन और अज़ान
                • OMR कैलेंडर: अपनी नमाज़ों का रिकॉर्ड
                • इस्लामी हिसाब: ज़कात, उश्र, फ़ित्रा, महर और इद्दत
                • पूछें: इस्लाम से जुड़े सवाल

                नमाज़ के वक़्त अपनी मस्जिद से मिला लें। ज़कात और इद्दत जैसे मसाइल में किसी आलिम से मशवरा करें।

                बनाने वाले: Mr Saifi
                मशवरा या शिकायत: support.namazpadho@gmail.com

                अपनी दुआओं में याद रखें। जज़ाकल्लाह ख़ैर!
                Version 1.0
                """,
                """
                السلام علیکم!

                نماز پڑھو ایک مفت ایپ ہے جو ہر نماز وقت پر یاد دلاتی ہے اور دین کے روزانہ کام آسان کرتی ہے۔

                اس ایپ میں:
                • نماز کے اوقات، سحری، افطاری اور اشراق
                • کالنگ الارم: فون کال جیسا یاد دلانے والا الارم
                • نماز کے وقت نوٹیفکیشن اور اذان
                • OMR کیلنڈر: اپنی نمازوں کا ریکارڈ
                • اسلامی حساب: زکوٰۃ، عشر، فطرہ، مہر اور عدت
                • پوچھیں: اسلام سے متعلق سوالات

                نماز کے اوقات اپنی مسجد سے ملا لیں۔ زکوٰۃ اور عدت جیسے مسائل میں کسی عالم سے مشورہ کریں۔

                بنانے والے: Mr Saifi
                مشورہ یا شکایت: support.namazpadho@gmail.com

                اپنی دعاؤں میں یاد رکھیں۔ جزاک اللہ خیر!
                Version 1.0
                """,
                """
                السلام عليكم!

                «نماز پڑھو» تطبيق مجاني يذكرك بكل صلاة في وقتها ويسهل أعمالك الدينية اليومية.

                في هذا التطبيق:
                • أوقات الصلاة والسحور والإفطار والإشراق
                • منبه الاتصال: تذكير يرن كالمكالمة
                • إشعارات الصلاة والأذان
                • تقويم OMR: سجل صلواتك
                • الحساب الإسلامي: الزكاة والعشر والفطرة والمهر والعدة
                • اسأل: أسئلة عن الإسلام

                تأكد من أوقات الصلاة مع مسجدك. وفي مسائل الزكاة والعدة استشر عالمًا.

                إعداد: Mr Saifi
                للاقتراحات والشكاوى: support.namazpadho@gmail.com

                لا تنسونا من دعائكم. جزاكم الله خيرًا!
                Version 1.0
                """,
                """
                अस्सलामु अलैकुम!

                नमाज पढो हे एक मोफत ॲप आहे, जे प्रत्येक नमाज वेळेवर आठवण करून देते आणि दीनची रोजची कामे सोपी करते.

                या ॲपमध्ये:
                • नमाजच्या वेळा, सहरी, इफ्तारी आणि इशराक
                • कॉलिंग अलार्म: फोन कॉलसारखा आठवण करून देणारा अलार्म
                • नमाजच्या वेळेची नोटिफिकेशन आणि अजान
                • OMR कॅलेंडर: तुमच्या नमाजांची नोंद
                • इस्लामी हिशोब: जकात, उश्र, फित्रा, महर आणि इद्दत
                • विचारा: इस्लामशी संबंधित प्रश्न

                नमाजच्या वेळा तुमच्या मशिदीशी जुळवून घ्या. जकात आणि इद्दत यांसारख्या मसाइलमध्ये एखाद्या आलिमचा सल्ला घ्या.

                बनवणारे: Mr Saifi
                सूचना किंवा तक्रार: support.namazpadho@gmail.com

                आमची आठवण दुआंमध्ये ठेवा. जझाकल्लाह खैर!
                Version 1.0
                """,
                """
                అస్సలాము అలైకుమ్!

                నమాజ్ పఢో అనేది ఉచిత యాప్. ఇది ప్రతి నమాజ్‌ను సమయానికి గుర్తు చేస్తుంది మరియు రోజువారీ దీన్ పనులను సులభం చేస్తుంది.

                ఈ యాప్‌లో:
                • నమాజ్ సమయాలు, సహరీ, ఇఫ్తారీ మరియు ఇష్రాక్
                • కాలింగ్ అలారం: ఫోన్ కాల్ లాగా గుర్తు చేసే అలారం
                • నమాజ్ సమయ నోటిఫికేషన్లు మరియు అజాన్
                • OMR క్యాలెండర్: మీ నమాజ్‌ల రికార్డ్
                • ఇస్లామిక్ లెక్కలు: జకాత్, ఉష్ర్, ఫిత్రా, మహర్ మరియు ఇద్దత్
                • అడగండి: ఇస్లాం గురించి ప్రశ్నలు

                నమాజ్ సమయాలను మీ మస్జిద్‌తో సరిచూసుకోండి. జకాత్, ఇద్దత్ వంటి విషయాల్లో ఒక ఆలిమ్‌ను సంప్రదించండి.

                తయారు చేసినవారు: Mr Saifi
                సూచనలు లేదా ఫిర్యాదులు: support.namazpadho@gmail.com

                మమ్మల్ని మీ దుఆల్లో గుర్తుంచుకోండి. జజాకల్లాహ్ ఖైర్!
                Version 1.0
                """,
                """
                ಅಸ್ಸಲಾಮು ಅಲೈಕುಮ್!

                ನಮಾಜ್ ಪಢೋ ಒಂದು ಉಚಿತ ಆ್ಯಪ್. ಇದು ಪ್ರತಿ ನಮಾಜ್ ಅನ್ನು ಸಮಯಕ್ಕೆ ನೆನಪಿಸುತ್ತದೆ ಮತ್ತು ದೀನ್‌ನ ದೈನಂದಿನ ಕೆಲಸಗಳನ್ನು ಸುಲಭಗೊಳಿಸುತ್ತದೆ.

                ಈ ಆ್ಯಪ್‌ನಲ್ಲಿ:
                • ನಮಾಜ್ ಸಮಯಗಳು, ಸಹರಿ, ಇಫ್ತಾರಿ ಮತ್ತು ಇಶ್ರಾಕ್
                • ಕಾಲಿಂಗ್ ಅಲಾರಂ: ಫೋನ್ ಕರೆಯಂತೆ ನೆನಪಿಸುವ ಅಲಾರಂ
                • ನಮಾಜ್ ಸಮಯದ ಅಧಿಸೂಚನೆಗಳು ಮತ್ತು ಅಜಾನ್
                • OMR ಕ್ಯಾಲೆಂಡರ್: ನಿಮ್ಮ ನಮಾಜ್‌ಗಳ ದಾಖಲೆ
                • ಇಸ್ಲಾಮಿಕ್ ಲೆಕ್ಕಾಚಾರ: ಝಕಾತ್, ಉಶ್ರ್, ಫಿತ್ರಾ, ಮಹರ್ ಮತ್ತು ಇದ್ದತ್
                • ಕೇಳಿ: ಇಸ್ಲಾಂ ಕುರಿತ ಪ್ರಶ್ನೆಗಳು

                ನಮಾಜ್ ಸಮಯಗಳನ್ನು ನಿಮ್ಮ ಮಸೀದಿಯೊಂದಿಗೆ ಹೋಲಿಸಿ ನೋಡಿ. ಝಕಾತ್ ಮತ್ತು ಇದ್ದತ್‌ನಂತಹ ವಿಷಯಗಳಲ್ಲಿ ಆಲಿಮರ ಸಲಹೆ ಪಡೆಯಿರಿ.

                ತಯಾರಿಸಿದವರು: Mr Saifi
                ಸಲಹೆ ಅಥವಾ ದೂರು: support.namazpadho@gmail.com

                ನಮ್ಮನ್ನು ನಿಮ್ಮ ದುಆಗಳಲ್ಲಿ ನೆನಪಿಡಿ. ಜಝಾಕಲ್ಲಾಹ್ ಖೈರ್!
                Version 1.0
                """,
                """
                અસ્સલામુ અલૈકુમ!

                નમાઝ પઢો એક મફત એપ છે, જે દરેક નમાઝ સમયસર યાદ અપાવે છે અને દીનના રોજિંદા કામ સરળ બનાવે છે.

                આ એપમાં:
                • નમાઝના સમય, સહરી, ઇફ્તારી અને ઇશરાક
                • કૉલિંગ એલાર્મ: ફોન કૉલ જેવું યાદ અપાવતું એલાર્મ
                • નમાઝના સમયની નોટિફિકેશન અને અઝાન
                • OMR કૅલેન્ડર: તમારી નમાઝોનો રેકોર્ડ
                • ઇસ્લામી ગણતરી: ઝકાત, ઉશ્ર, ફિત્રા, મહર અને ઇદ્દત
                • પૂછો: ઇસ્લામ વિશેના પ્રશ્નો

                નમાઝના સમય તમારી મસ્જિદ સાથે મેળવી લો. ઝકાત અને ઇદ્દત જેવા મસાઇલમાં કોઈ આલિમની સલાહ લો.

                બનાવનાર: Mr Saifi
                સૂચન કે ફરિયાદ: support.namazpadho@gmail.com

                અમને તમારી દુઆઓમાં યાદ રાખજો. જઝાકલ્લાહ ખૈર!
                Version 1.0
                """
            )
            Text(about[lang].trimIndent())
        }
        4 -> LocationDialog(app) { dlg = 0 }
        5 -> NotifSettingsDialog(app) { dlg = 0 }
        7 -> AppDialog(followLabel, close, { dlg = 0 }) {
            val socials = listOf(
                Triple("YouTube", Color(0xFFE62117), "https://www.youtube.com/@MrSaifi-f6o"),
                Triple("Instagram", Color(0xFFC13584), "https://www.instagram.com/mr_saifi124"),
                Triple("Facebook", Color(0xFF3B5998), "https://www.facebook.com/share/1CYiwFf6zE/")
            )
            socials.forEach { (name, c, url) ->
                Row(
                    Modifier.fillMaxWidth().clickable {
                        runCatching {
                            ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                        }
                    }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(c),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (name == "YouTube") "▶" else name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(name, fontSize = 18.sp)
                }
            }
        }
        8 -> AppDialog(menuLabel, close, { dlg = 0 }) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(th.line))
            Spacer(Modifier.height(6.dp))
            MenuRow(Icons.Outlined.Palette, L.t("theme", lang)) { dlg = 2 }
            MenuRow(Icons.Outlined.LocationOn, tr("location", lang)) { dlg = 4 }
            MenuRow(Icons.Outlined.Notifications, tr("notification", lang)) { dlg = 5 }
            MenuRow(Icons.Outlined.Email, feedbackLabel) {
                dlg = 0
                runCatching {
                    ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_SENDTO, android.net.Uri.parse("mailto:support.namazpadho@gmail.com?subject=Namaz%20Padho%20Feedback")))
                }
            }
            MenuRow(Icons.Outlined.SmartToy, botLabel) {
                dlg = 0
                botOpen = true
            }
            MenuRow(Icons.Outlined.Share, tr("share_app", lang)) {
                dlg = 0
                Links.share(ctx)
            }
            MenuRow(Icons.Outlined.StarBorder, tr("review", lang)) {
                dlg = 0
                Links.review(ctx)
            }
            MenuRow(Icons.Outlined.Info, L.t("about", lang)) { dlg = 3 }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(th.line))
        }
        9 -> AppDialog(feedbackLabel, close, { dlg = 0 }) {
            DlgRow(tr("feedback", lang), th.text) {
                dlg = 0
                Links.mail(ctx, "Feedback")
            }
            DlgRow(tr("contact_mail", lang), th.text) {
                dlg = 0
                Links.mail(ctx, "Contact / Suggestion")
            }
        }
        else -> {}
    }
}

@Composable
fun PlaceholderPage(lang: Int) {
    val th = LocalTheme.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            L.t("coming_soon", lang),
            color = th.accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    val th = LocalTheme.current
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = th.accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = th.text, fontSize = 18.sp)
    }
}

private fun tabName(k: String, lang: Int): String =
    if (k == "ask") {
        listOf(
            "Ask", "पूछें", "پوچھیں", "اسأل",
            "विचारा", "అడగండి", "ಕೇಳಿ", "પૂછો"
        )[lang]
    } else {
        L.t(k, lang)
    }
