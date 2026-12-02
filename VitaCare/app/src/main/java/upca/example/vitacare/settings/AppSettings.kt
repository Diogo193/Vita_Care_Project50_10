package upca.example.vitacare.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { System, Light, Dark }

/**
 * Definições da app guardadas no próprio telemóvel (SharedPreferences).
 * Os valores são StateFlow para o ecrã reagir logo; os Receivers (alarmes) leem-nos sem precisar de UI.
 */
object AppSettings {

    private const val FILE = "vitacare_settings"
    private var prefs: SharedPreferences? = null

    private val _fontScale = MutableStateFlow(1.0f)
    val fontScale: StateFlow<Float> = _fontScale.asStateFlow()

    private val _theme = MutableStateFlow(ThemeMode.System)
    val theme: StateFlow<ThemeMode> = _theme.asStateFlow()

    private val _speechRate = MutableStateFlow(0.9f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _remindersEnabled = MutableStateFlow(true)
    val remindersEnabled: StateFlow<Boolean> = _remindersEnabled.asStateFlow()

    private val _snoozeMinutes = MutableStateFlow(10)
    val snoozeMinutes: StateFlow<Int> = _snoozeMinutes.asStateFlow()

    /** Chamado uma vez no arranque da app (VitaCareApp). Também é seguro chamar nos Receivers. */
    @Synchronized
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = p
        _fontScale.value = p.getFloat("fontScale", 1.0f)
        _theme.value = ThemeMode.entries.getOrElse(p.getInt("theme", 0)) { ThemeMode.System }
        _speechRate.value = p.getFloat("speechRate", 0.9f)
        _remindersEnabled.value = p.getBoolean("remindersEnabled", true)
        _snoozeMinutes.value = p.getInt("snoozeMinutes", 10)
    }

    fun setFontScale(value: Float) {
        _fontScale.value = value
        prefs?.edit()?.putFloat("fontScale", value)?.apply()
    }

    fun setTheme(mode: ThemeMode) {
        _theme.value = mode
        prefs?.edit()?.putInt("theme", mode.ordinal)?.apply()
    }

    fun setSpeechRate(value: Float) {
        _speechRate.value = value
        prefs?.edit()?.putFloat("speechRate", value)?.apply()
    }

    fun setRemindersEnabled(value: Boolean) {
        _remindersEnabled.value = value
        prefs?.edit()?.putBoolean("remindersEnabled", value)?.apply()
    }

    fun setSnoozeMinutes(value: Int) {
        _snoozeMinutes.value = value
        prefs?.edit()?.putInt("snoozeMinutes", value)?.apply()
    }
}
