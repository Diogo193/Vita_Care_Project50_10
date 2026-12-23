package pt.upca.vita_care_project5010.ui.screens.identity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import pt.upca.vita_care_project5010.data.repository.SettingsRepository
import javax.inject.Inject

data class IdentityViewState(
    val userName: String = "Maria Silva",
    val birthDate: String = "12/05/1948 [a confirmar com a ULSBE]",
    val braceletId: String = "Pulseira Vermelha - Registo BR-98472 [a confirmar com a ULSBE]",
    val snsNumber: String = "234 567 890 [a confirmar com a ULSBE]",
    val isLoading: Boolean = false
)

@HiltViewModel
class IdentityViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(IdentityViewState())
    val uiState: StateFlow<IdentityViewState> = _uiState.asStateFlow()

    init {
        settingsRepository.settings.onEach { settings ->
            _uiState.value = _uiState.value.copy(userName = settings.userName)
        }.launchIn(viewModelScope)
    }
}