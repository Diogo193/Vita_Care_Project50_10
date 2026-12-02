package upca.example.vitacare

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import upca.example.vitacare.settings.AppSettings
import java.util.Locale

/**
 * Leitura em voz alta (RF08 / RNF02) com o motor de voz do Android (funciona sem internet se a
 * voz portuguesa estiver instalada). Substitui o antigo Toast que só simulava o áudio.
 *
 * [nowSpeaking] guarda o texto que está a ser lido, para cada botão saber se é ele que está ativo.
 */
class Speaker(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingText: String? = null
    private var counter = 0

    @Volatile
    private var currentId: String? = null

    private val _nowSpeaking = MutableStateFlow<String?>(null)
    val nowSpeaking: StateFlow<String?> = _nowSpeaking.asStateFlow()

    private val _voiceMissing = MutableStateFlow(false)
    val voiceMissing: StateFlow<Boolean> = _voiceMissing.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            val engine = tts
            if (status != TextToSpeech.SUCCESS || engine == null) {
                _voiceMissing.value = true
                _nowSpeaking.value = null
                return@TextToSpeech
            }

            var result = engine.setLanguage(PT)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                result = engine.setLanguage(Locale.forLanguageTag("pt-BR"))
            }
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                _voiceMissing.value = true
                _nowSpeaking.value = null
                return@TextToSpeech
            }

            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) = finish(utteranceId)

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) = finish(utteranceId)

                override fun onStop(utteranceId: String?, interrupted: Boolean) = finish(utteranceId)
            })
            ready = true
            pendingText?.let {
                pendingText = null
                speak(it)
            }
        }
    }

    private fun finish(utteranceId: String?) {
        // Só limpa se for a leitura atual (uma leitura nova interrompe a anterior e dispara onStop dela).
        if (utteranceId == currentId) _nowSpeaking.value = null
    }

    fun speak(text: String) {
        if (_voiceMissing.value) return
        _nowSpeaking.value = text
        val engine = tts
        if (engine == null || !ready) {
            pendingText = text // o motor ainda está a arrancar
            return
        }
        engine.setSpeechRate(AppSettings.speechRate.value) // velocidade escolhida nas Definições
        val id = "vitacare-${++counter}"
        currentId = id
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() {
        pendingText = null
        currentId = null
        tts?.stop()
        _nowSpeaking.value = null
    }

    /** Toque no botão: se já está a ler este texto, pára; senão, lê. */
    fun toggle(text: String) {
        if (_nowSpeaking.value == text) stop() else speak(text)
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
