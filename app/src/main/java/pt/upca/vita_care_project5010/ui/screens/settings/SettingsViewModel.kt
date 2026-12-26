package pt.upca.vita_care_project5010.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.model.UserMedDao
import pt.upca.vita_care_project5010.data.repository.SettingsRepository
import pt.upca.vita_care_project5010.notifications.Reminders
import javax.inject.Inject

data class SettingsViewState(
    val fontScale: Float = 1.0f,
    val isAudioEnabled: Boolean = false,
    val isRemindersEnabled: Boolean = true,
    val userName: String = "Utente"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val userMedDao: UserMedDao,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsViewState())
    val uiState: StateFlow<SettingsViewState> = _uiState.asStateFlow()

    init {
        settingsRepository.settings.onEach { settings ->
            _uiState.value = SettingsViewState(
                fontScale = settings.fontScale,
                isAudioEnabled = settings.isAudioEnabled,
                isRemindersEnabled = settings.isRemindersEnabled,
                userName = settings.userName
            )
        }.launchIn(viewModelScope)
    }

    fun updateFontScale(scale: Float) {
        viewModelScope.launch { settingsRepository.updateFontScale(scale) }
    }

    fun toggleAudio(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.toggleAudio(enabled) }
    }

    fun toggleReminders(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.toggleReminders(enabled)
            val meds = userMedDao.getAll().first()
            for (med in meds) {
                Reminders.cancel(context, med)
                if (enabled) {
                    Reminders.schedule(context, med)
                }
            }
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch { settingsRepository.updateUserName(name) }
    }
}
