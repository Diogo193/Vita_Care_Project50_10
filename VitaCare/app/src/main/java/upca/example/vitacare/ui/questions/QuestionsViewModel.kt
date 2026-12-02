package upca.example.vitacare.ui.questions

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
import upca.example.vitacare.data.Refs
import upca.example.vitacare.data.mergeById
import upca.example.vitacare.models.Pergunta
import upca.example.vitacare.models.User

const val CATEGORIA_TODAS = "Todas"
const val CATEGORIA_MINHAS = "As minhas"

data class QuestionsViewState(
    // Começa logo com as perguntas que vêm na própria app: o ecrã nunca fica vazio nem "à espera".
    val perguntas: List<Pergunta> = ContentSeeder.perguntasLocais,
    val minhas: List<String> = emptyList(),   // perguntas escritas pelo utente (ficam sempre selecionadas)
    val marcadas: Set<String> = emptySet(),
    val selectedCategory: String = CATEGORIA_TODAS,
    val error: String? = null
)

class QuestionsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionsViewState())
    val uiState: StateFlow<QuestionsViewState> = _uiState

    private val listeners = mutableListOf<ListenerRegistration>()

    fun fetchPerguntas() {
        if (listeners.isNotEmpty()) return
        val uid = Refs.uid ?: return

        // Perguntas da ULSBE: juntam-se às que já vêm na app (as do Firestore têm prioridade se o id for igual).
        listeners += Firebase.firestore.collection(Collections.PERGUNTAS)
            .orderBy("ordem")
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener // mantém as perguntas locais
                val remotas = value?.documents?.mapNotNull { doc ->
                    doc.toObject(Pergunta::class.java)?.apply { id = doc.id }
                }.orEmpty()
                val todas = mergeById(ContentSeeder.perguntasLocais, remotas) { it.id }
                    .sortedBy { it.ordem ?: Int.MAX_VALUE }
                _uiState.value = _uiState.value.copy(perguntas = todas)
            }

        // O que o utente marcou / escreveu (users/{uid})
        listeners += Refs.userDoc(uid).addSnapshotListener { value, e ->
            if (e != null) return@addSnapshotListener
            val user = value?.toObject(User::class.java)
            _uiState.value = _uiState.value.copy(
                marcadas = user?.perguntasMarcadas.orEmpty().toSet(),
                minhas = user?.minhasPerguntas.orEmpty()
            )
        }
    }

    fun toggleMarcada(perguntaId: String) {
        val uid = Refs.uid ?: return
        val jaMarcada = perguntaId in _uiState.value.marcadas
        // Atualiza já no ecrã (não espera pelo servidor) e depois grava.
        _uiState.value = _uiState.value.copy(
            marcadas = if (jaMarcada) _uiState.value.marcadas - perguntaId else _uiState.value.marcadas + perguntaId
        )
        val op = if (jaMarcada) FieldValue.arrayRemove(perguntaId) else FieldValue.arrayUnion(perguntaId)
        Refs.userDoc(uid).set(mapOf("perguntasMarcadas" to op), SetOptions.merge()).reportFailure()
    }

    fun limparMarcadas() {
        val uid = Refs.uid ?: return
        _uiState.value = _uiState.value.copy(marcadas = emptySet())
        Refs.userDoc(uid).set(mapOf("perguntasMarcadas" to FieldValue.delete()), SetOptions.merge()).reportFailure()
    }

    fun addMinha(texto: String) {
        val uid = Refs.uid ?: return
        val t = texto.trim()
        if (t.isEmpty() || t in _uiState.value.minhas) return
        _uiState.value = _uiState.value.copy(minhas = _uiState.value.minhas + t)
        Refs.userDoc(uid).set(mapOf("minhasPerguntas" to FieldValue.arrayUnion(t)), SetOptions.merge()).reportFailure()
    }

    fun removeMinha(texto: String) {
        val uid = Refs.uid ?: return
        _uiState.value = _uiState.value.copy(minhas = _uiState.value.minhas - texto)
        Refs.userDoc(uid).set(mapOf("minhasPerguntas" to FieldValue.arrayRemove(texto)), SetOptions.merge()).reportFailure()
    }

    fun setCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    override fun onCleared() {
        listeners.forEach { it.remove() }
        super.onCleared()
    }
}
