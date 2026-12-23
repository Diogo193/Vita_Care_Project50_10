package pt.upca.vita_care_project5010.ui.screens.contacts

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ContactsViewState(
    val emergency112: String = "112",
    val sns24: String = "808 24 24 24",
    val gabineteCidadao: String = "284 310 210",
    val isLoading: Boolean = false
)

@HiltViewModel
class ContactsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ContactsViewState())
    val uiState: StateFlow<ContactsViewState> = _uiState.asStateFlow()
}
