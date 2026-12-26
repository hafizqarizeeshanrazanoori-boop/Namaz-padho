package com.namazpadho.app

// Kaam ke lafz se bolne wala message banata hai
object AlarmSpeak {
    private fun has(text: String, vararg keys: String): Boolean {
        val s = text.lowercase()
        return keys.any { s.contains(it) }
    }

    // "raat ka khana" -> "raat ke khane", "quran padhna" -> "quran padhne"
    private fun jod(words: List<String>): String {
        val w = words.toMutableList()
        if (w.size > 1 && w.last().lowercase() in listOf("hai", "है", "ہے")) w.removeAt(w.lastIndex)
        val last = w.last()
        val s = last.lowercase()
        val naya = when {
            s.endsWith("na") || s.endsWith("ना") || s.endsWith("نا") -> last.dropLast(if (s.endsWith("na")) 1 else 1) + (if (s.endsWith("na")) "e" else if (s.endsWith("ना")) "े" else "ے")
            s == "padhni" || s == "karni" -> last.dropLast(1) + "e"
            s == "पढ़नी" || s == "पढ़नी" || s == "करनी" -> last.dropLast(1) + "े"
            else -> last
        }
        if (naya != last) {
            for (i in 0 until w.lastIndex) {
                if (w[i].lowercase() == "ka") w[i] = "ke"
                if (w[i] == "का") w[i] = "के"
                if (w[i] == "کا") w[i] = "کے"
            }
            w[w.lastIndex] = naya
        }
        return w.joinToString(" ")
    }

    // "... का वक़्त हो गया है" wala hissa aur aakhri baat
    private fun baat(task: String): Pair<String, Int> {
        val words = task.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val kind = when {
            has(task, "namaz", "namaaz", "salah", "salat", "नमाज", "نماز") -> 1
            has(task, "dawai", "dawa", "davai", "medicine", "tablet", "दवा") -> 2
            has(task, "padhai", "padhna", "study", "पढ") -> 3
            else -> 0
        }
        val kaam = when {
            words.size > 1 -> jod(words)
            kind == 1 -> "आपकी नमाज़"
            kind == 2 -> "आपकी दवाई खाने"
            kind == 3 -> "आपकी पढ़ाई"
            words.isEmpty() -> "आपके काम"
            else -> "आपके " + jod(words)
        }
        return Pair("$kaam का वक़्त हो गया है।", kind)
    }

    // Pehla message (salam ke saath)
    fun message(name: String, task: String): String {
        val (vaqt, kind) = baat(task)
        val end = when (kind) {
            1 -> "आप अपनी नमाज़ अदा कर लें।"
            2 -> "आप अपनी दवाई खा लें।"
            3 -> "आप अपनी पढ़ाई शुरू कर लें।"
            else -> "आप अपना यह काम कर लें।"
        }
        return "अस्सलामु अलैकुम $name, $vaqt आपसे गुज़ारिश की जाती है, $end"
    }

    // Doosri baar ka message (bina salam)
    fun short(name: String, task: String): String {
        val (vaqt, kind) = baat(task)
        val end = when (kind) {
            1 -> "नमाज़ पढ़ लें।"
            2 -> "दवाई खा लें।"
            3 -> "पढ़ाई शुरू कर लें।"
            else -> "अपना यह काम कर लें।"
        }
        return "$name, क्या आप मुझे सुन रहे हैं? $vaqt बराए मेहरबानी $end"
    }
}
