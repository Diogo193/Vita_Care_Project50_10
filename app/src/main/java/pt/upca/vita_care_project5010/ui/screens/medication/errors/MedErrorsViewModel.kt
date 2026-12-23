package pt.upca.vita_care_project5010.ui.screens.medication.errors

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ErrorTopic(
    val title: String,
    val description: String,
    val advice: String
)

data class MedErrorsViewState(
    val topics: List<ErrorTopic> = listOf(
        ErrorTopic(
            title = "Dose Duplicada",
            description = "Tomar o mesmo medicamento duas vezes sem querer.",
            advice = "Nunca tome uma dose dupla para compensar. Se tiver dúvidas, ligue para o SNS 24 (808 24 24 24)."
        ),
        ErrorTopic(
            title = "Confusão de Caixas",
            description = "Confundir caixas com aspeto semelhante.",
            advice = "Guarde os medicamentos nas caixas originais e utilize os lembretes da aplicação para confirmar o nome."
        ),
        ErrorTopic(
            title = "Esquecimento de Toma",
            description = "Esquecer de tomar o medicamento no horário programado.",
            advice = "Se passar pouco tempo, tome assim que se lembrar. Se estiver perto da próxima toma, espere e não duplique."
        ),
        ErrorTopic(
            title = "O que fazer perante suspeita de erro?",
            description = "Sinais invulgares ou suspeita de engano na toma.",
            advice = "Mantenha a calma, não provoque o vómito e contacte imediatamente o 112 ou o CIAV (800 250 250) / SNS 24."
        )
    ),
    val isLoading: Boolean = false
)

@HiltViewModel
class MedErrorsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(MedErrorsViewState())
    val uiState: StateFlow<MedErrorsViewState> = _uiState.asStateFlow()
}
