package upca.example.vitacare.ui.medication

import upca.example.vitacare.data.reportFailure
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.activeIngredientKey
import upca.example.vitacare.data.Refs
import upca.example.vitacare.data.friendlyMessage
import upca.example.vitacare.models.Medicamento

data class MedicationDetailViewState(
    val medicamento: Medicamento? = null,
    val isDuplicate: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

class MedicationDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationDetailViewState())
    val uiState: StateFlow<MedicationDetailViewState> = _uiState

    private var listener: ListenerRegistration? = null
    private var medId: String? = null

    /** Escuta a lista toda (é pequena) para saber se outro medicamento repete o princípio ativo. */
    fun fetchMedicamento(medId: String) {
        if (this.medId == medId && listener != null) return
        this.medId = medId
        val uid = Refs.uid ?: run {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }
        listener?.remove()
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        listener = Refs.medicamentos(uid).addSnapshotListener { value, e ->
            if (e != null) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.friendlyMessage())
                return@addSnapshotListener
            }
            val lista = value?.documents?.mapNotNull { doc ->
                doc.toObject(Medicamento::class.java)?.apply { id = doc.id }
            }.orEmpty()
            val med = lista.firstOrNull { it.id == medId }
            val key = med?.activeIngredientKey().orEmpty()
            _uiState.value = _uiState.value.copy(
                medicamento = med,
                isDuplicate = key.isNotEmpty() && lista.count { it.activeIngredientKey() == key } > 1,
                isLoading = false,
                error = null
            )
        }
    }

    /** RF20: marcar "suspender antes da cirurgia, por indicação da equipa". */
    fun setSuspenderCirurgia(value: Boolean) {
        val uid = Refs.uid ?: return
        val id = medId ?: return
        Refs.medicamentos(uid).document(id).update("suspenderCirurgia", value).reportFailure()
    }

    /** Liga/desliga o alarme deste remédio (os alarmes atualizam-se sozinhos via MedicationSync). */
    fun setLembrete(value: Boolean) {
        val uid = Refs.uid ?: return
        val id = medId ?: return
        Refs.medicamentos(uid).document(id).update("lembrete", value).reportFailure()
    }

    fun deleteMedicamento(onDone: () -> Unit) {
        val uid = Refs.uid ?: return
        val id = medId ?: return
        Refs.medicamentos(uid).document(id).delete().reportFailure("remover o remédio")
        onDone() // não esperamos pela rede: a escrita fica guardada e segue quando houver ligação
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}
