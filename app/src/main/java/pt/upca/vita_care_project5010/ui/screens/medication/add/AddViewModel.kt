package pt.upca.vita_care_project5010.ui.screens.medication.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.repository.MedRepository
import pt.upca.vita_care_project5010.data.repository.ResultWrapper
import javax.inject.Inject

data class SearchMedResult(
    val id: String,
    val name: String,
    val ingredients: List<String>,
    val purpose: String
)

data class AddViewState(
    val searchQuery: String = "",
    val searchResults: List<SearchMedResult> = emptyList(),
    val scannedCode: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AddViewModel @Inject constructor(
    private val medRepository: MedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddViewState())
    val uiState: StateFlow<AddViewState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun searchMedications() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isEmpty()) return

        medRepository.searchMedications(query).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
                }
                is ResultWrapper.Success -> {
                    val items = (result.data ?: emptyList()).map {
                        SearchMedResult(
                            id = it.id,
                            name = it.name,
                            ingredients = it.ingredients,
                            purpose = it.purpose
                        )
                    }
                    val msg = if (items.isEmpty()) "Sem informação sobre este medicamento na base local. Tente outro termo." else null
                    _uiState.value = _uiState.value.copy(
                        searchResults = items,
                        isLoading = false,
                        errorMessage = msg
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onBarcodeScanned(code: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(scannedCode = code)
        }
    }
}
