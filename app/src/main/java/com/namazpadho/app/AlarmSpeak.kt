package com.namazpadho.app

// Kaam ke lafz se bolne wala message banata hai
object AlarmSpeak {
    private fun has(text: String, vararg keys: String): Boolean {
        val s = text.lowercase()
        return keys.any { s.contains(it) }
    }

    // Pehla message (salam ke saath)
    fun message(name: String, task: String): String {
        val t = task.trim()
        val hi = "अस्सलामु अलैकुम $name, "
        return when {
            has(t, "namaz", "namaaz", "salah", "salat", "नमाज", "نماز") ->
                hi + "आपकी नमाज़ का वक़्त हो गया है। आपसे गुज़ारिश की जाती है, आप अपनी नमाज़ अदा कर लें।"
            has(t, "dawai", "dawa", "davai", "medicine", "tablet", "दवा") ->
                hi + "आपकी दवाई खाने का वक़्त हो गया है। आपसे गुज़ारिश की जाती है, आप अपनी दवाई खा लें।"
            has(t, "padhai", "padhna", "study", "पढ") ->
                hi + "आपकी पढ़ाई का वक़्त हो गया है। आपसे गुज़ारिश की जाती है, आप अपनी पढ़ाई शुरू कर लें।"
            else ->
                hi + "आपके $t का वक़्त हो गया है। आपसे गुज़ारिश की जाती है, आप अपना यह काम कर लें।"
        }
    }

    // Doosri baar ka message (bina salam)
    fun short(name: String, task: String): String {
        val t = task.trim()
        return when {
            has(t, "namaz", "namaaz", "salah", "salat", "नमाज", "نماز") ->
                "$name, क्या आप मुझे सुन रहे हैं? आपकी नमाज़ का वक़्त हो गया है। बराए मेहरबानी नमाज़ पढ़ लें।"
            has(t, "dawai", "dawa", "davai", "medicine", "tablet", "दवा") ->
                "$name, क्या आप मुझे सुन रहे हैं? आपकी दवाई खाने का वक़्त हो गया है। बराए मेहरबानी दवाई खा लें।"
            has(t, "padhai", "padhna", "study", "पढ") ->
                "$name, क्या आप मुझे सुन रहे हैं? आपकी पढ़ाई का वक़्त हो गया है। बराए मेहरबानी पढ़ाई शुरू कर लें।"
            else ->
                "$name, क्या आप मुझे सुन रहे हैं? आपके $t का वक़्त हो गया है। बराए मेहरबानी अपना यह काम कर लें।"
        }
    }
}
