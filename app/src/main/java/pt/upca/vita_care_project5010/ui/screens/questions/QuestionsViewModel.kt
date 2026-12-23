package pt.upca.vita_care_project5010.ui.screens.questions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.QuestionRepository
import pt.upca.vita_care_project5010.data.repository.ResultWrapper
import javax.inject.Inject

data class QuestionItem(
    val id: Long = 0,
    val text: String,
    val selected: Boolean = false,
    val isCustom: Boolean = false,
    val category: String = "Geral"
)

data class QuestionsViewState(
    val questions: List<QuestionItem> = emptyList(),
    val showOnlySelected: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class QuestionsViewModel @Inject constructor(
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionsViewState())
    val uiState: StateFlow<QuestionsViewState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        viewModelScope.launch {
            questionRepository.seedInitialQuestionsIfNeeded()
        }
        fetchQuestions()
    }

    fun fetchQuestions() {
        fetchJob?.cancel()
        fetchJob = questionRepository.fetchQuestions().onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    val items = (result.data ?: emptyList()).map {
                        QuestionItem(
                            id = it.id,
                            text = it.text,
                            selected = it.selected,
                            isCustom = it.isCustom,
                            category = it.category
                        )
                    }
                    _uiState.value = _uiState.value.copy(
                        questions = items,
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

    fun toggleSelect(id: Long) {
        viewModelScope.launch {
            questionRepository.toggleSelect(id)
        }
    }

    fun addQuestion(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            questionRepository.addQuestion(text.trim())
        }
    }

    fun removeQuestion(id: Long) {
        viewModelScope.launch {
            questionRepository.removeQuestion(id)
        }
    }

    fun setShowOnlySelected(onlySelected: Boolean) {
        _uiState.value = _uiState.value.copy(showOnlySelected = onlySelected)
    }
}