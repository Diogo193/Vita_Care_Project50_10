package upca.example.vitacare.ui.contacts

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.data.Collections
import upca.example.vitacare.data.ContentSeeder
import upca.example.vitacare.data.mergeById
import upca.example.vitacare.models.Contacto

data class EmergencyContactsViewState(
    // Números de emergência NUNCA podem falhar: vêm na própria app e o Firestore só acrescenta/atualiza.
    val contactos: List<Contacto> = ContentSeeder.contactosLocais,
    val isLoading: Boolean = false
)

class EmergencyContactsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyContactsViewState())
    val uiState: StateFlow<EmergencyContactsViewState> = _uiState

    private var listener: ListenerRegistration? = null

    fun fetchContactos() {
        if (listener != null) return
        listener = Firebase.firestore.collection(Collections.CONTACTOS)
            .orderBy("ordem")
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener // mantém a lista local
                val lista = value?.documents?.mapNotNull { doc ->
                    doc.toObject(Contacto::class.java)?.apply { id = doc.id }
                }.orEmpty()
                if (lista.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        contactos = mergeById(ContentSeeder.contactosLocais, lista) { it.id }.sortedBy { it.ordem ?: Int.MAX_VALUE }
                    )
                }
            }
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}
