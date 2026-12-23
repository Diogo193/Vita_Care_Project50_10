package pt.upca.vita_care_project5010.ui.screens.medication.remind

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.MedRepository
import javax.inject.Inject

data class RemindViewState(
    val userMedId: Long = 0,
    val name: String = "",
    val quantityPerDose: String = "1 comprimido",
    val hour: Int = 8,
    val minute: Int = 0,
    val isHandled: Boolean = false
)

@HiltViewModel
class RemindViewModel @Inject constructor(
    private val medRepository: MedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemindViewState())
    val uiState: StateFlow<RemindViewState> = _uiState.asStateFlow()

    fun loadRemindData(id: String) {
        val longId = id.toLongOrNull() ?: return
        viewModelScope.launch {
            val userMed = medRepository.getUserMedById(longId)
            if (userMed != null) {
                _uiState.value = RemindViewState(
                    userMedId = userMed.id,
                    name = userMed.name,
                    quantityPerDose = userMed.quantityPerDose,
                    hour = userMed.hour,
                    minute = userMed.minute
                )
            }
        }
    }

    fun markTaken() {
        val id = _uiState.value.userMedId
        if (id == 0L) return
        viewModelScope.launch {
            medRepository.markTaken(id)
            _uiState.value = _uiState.value.copy(isHandled = true)
        }
    }

    fun snooze() {
        val id = _uiState.value.userMedId
        if (id == 0L) return
        viewModelScope.launch {
            medRepository.snoozeUserMed(id, minutes = 10)
            _uiState.value = _uiState.value.copy(isHandled = true)
        }
    }
}
