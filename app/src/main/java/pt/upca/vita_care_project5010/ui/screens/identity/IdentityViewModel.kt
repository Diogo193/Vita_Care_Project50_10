package pt.upca.vita_care_project5010.ui.screens.identity

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class IdentityViewState(
    val userName: String = "Maria Silva",
    val birthDate: String = "12/05/1948",
    val braceletId: String = "BR-98472",
    val isLoading: Boolean = false
)

@HiltViewModel
class IdentityViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(IdentityViewState())
    val uiState: StateFlow<IdentityViewState> = _uiState.asStateFlow()
}
