package com.namazpadho.app

import android.content.Context
import android.media.AudioAttributes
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
    // Sirf call screen ke liye: awaaz call wale rasta se jaye
    fun sayInCall(text: String, lang: Int) {
        tts?.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        say(text, lang)
    }
        // Call mein do message: pehla, thoda gap, phir doosra
    fun sayTwiceInCall(first: String, second: String, lang: Int) {
        sayInCall(first, lang)
        tts?.playSilentUtterance(1500, TextToSpeech.QUEUE_ADD, "gap")
        tts?.speak(second, TextToSpeech.QUEUE_ADD, null, "namaz2")
    }
    fun stop() {
        tts?.stop()
        tts?.shutdown()
    }
}
