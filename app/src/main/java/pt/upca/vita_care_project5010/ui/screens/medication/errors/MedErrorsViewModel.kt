package pt.upca.vita_care_project5010.ui.screens.medication.errors

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.upca.vita_care_project5010.utils.Speaker
import javax.inject.Inject

data class ErrorTopic(
    val id: String,
    val title: String,
    val description: String,
    val advice: String,
    val isUrgent: Boolean = false
)

data class MedErrorsViewState(
    val topics: List<ErrorTopic> = defaultErrorTopics(),
    val note: String = "Este conteúdo é educativo e não substitui a orientação do médico, enfermeiro ou farmacêutico. A aplicação não faz diagnósticos nem sugere alterações de doses [a confirmar com a ULSBE].",
    val isLoading: Boolean = false,
    val error: String? = null
)

fun defaultErrorTopics(): List<ErrorTopic> = listOf(
    ErrorTopic(
        id = "duplicate_dose",
        title = "Dose duplicada",
        description = "Acontece quando se toma o mesmo medicamento duas vezes sem querer ou quando se usam dois medicamentos diferentes com a mesma substância ativa.",
        advice = "Não tome uma nova dose para compensar e confirme sempre o nome e o princípio ativo na caixa. Em caso de dúvida, contacte o SNS 24 (808 24 24 24) ou o seu profissional de saúde [a confirmar com a ULSBE]."
    ),
    ErrorTopic(
        id = "box_confusion",
        title = "Confusão de caixas",
        description = "Alguns medicamentos têm caixas ou nomes parecidos, o que pode facilitar uma troca na hora da toma.",
        advice = "Mantenha os medicamentos nas embalagens originais, com o folheto informativo. Antes de tomar, leia o nome em voz alta e confirme na lista da aplicação ou peça ajuda a um cuidador."
    ),
    ErrorTopic(
        id = "missed_dose",
        title = "Esquecimento de toma",
        description = "Por vezes pode esquecer-se de tomar um medicamento no horário programado.",
        advice = "Nunca tome uma dose dupla para compensar um esquecimento. Consulte o folheto informativo e siga as indicações dadas pelo seu médico ou farmacêutico. Se tiver dúvidas, ligue para o SNS 24 (808 24 24 24) [a confirmar com a ULSBE]."
    ),
    ErrorTopic(
        id = "suspected_error",
        title = "O que fazer perante suspeita de erro",
        description = "Se suspeitar que tomou um medicamento trocado, em excesso ou sentir sinais invulgares após a toma.",
        advice = "Mantenha a calma, não provoque o vómito e guarde a embalagem para mostrar ao profissional. Contacte o SNS 24 (808 24 24 24), o CIAV (800 250 250) ou ligue 112 em caso de emergência [a confirmar com a ULSBE].",
        isUrgent = true
    )
)

@HiltViewModel
class MedErrorsViewModel @Inject constructor(
    private val speaker: Speaker
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedErrorsViewState())
    val uiState: StateFlow<MedErrorsViewState> = _uiState.asStateFlow()

    fun speakAll() {
        val state = _uiState.value
        val text = buildString {
            append("Prevenção de erros de medicação. ")
            state.topics.forEach { topic ->
                append("${topic.title}. ${topic.description} O que fazer: ${topic.advice} ")
            }
        }
        speaker.speak(text)
    }

    fun speakTopic(topic: ErrorTopic) {
        speaker.speak("${topic.title}. ${topic.description} O que fazer: ${topic.advice}")
    }

    override fun onCleared() {
        speaker.stop()
        super.onCleared()
    }
}
