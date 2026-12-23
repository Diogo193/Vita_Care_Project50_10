package pt.upca.vita_care_project5010.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.MedRepository
import pt.upca.vita_care_project5010.data.repository.ResultWrapper
import pt.upca.vita_care_project5010.data.repository.SettingsRepository
import pt.upca.vita_care_project5010.formatTime
import javax.inject.Inject

data class NextMedItem(
    val id: String,
    val name: String,
    val dose: String,
    val time: String,
    val hour: Int,
    val minute: Int
)

data class HomeViewState(
    val userName: String = "Utente",
    val nextMed: NextMedItem? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val medRepository: MedRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeViewState())
    val uiState: StateFlow<HomeViewState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            medRepository.seedIfNeeded()
        }
    }

    fun fetchHomeData() {
        settingsRepository.settings.onEach { settings ->
            _uiState.value = _uiState.value.copy(userName = settings.userName)
        }.launchIn(viewModelScope)

        medRepository.fetchUserMeds().onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    val meds = result.data ?: emptyList()
                    val next = meds.firstOrNull()?.let {
                        NextMedItem(
                            id = it.id.toString(),
                            name = it.name,
                            dose = it.quantityPerDose,
                            time = formatTime(it.hour, it.minute),
                            hour = it.hour,
                            minute = it.minute
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        nextMed = next,
                        isLoading = false
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
