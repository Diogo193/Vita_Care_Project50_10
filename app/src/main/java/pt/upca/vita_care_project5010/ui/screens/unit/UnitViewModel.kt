package pt.upca.vita_care_project5010.ui.screens.unit

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class UnitViewState(
    val unitName: String = "ULSBE - Unidade Local de Saúde do Baixo Alentejo [a confirmar com a ULSBE]",
    val phone: String = "284 310 200",
    val address: String = "Rua Dr. António Fernando Covas Lima, 7801-849 Beja",
    val schedule: String = "Atendimento Geral: Dias úteis das 08:00 às 20:00 | Urgência 24 horas [a confirmar com a ULSBE]",
    val services: List<String> = listOf(
        "Consultas Externas e Medicina Geral",
        "Urgência Geral e Pediátrica (24h)",
        "Gabinete do Cidadão",
        "Farmácia Hospitalar e Ambulatório",
        "Análises Clínicas e Exames de Imagem"
    ),
    val isLoading: Boolean = false
)

@HiltViewModel
class UnitViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(UnitViewState())
    val uiState: StateFlow<UnitViewState> = _uiState.asStateFlow()
}