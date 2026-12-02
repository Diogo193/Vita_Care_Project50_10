package upca.example.vitacare.ui.surgery

import upca.example.vitacare.data.reportFailure
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.data.Collections
import upca.example.vitacare.data.ContentSeeder
import upca.example.vitacare.data.mergeById
import upca.example.vitacare.data.Refs
import upca.example.vitacare.models.CirurgiaItem
import upca.example.vitacare.models.User
import java.util.Date

data class SurgeryViewState(
    val dataCirurgia: Date? = null,
    val items: List<CirurgiaItem> = ContentSeeder.checklistLocal,
    val concluidas: Set<String> = emptySet(),
    val selectedFase: String = "Antes", // "Antes", "No Dia", "Depois"
    val isLoading: Boolean = false,
    val error: String? = null
)

class SurgeryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SurgeryViewState())
    val uiState: StateFlow<SurgeryViewState> = _uiState

    private val listeners = mutableListOf<ListenerRegistration>()

    fun fetchSurgery() {
        if (listeners.isNotEmpty()) return
        val uid = Refs.uid ?: return

        listeners += Firebase.firestore.collection(Collections.CHECKLIST_CIRURGIA)
            .orderBy("ordem")
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener // mantém a checklist que vem na app
                val lista = value?.documents?.mapNotNull { doc ->
                    doc.toObject(CirurgiaItem::class.java)?.apply { id = doc.id }
                }.orEmpty()
                if (lista.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        items = mergeById(ContentSeeder.checklistLocal, lista) { it.id }.sortedBy { it.ordem ?: Int.MAX_VALUE }
                    )
                }
            }

        listeners += Refs.userDoc(uid).addSnapshotListener { value, e ->
            if (e != null) return@addSnapshotListener
            val user = value?.toObject(User::class.java)
            _uiState.value = _uiState.value.copy(
                dataCirurgia = user?.dataCirurgia,
                concluidas = user?.checklistConcluida.orEmpty().toSet()
            )
        }
    }

    fun toggleItem(id: String) {
        val uid = Refs.uid ?: return
        val op = if (id in _uiState.value.concluidas) FieldValue.arrayRemove(id) else FieldValue.arrayUnion(id)
        Refs.userDoc(uid).set(mapOf("checklistConcluida" to op), SetOptions.merge()).reportFailure()
    }

    fun setFase(fase: String) {
        _uiState.value = _uiState.value.copy(selectedFase = fase)
    }

    /** RF17: registar/alterar a data (null remove-a). */
    fun setSurgeryDate(date: Date?) {
        val uid = Refs.uid ?: return
        val value: Any = date ?: FieldValue.delete()
        Refs.userDoc(uid).set(mapOf("dataCirurgia" to value), SetOptions.merge()).reportFailure()
    }

    override fun onCleared() {
        listeners.forEach { it.remove() }
        super.onCleared()
    }
}
