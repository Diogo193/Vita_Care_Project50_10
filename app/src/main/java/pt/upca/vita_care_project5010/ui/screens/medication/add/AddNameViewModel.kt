package pt.upca.vita_care_project5010.ui.screens.medication.add

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.model.UserMed
import pt.upca.vita_care_project5010.data.repository.MedRepository
import pt.upca.vita_care_project5010.notifications.Reminders
import javax.inject.Inject

data class AddNameViewState(
    val medicationId: String = "",
    val name: String = "",
    val quantityPerDose: String = "1 comprimido",
    val daysOfWeek: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val hour: Int = 8,
    val minute: Int = 0,
    val duplicateIngredientFound: String? = null,
    val isSaved: Boolean = false
)

@HiltViewModel
class AddNameViewModel @Inject constructor(
    private val medRepository: MedRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddNameViewState())
    val uiState: StateFlow<AddNameViewState> = _uiState.asStateFlow()

    fun initMedication(medicationId: String, name: String) {
        viewModelScope.launch {
            val medInfo = medRepository.getMedicationById(medicationId)
            val medName = if (name.isNotBlank()) name else (medInfo?.name ?: "")
            _uiState.value = _uiState.value.copy(
                medicationId = medicationId,
                name = medName
            )
        }
    }

    fun updateDose(dose: String) {
        _uiState.value = _uiState.value.copy(quantityPerDose = dose)
    }

    fun updateTime(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(hour = hour, minute = minute)
    }

    fun toggleDay(day: Int) {
        val currentDays = _uiState.value.daysOfWeek.toMutableList()
        if (currentDays.contains(day)) {
            if (currentDays.size > 1) currentDays.remove(day)
        } else {
            currentDays.add(day)
        }
        _uiState.value = _uiState.value.copy(daysOfWeek = currentDays.sorted())
    }

    fun saveUserMed() {
        val state = _uiState.value
        viewModelScope.launch {
            val medInfo = medRepository.getMedicationById(state.medicationId)
            val duplicate = if (medInfo != null) medRepository.findDuplicateIngredient(medInfo) else null

            val userMed = UserMed(
                medicationId = state.medicationId,
                name = state.name.ifBlank { medInfo?.name ?: "Medicamento" },
                ingredients = medInfo?.ingredients ?: emptyList(),
                quantityPerDose = state.quantityPerDose,
                daysOfWeek = state.daysOfWeek,
                hour = state.hour,
                minute = state.minute,
                alarmRequestCode = (state.medicationId.hashCode() + state.hour * 60 + state.minute)
            )

            val newId = medRepository.addUserMed(userMed)
            val savedUserMed = userMed.copy(id = newId)

            // Schedule notification/alarm for this userMed
            Reminders.schedule(context, savedUserMed)

            _uiState.value = _uiState.value.copy(
                duplicateIngredientFound = duplicate,
                isSaved = true
            )
        }
    }
}
