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

data class DoseTime(val hour: Int, val minute: Int = 0)

/** Opções do passo 2. [times] são as horas sugeridas, que o utente pode mudar. */
enum class Frequency(val title: String, val subtitle: String, val times: List<DoseTime>) {
    ONCE("1 vez por dia", "De manhã", listOf(DoseTime(8))),
    TWICE("2 vezes por dia", "De manhã e à noite", listOf(DoseTime(8), DoseTime(20))),
    THREE("3 vezes por dia", "Manhã, tarde e noite", listOf(DoseTime(8), DoseTime(14), DoseTime(20))),
    CUSTOM("Escolher as horas", "Pode juntar as horas que quiser", listOf(DoseTime(8)))
}

data class AddNameViewState(
    val step: Int = 2,
    val medicationId: String = "",
    val name: String = "",
    val quantityPerDose: String = "1 comprimido",
    val daysOfWeek: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val frequency: Frequency = Frequency.ONCE,
    val times: List<DoseTime> = Frequency.ONCE.times,
    val existingTimes: List<DoseTime> = emptyList(),
    val duplicateIngredientFound: String? = null,
    val isSaving: Boolean = false,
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
            val existing = medRepository.getUserMedsByMedication(medicationId)
            _uiState.value = _uiState.value.copy(
                medicationId = medicationId,
                name = medName,
                existingTimes = existing.map { DoseTime(it.hour, it.minute) }
            )
        }
    }

    fun goToStep(step: Int) {
        _uiState.value = _uiState.value.copy(step = step)
    }

    fun selectFrequency(frequency: Frequency) {
        _uiState.value = _uiState.value.copy(frequency = frequency, times = frequency.times)
    }

    fun updateDose(dose: String) {
        _uiState.value = _uiState.value.copy(quantityPerDose = dose)
    }

    fun updateTime(index: Int, hour: Int, minute: Int) {
        val times = _uiState.value.times.toMutableList()
        times[index] = DoseTime(hour, minute)
        _uiState.value = _uiState.value.copy(times = times)
    }

    fun addTime() {
        val times = _uiState.value.times
        val next = DoseTime((times.last().hour + 4) % 24, times.last().minute)
        _uiState.value = _uiState.value.copy(times = times + next)
    }

    fun removeTime(index: Int) {
        val times = _uiState.value.times
        if (times.size > 1) {
            _uiState.value = _uiState.value.copy(times = times.filterIndexed { i, _ -> i != index })
        }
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

    /** [confirmed] é true depois de o utente ler o aviso e carregar em «Percebi». */
    fun saveUserMed(confirmed: Boolean = false) {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return
        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val medInfo = medRepository.getMedicationById(state.medicationId)
            // O aviso aparece antes de gravar qualquer coisa
            val duplicate = if (medInfo != null) medRepository.findDuplicateIngredient(medInfo) else null
            if (duplicate != null && !confirmed) {
                _uiState.value = _uiState.value.copy(
                    duplicateIngredientFound = duplicate,
                    isSaving = false
                )
                return@launch
            }

            // Não repetir uma hora que este remédio já tem
            val existing = medRepository.getUserMedsByMedication(state.medicationId)
                .map { DoseTime(it.hour, it.minute) }

            state.times.distinct().filterNot { it in existing }.forEach { time ->
                val userMed = UserMed(
                    medicationId = state.medicationId,
                    name = state.name.ifBlank { medInfo?.name ?: "Medicamento" },
                    ingredients = medInfo?.ingredients ?: emptyList(),
                    quantityPerDose = state.quantityPerDose,
                    daysOfWeek = state.daysOfWeek,
                    hour = time.hour,
                    minute = time.minute,
                    alarmRequestCode = (state.medicationId.hashCode() + time.hour * 60 + time.minute)
                )
                val newId = medRepository.addUserMed(userMed)
                Reminders.schedule(context, userMed.copy(id = newId))
            }

            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }
}
