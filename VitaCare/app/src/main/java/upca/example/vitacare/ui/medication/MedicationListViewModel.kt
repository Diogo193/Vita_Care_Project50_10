package upca.example.vitacare.ui.medication

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.activeIngredientKey
import upca.example.vitacare.data.Refs
import upca.example.vitacare.data.friendlyMessage
import upca.example.vitacare.duplicatedActiveIngredients
import upca.example.vitacare.models.Medicamento

data class MedicationListViewState(
    val medicamentos: List<Medicamento> = emptyList(),
    val duplicatedKeys: Set<String> = emptySet(),   // princípios ativos repetidos (minúsculas)
    val duplicatedNames: List<String> = emptyList(), // os mesmos, para mostrar ao utente
    val isLoading: Boolean = true,
    val error: String? = null
)

class MedicationListViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationListViewState())
    val uiState: StateFlow<MedicationListViewState> = _uiState

    private var listener: ListenerRegistration? = null

    fun fetchMedicamentos() {
        val uid = Refs.uid
        if (uid == null) {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }
        listener?.remove()
        _uiState.value = _uiState.value.copy(isLoading = true)

        listener = Refs.medicamentos(uid)
            .orderBy("nome")
            .addSnapshotListener { value, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.friendlyMessage())
                    return@addSnapshotListener
                }
                val lista = value?.documents?.mapNotNull { doc ->
                    doc.toObject(Medicamento::class.java)?.apply { id = doc.id }
                }.orEmpty()

                val keys = lista.duplicatedActiveIngredients()
                val names = keys.map { key ->
                    lista.first { it.activeIngredientKey() == key }.principioAtivo ?: key
                }
                _uiState.value = _uiState.value.copy(
                    medicamentos = lista,
                    duplicatedKeys = keys,
                    duplicatedNames = names,
                    isLoading = false,
                    error = null
                )
            }
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}
