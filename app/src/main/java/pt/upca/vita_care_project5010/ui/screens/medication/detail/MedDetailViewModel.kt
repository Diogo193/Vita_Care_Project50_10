package pt.upca.vita_care_project5010.ui.screens.medication.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.MedRepository
import pt.upca.vita_care_project5010.utils.Speaker
import javax.inject.Inject

data class MedDetailInfo(
    val id: String = "",
    val name: String = "",
    val ingredients: List<String> = emptyList(),
    val strength: String = "",
    val pharmaceuticalForm: String = "",
    val purpose: String = "",
    val howToTake: String = "",
    val storage: String = "",
    val disposal: String = "",
    val leafletInfo: String = ""
)

data class MedDetailViewState(
    val medInfo: MedDetailInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MedDetailViewModel @Inject constructor(
    private val medRepository: MedRepository,
    private val speaker: Speaker
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedDetailViewState())
    val uiState: StateFlow<MedDetailViewState> = _uiState.asStateFlow()

    fun fetchDetail(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val med = medRepository.getMedicationById(id)
            if (med != null) {
                _uiState.value = _uiState.value.copy(
                    medInfo = MedDetailInfo(
                        id = med.id,
                        name = med.name,
                        ingredients = med.ingredients,
                        strength = med.strength,
                        pharmaceuticalForm = med.pharmaceuticalForm,
                        purpose = med.purpose,
                        howToTake = med.howToTake,
                        storage = med.storage,
                        disposal = med.disposal,
                        leafletInfo = med.leafletInfo
                    ),
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Medicamento não encontrado na base local."
                )
            }
        }
    }

    fun speakMedicationDetails() {
        val info = _uiState.value.medInfo ?: return
        val text = buildString {
            append("Medicamento ${info.name}. ")
            if (info.ingredients.isNotEmpty()) {
                append("Princípios ativos: ${info.ingredients.joinToString(", ")}. ")
            }
            if (info.purpose.isNotBlank()) {
                append("Para que serve: ${info.purpose}. ")
            }
            if (info.howToTake.isNotBlank()) {
                append("Como tomar: ${info.howToTake}. ")
            }
            if (info.storage.isNotBlank()) {
                append("Conservação: ${info.storage}. ")
            }
            if (info.disposal.isNotBlank()) {
                append("Eliminação: ${info.disposal}.")
            }
        }
        speaker.speak(text)
    }
}
