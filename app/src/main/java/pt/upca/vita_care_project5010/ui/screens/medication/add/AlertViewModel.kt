package pt.upca.vita_care_project5010.ui.screens.medication.add

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class AlertViewState(
    val medName: String = "",
    val duplicateIngredient: String = ""
)

@HiltViewModel
class AlertViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(AlertViewState())
    val uiState: StateFlow<AlertViewState> = _uiState.asStateFlow()

    fun setAlertDetails(medName: String, duplicateIngredient: String) {
        _uiState.value = AlertViewState(medName = medName, duplicateIngredient = duplicateIngredient)
    }
}
