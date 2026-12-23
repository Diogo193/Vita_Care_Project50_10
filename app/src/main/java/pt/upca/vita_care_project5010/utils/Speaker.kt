package pt.upca.vita_care_project5010.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class Speaker(ctx: Context) {
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx) { s ->
            if (s == TextToSpeech.SUCCESS) {
                tts?.language = Locale.forLanguageTag("pt-PT")
                ready = true
            }
        }
    }

    fun speak(t: String, slow: Boolean = false) {
        if (!ready) return
        tts?.setSpeechRate(if (slow) 0.6f else 0.9f)
        tts?.speak(t, TextToSpeech.QUEUE_FLUSH, null, "vc")
    }

    fun shutdown() { tts?.stop(); tts?.shutdown() }
}