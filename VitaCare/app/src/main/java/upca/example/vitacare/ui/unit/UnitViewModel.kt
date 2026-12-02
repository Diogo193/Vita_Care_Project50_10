package upca.example.vitacare.ui.unit

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.data.Collections
import upca.example.vitacare.data.ContentSeeder
import upca.example.vitacare.data.mergeById
import upca.example.vitacare.models.Servico

data class UnitViewState(
    val unitName: String = "ULS Barcelos/Esposende",
    val mainHospital: String = "Hospital Santa Maria Maior (Barcelos)",
    val servicos: List<Servico> = ContentSeeder.servicosLocais,
    val isLoading: Boolean = false,
    val error: String? = null
)

class UnitViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UnitViewState())
    val uiState: StateFlow<UnitViewState> = _uiState

    private var listener: ListenerRegistration? = null

    fun fetchServicos() {
        if (listener != null) return
        listener = Firebase.firestore.collection(Collections.SERVICOS)
            .orderBy("ordem")
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener // mantém os serviços que vêm na app
                val lista = value?.documents?.mapNotNull { doc ->
                    doc.toObject(Servico::class.java)?.apply { id = doc.id }
                }.orEmpty()
                if (lista.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        servicos = mergeById(ContentSeeder.servicosLocais, lista) { it.id }.sortedBy { it.ordem ?: Int.MAX_VALUE }
                    )
                }
            }
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}
