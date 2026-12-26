package pt.upca.vita_care_project5010.ui.screens.medication

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.MedRepository
import pt.upca.vita_care_project5010.data.repository.ResultWrapper
import pt.upca.vita_care_project5010.notifications.Reminders
import javax.inject.Inject

data class UserMedItem(
    val id: Long = 0,
    val medicationId: String = "",
    val name: String = "",
    val ingredients: List<String> = emptyList(),
    val quantityPerDose: String = "1 comprimido",
    val daysOfWeek: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val hour: Int = 8,
    val minute: Int = 0,
    val reminderStatus: String = "SCHEDULED",
    val lastTakenAt: Long? = null
)

data class MedsViewState(
    val meds: List<UserMedItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MedsViewModel @Inject constructor(
    private val medRepository: MedRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedsViewState())
    val uiState: StateFlow<MedsViewState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    fun fetchMeds() {
        fetchJob?.cancel()
        fetchJob = medRepository.fetchUserMeds().onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    val items = (result.data ?: emptyList()).map {
                        UserMedItem(
                            id = it.id,
                            medicationId = it.medicationId,
                            name = it.name,
                            ingredients = it.ingredients,
                            quantityPerDose = it.quantityPerDose,
                            daysOfWeek = it.daysOfWeek,
                            hour = it.hour,
                            minute = it.minute,
                            reminderStatus = it.reminderStatus.name,
                            lastTakenAt = it.lastTakenAt
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        meds = items,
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

    fun markTaken(id: Long) {
        viewModelScope.launch {
            medRepository.markTaken(id)
            val updated = medRepository.getUserMedById(id)
            if (updated != null) {
                Reminders.cancel(context, updated)
                Reminders.schedule(context, updated)
            }
        }
    }

    fun updateUserMed(
        id: Long,
        quantityPerDose: String,
        hour: Int,
        minute: Int,
        daysOfWeek: List<Int>
    ) {
        viewModelScope.launch {
            val current = medRepository.getUserMedById(id) ?: return@launch
            Reminders.cancel(context, current)
            val updated = current.copy(
                quantityPerDose = quantityPerDose.trim().ifBlank { current.quantityPerDose },
                hour = hour,
                minute = minute,
                daysOfWeek = if (daysOfWeek.isEmpty()) current.daysOfWeek else daysOfWeek.sorted(),
                reminderStatus = pt.upca.vita_care_project5010.data.model.ReminderStatus.SCHEDULED,
                postponedUntilAt = null
            )
            medRepository.updateUserMed(updated)
            Reminders.schedule(context, updated)
        }
    }

    fun removeMed(id: Long) {
        viewModelScope.launch {
            val med = medRepository.getUserMedById(id)
            if (med != null) {
                Reminders.cancel(context, med)
            }
            medRepository.removeUserMed(id)
        }
    }
}
