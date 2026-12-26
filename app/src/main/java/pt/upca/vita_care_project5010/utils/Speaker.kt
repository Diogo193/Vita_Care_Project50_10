package pt.upca.vita_care_project5010.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class Speaker(ctx: Context) {
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val ptLocale = Locale("pt", "PT")
                val result = tts?.setLanguage(ptLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.getDefault()
                }
                ready = true
            }
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        if (!ready || text.isBlank()) return
        tts?.stop()
        tts?.setSpeechRate(if (slow) 0.65f else 0.85f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "vc_${System.currentTimeMillis()}")
    }

    fun stop() {
        if (ready) {
            tts?.stop()
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        ready = false
    }
}