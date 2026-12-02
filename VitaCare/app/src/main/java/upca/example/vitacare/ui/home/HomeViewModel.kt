package upca.example.vitacare.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import upca.example.vitacare.NextDose
import upca.example.vitacare.data.Collections
import upca.example.vitacare.data.ContentSeeder
import upca.example.vitacare.data.Refs
import upca.example.vitacare.data.friendlyMessage
import upca.example.vitacare.models.Medicamento
import upca.example.vitacare.models.User
import upca.example.vitacare.nextDose
import java.util.Date

data class HomeViewState(
    val userName: String? = null,
    val dataCirurgia: Date? = null,
    val checklistDone: Int = 0,
    val checklistTotal: Int = 0,
    val nextDose: NextDose? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeViewState())
    val uiState: StateFlow<HomeViewState> = _uiState

    private val listeners = mutableListOf<ListenerRegistration>()
    private var ticker: Job? = null

    private var medicamentos: List<Medicamento> = emptyList()
    private var checklistIds: Set<String> = ContentSeeder.checklistLocal.mapNotNull { it.id }.toSet()
    private var concluidas: Set<String> = emptySet()

    init {
        fetch()
    }

    private fun fetch() {
        val uid = Refs.uid
        if (uid == null) {
            _uiState.value = _uiState.value.copy(isLoading = false)
            return
        }

        // Fase de desenvolvimento: carrega o conteúdo inicial se o Firestore estiver vazio.
        ContentSeeder.seedIfEmpty()

        _uiState.value = _uiState.value.copy(userName = authName())
        val db = Firebase.firestore

        // users/{uid}: nome, data da cirurgia e checklist já cumprida
        listeners += Refs.userDoc(uid).addSnapshotListener { value, e ->
            if (e != null) {
                // Mesmo sem acesso à base de dados, o nome da conta aparece.
                _uiState.value = _uiState.value.copy(isLoading = false, userName = authName(), error = friendlyText(e))
                return@addSnapshotListener
            }
            val user = value?.toObject(User::class.java)
            concluidas = user?.checklistConcluida.orEmpty().toSet()
            _uiState.value = _uiState.value.copy(
                userName = user?.name?.takeIf { it.isNotBlank() } ?: authName(),
                dataCirurgia = user?.dataCirurgia,
                isLoading = false,
                error = null
            )
            updateChecklist()
        }

        // users/{uid}/medicamentos: para calcular a próxima toma
        listeners += Refs.medicamentos(uid).addSnapshotListener { value, e ->
            if (e != null) return@addSnapshotListener
            medicamentos = value?.documents?.mapNotNull { doc ->
                doc.toObject(Medicamento::class.java)?.apply { id = doc.id }
            }.orEmpty()
            updateNextDose()
        }

        // checklistCirurgia: total de passos (para o anel de progresso)
        listeners += db.collection(Collections.CHECKLIST_CIRURGIA).addSnapshotListener { value, e ->
            if (e != null) return@addSnapshotListener
            checklistIds = checklistIds + value?.documents?.map { it.id }.orEmpty()
            updateChecklist()
        }

        // A "próxima toma" muda com o passar do tempo, mesmo sem alterações na base de dados.
        ticker = viewModelScope.launch {
            while (true) {
                delay(30_000)
                updateNextDose()
            }
        }
    }

    /** Nome da conta: o do perfil; se não houver, a parte do email antes do @. */
    private fun authName(): String? {
        val u = Firebase.auth.currentUser ?: return null
        return u.displayName?.takeIf { it.isNotBlank() }
            ?: u.email?.substringBefore("@")?.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() }
    }

    private fun friendlyText(e: Exception) = e.friendlyMessage()

    private fun updateNextDose() {
        _uiState.value = _uiState.value.copy(nextDose = medicamentos.nextDose())
    }

    private fun updateChecklist() {
        _uiState.value = _uiState.value.copy(
            checklistTotal = checklistIds.size,
            checklistDone = concluidas.count { it in checklistIds }
        )
    }

    override fun onCleared() {
        listeners.forEach { it.remove() }
        ticker?.cancel()
        super.onCleared()
    }
}
