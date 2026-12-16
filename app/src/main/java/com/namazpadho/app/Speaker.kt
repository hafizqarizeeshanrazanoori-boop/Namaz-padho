package com.namazpadho.app

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class Speaker(context: Context) {
    private var ready = false
    private var tts: TextToSpeech? = null
    private var pending: (() -> Unit)? = null
    private var onDone: (() -> Unit)? = null
    private val main = Handler(Looper.getMainLooper())

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                main.post {
                    pending?.invoke()
                    pending = null
                }
            }
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {}
            override fun onDone(id: String?) { finished(id) }
            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) { finished(id) }
        })
    }

    private fun finished(id: String?) {
        if (id == "namaz2") {
            main.postDelayed({
                onDone?.invoke()
                onDone = null
            }, 800)
        }
    }

    private fun runWhenReady(job: () -> Unit) {
        if (ready) job() else pending = job
    }

    private fun setLang(lang: Int) {
        val locale = when (lang) {
            1 -> Locale("hi", "IN")
            2 -> Locale("ur", "PK")
            3 -> Locale("ar")
            4 -> Locale("mr", "IN")
            5 -> Locale("te", "IN")
            6 -> Locale("kn", "IN")
            7 -> Locale("gu", "IN")
            else -> Locale("en", "IN")
        }
        val r = tts?.setLanguage(locale)
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale("hi", "IN"))
        }
    }

    fun say(text: String, lang: Int) {
        runWhenReady {
            setLang(lang)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "namaz")
        }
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

    // Call mein do message: pehla, thoda gap, phir doosra. Poora bolke done() chalta hai
    fun sayTwiceInCall(first: String, second: String, lang: Int, done: (() -> Unit)? = null) {
        onDone = done
        runWhenReady {
            tts?.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setLang(lang)
            tts?.speak(first, TextToSpeech.QUEUE_FLUSH, null, "namaz1")
            tts?.playSilentUtterance(1500, TextToSpeech.QUEUE_ADD, "gap")
            tts?.speak(second, TextToSpeech.QUEUE_ADD, null, "namaz2")
        }
    }

    fun stop() {
        onDone = null
        pending = null
        main.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
    }
}
