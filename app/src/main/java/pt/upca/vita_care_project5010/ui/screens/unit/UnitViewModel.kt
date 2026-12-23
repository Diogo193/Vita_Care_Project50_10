package pt.upca.vita_care_project5010.ui.screens.unit

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class UnitViewState(
    val unitName: String = "ULSBE - Unidade Local de Saúde do Baixo Alentejo",
    val phone: String = "284 310 200",
    val address: String = "Rua Dr. António Fernando Covas Lima, 7801-849 Beja",
    val services: List<String> = listOf("Consultas Externas", "Urgência Geral", "Gabinete do Cidadão", "Farmácia Hospitalar"),
    val isLoading: Boolean = false
)

@HiltViewModel
class UnitViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(UnitViewState())
    val uiState: StateFlow<UnitViewState> = _uiState.asStateFlow()
}
