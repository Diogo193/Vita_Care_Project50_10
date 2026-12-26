package pt.upca.vita_care_project5010.ui.screens.communication

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.upca.vita_care_project5010.utils.Speaker
import javax.inject.Inject

data class CommunicationTip(
    val id: String,
    val title: String,
    val description: String,
    val examplePhrase: String
)

data class CommunicationViewState(
    val tips: List<CommunicationTip> = defaultCommunicationTips(),
    val note: String = "Estas orientações têm caráter informativo e não substituem o aconselhamento do seu profissional de saúde [a confirmar com a ULSBE].",
    val isLoading: Boolean = false,
    val error: String? = null
)

fun defaultCommunicationTips(): List<CommunicationTip> = listOf(
    CommunicationTip(
        id = "ask_questions",
        title = "Como fazer perguntas",
        description = "Antes da consulta ou atendimento, prepare as suas dúvidas. Pode usar o ecrã Perguntas desta aplicação para não se esquecer do que quer perguntar e pedir ao profissional que anote os pontos mais importantes.",
        examplePhrase = "Preparei algumas perguntas para esta consulta. Pode ajudar-me a esclarecê-las?"
    ),
    CommunicationTip(
        id = "did_not_understand",
        title = "Dizer que não compreendeu",
        description = "Se não perceber uma explicação, um nome de medicamento ou uma indicação, peça sempre que lhe expliquem de forma mais simples. É um direito seu compreender bem os seus cuidados.",
        examplePhrase = "Desculpe, não compreendi bem. Pode explicar mais devagar ou escrever por favor?"
    ),
    CommunicationTip(
        id = "allergies",
        title = "Comunicar alergias",
        description = "Avise sempre os profissionais se tiver alergias ou reações anteriores a medicamentos, alimentos ou outros produtos, mesmo que já tenha informado noutra consulta ou unidade de saúde.",
        examplePhrase = "Quero informar que tenho alergia a este medicamento ou produto."
    ),
    CommunicationTip(
        id = "health_changes",
        title = "Alterações de saúde",
        description = "Informe sobre novos sintomas, tonturas, mal-estar, alterações na saúde ou outros medicamentos, chás ou suplementos que esteja a tomar sem receita médica [a confirmar com a ULSBE].",
        examplePhrase = "Desde a última consulta notei uma alteração na minha saúde que queria contar-lhe."
    )
)

@HiltViewModel
class CommunicationViewModel @Inject constructor(
    private val speaker: Speaker
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunicationViewState())
    val uiState: StateFlow<CommunicationViewState> = _uiState.asStateFlow()

    fun speakAll() {
        val state = _uiState.value
        val text = buildString {
            append("Comunicação com profissionais de saúde. ")
            state.tips.forEach { tip ->
                append("${tip.title}. ${tip.description} ")
                append("Pode dizer: ${tip.examplePhrase} ")
            }
        }
        speaker.speak(text)
    }

    fun speakTip(tip: CommunicationTip) {
        speaker.speak("${tip.title}. ${tip.description} Pode dizer: ${tip.examplePhrase}")
    }

    override fun onCleared() {
        speaker.stop()
        super.onCleared()
    }
}
