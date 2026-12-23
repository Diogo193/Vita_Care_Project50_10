package pt.upca.vita_care_project5010.ui.screens.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.SettingsRepository
import javax.inject.Inject

data class WelcomeViewState(
    val fontScale: Float = 1.0f,
    val isAudioEnabled: Boolean = false,
    val isCompleted: Boolean = false
)

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeViewState())
    val uiState: StateFlow<WelcomeViewState> = _uiState.asStateFlow()

    init {
        settingsRepository.settings.onEach { settings ->
            _uiState.value = _uiState.value.copy(
                fontScale = settings.fontScale,
                isAudioEnabled = settings.isAudioEnabled,
                isCompleted = settings.isOnboarded
            )
        }.launchIn(viewModelScope)
    }

    fun updateFontScale(scale: Float) {
        viewModelScope.launch { settingsRepository.updateFontScale(scale) }
    }

    fun toggleAudio(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.toggleAudio(enabled) }
    }

    fun completeWelcome() {
        viewModelScope.launch { settingsRepository.setOnboarded(true) }
    }
}
