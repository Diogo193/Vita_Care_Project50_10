package pt.upca.vita_care_project5010.ui.screens.communication

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class CommunicationViewState(
    val tips: List<String> = listOf(
        "Explique claramente as perguntas que preparou.",
        "Diga sempre ao profissional de saúde se não compreendeu alguma explicação.",
        "Comunique alergias conhecidas a medicamentos ou alimentos.",
        "Informe sobre quaisquer alterações recentes na sua saúde ou novos sintomas."
    ),
    val isLoading: Boolean = false
)

@HiltViewModel
class CommunicationViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(CommunicationViewState())
    val uiState: StateFlow<CommunicationViewState> = _uiState.asStateFlow()
}
