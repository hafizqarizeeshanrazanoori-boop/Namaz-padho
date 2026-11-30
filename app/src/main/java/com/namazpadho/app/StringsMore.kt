package com.namazpadho.app

object More {
    val data: Map<String, List<String>> = mapOf(
        "notification" to listOf("Notification", "नोटिफिकेशन", "نوٹیفکیشن", "الإشعارات"),
        "location" to listOf("Location", "लोकेशन", "مقام", "الموقع"),
        "feedback" to listOf("Feedback", "फ़ीडबैक", "فیڈ بیک", "ملاحظات"),
        "contact_mail" to listOf(
            "Contact: Send Mail & Suggestion",
            "संपर्क: मेल भेजें और सुझाव",
            "رابطہ: میل بھیجیں اور تجاویز",
            "تواصل: أرسل بريداً واقتراحاً"
        ),
        "share_app" to listOf("Share App", "ऐप शेयर करें", "ایپ شیئر کریں", "مشاركة التطبيق"),
        "review" to listOf("Review App", "ऐप को रेटिंग दें", "ایپ کا ریویو دیں", "قيّم التطبيق"),
        "logout" to listOf("Log out", "लॉग आउट", "لاگ آؤٹ", "تسجيل الخروج"),
        "choose_city" to listOf("Choose City", "शहर चुनें", "شہر منتخب کریں", "اختر المدينة"),
        "my_location" to listOf("My Location (GPS)", "मेरी लोकेशन (GPS)", "میری لوکیشن (GPS)", "موقعي (GPS)"),
        "location_denied" to listOf(
            "Location permission not given",
            "लोकेशन की इजाज़त नहीं मिली",
            "لوکیشن کی اجازت نہیں ملی",
            "لم يتم منح إذن الموقع"
        ),
        "soon_note" to listOf(
            "This feature is coming soon",
            "यह फ़ीचर जल्द आ रहा है",
            "یہ فیچر جلد آ رہا ہے",
            "هذه الميزة قادمة قريباً"
        ),
        "farz" to listOf("Farz", "फ़र्ज़", "فرض", "الفرض"),
        "other_times" to listOf("Other Times", "दूसरे वक़्त", "دوسرے اوقات", "أوقات أخرى")
    )
}

fun tr(key: String, lang: Int): String =
    More.data[key]?.getOrNull(lang) ?: L.t(key, lang)
