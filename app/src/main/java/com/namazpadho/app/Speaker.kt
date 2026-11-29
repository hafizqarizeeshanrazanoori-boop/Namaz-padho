package com.namazpadho.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class Speaker(context: Context) {
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
    }

    fun say(text: String, lang: Int) {
        if (!ready) return
        val locale = when (lang) {
            1 -> Locale("hi", "IN")
            2 -> Locale("ur", "PK")
            3 -> Locale("ar")
            else -> Locale("en", "IN")
        }
        val r = tts?.setLanguage(locale)
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale("hi", "IN"))
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "namaz")
    }

    fun stop() {
        tts?.stop()
        tts?.shutdown()
    }
}
