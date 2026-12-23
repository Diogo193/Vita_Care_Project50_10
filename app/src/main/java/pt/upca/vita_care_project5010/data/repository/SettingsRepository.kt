package pt.upca.vita_care_project5010.data.repository

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class UserSettings(
    val fontScale: Float = 1.0f,
    val isAudioEnabled: Boolean = false,
    val isRemindersEnabled: Boolean = true,
    val isOnboarded: Boolean = false,
    val userName: String = "Maria Silva",
    val medicationDbVersion: Int = 0
)

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("vitacare_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(
        UserSettings(
            fontScale = prefs.getFloat("fontScale", 1.0f),
            isAudioEnabled = prefs.getBoolean("isAudioEnabled", false),
            isRemindersEnabled = prefs.getBoolean("isRemindersEnabled", true),
            isOnboarded = prefs.getBoolean("isOnboarded", false),
            userName = prefs.getString("userName", "Maria Silva") ?: "Maria Silva",
            medicationDbVersion = prefs.getInt("medication_db_version", 0)
        )
    )
    val settings: Flow<UserSettings> = _settings.asStateFlow()

    suspend fun updateFontScale(scale: Float) = withContext(Dispatchers.IO) {
        prefs.edit { putFloat("fontScale", scale) }
        _settings.value = _settings.value.copy(fontScale = scale)
    }

    suspend fun toggleAudio(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.edit { putBoolean("isAudioEnabled", enabled) }
        _settings.value = _settings.value.copy(isAudioEnabled = enabled)
    }

    suspend fun toggleReminders(enabled: Boolean) = withContext(Dispatchers.IO) {
        prefs.edit { putBoolean("isRemindersEnabled", enabled) }
        _settings.value = _settings.value.copy(isRemindersEnabled = enabled)
    }

    suspend fun setOnboarded(onboarded: Boolean) = withContext(Dispatchers.IO) {
        prefs.edit { putBoolean("isOnboarded", onboarded) }
        _settings.value = _settings.value.copy(isOnboarded = onboarded)
    }

    suspend fun updateUserName(name: String) = withContext(Dispatchers.IO) {
        prefs.edit { putString("userName", name) }
        _settings.value = _settings.value.copy(userName = name)
    }

    fun getMedicationDbVersion(): Int = prefs.getInt("medication_db_version", 0)

    suspend fun updateMedicationDbVersion(version: Int) = withContext(Dispatchers.IO) {
        prefs.edit { putInt("medication_db_version", version) }
        _settings.value = _settings.value.copy(medicationDbVersion = version)
    }
}
