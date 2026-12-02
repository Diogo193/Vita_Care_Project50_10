package upca.example.vitacare.ui.medication

import upca.example.vitacare.data.reportFailure
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.TAG
import upca.example.vitacare.data.Collections
import upca.example.vitacare.data.ContentSeeder
import upca.example.vitacare.data.Refs
import upca.example.vitacare.data.mergeById
import upca.example.vitacare.formatHorario
import upca.example.vitacare.hourText
import upca.example.vitacare.models.Medicamento
import upca.example.vitacare.toMinutesOfDay

/** Como o utente toma o remédio (passo 2 do assistente). */
enum class Frequencia { UMA, DUAS, TRES, INTERVALO, NECESSIDADE, MANUAL }

data class AddMedicationViewState(
    val step: Int = 0,                       // 0 = qual, 1 = quando, 2 = confirmar
    val nome: String = "",
    val principioAtivo: String = "",
    val dosagem: String = "",
    val forma: String = "Comprimido",
    val paraQueServe: String = "",
    val comoTomar: String = "",
    val frequencia: Frequencia? = null,
    val intervalo: Int = 8,                  // "de X em X horas"
    val inicio: String = "08:00",            // hora da primeira toma (para o "de X em X horas")
    val horas: List<String> = emptyList(),
    val lembrete: Boolean = true,
    val sugestoes: List<Medicamento> = ContentSeeder.catalogoLocal.take(6),
    val isSaving: Boolean = false,
    val error: String? = null
)

class AddMedicationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddMedicationViewState())
    val uiState: StateFlow<AddMedicationViewState> = _uiState

    // Começa com a lista que vem na app; o catálogo da ULSBE (Firestore) acrescenta-se depois.
    private var catalogo: List<Medicamento> = ContentSeeder.catalogoLocal.sortedBy { it.nome }
    private var catalogLoaded = false

    fun loadCatalog() {
        if (catalogLoaded) return
        catalogLoaded = true
        Firebase.firestore.collection(Collections.CATALOGO)
            .get()
            .addOnSuccessListener { value ->
                val remoto = value.documents.mapNotNull { doc ->
                    doc.toObject(Medicamento::class.java)?.apply { id = doc.id }
                }
                catalogo = mergeById(ContentSeeder.catalogoLocal, remoto) { it.id }.sortedBy { it.nome }
                editNome(_uiState.value.nome)
            }
            .addOnFailureListener { e -> Log.w(TAG, "Sem catálogo no Firestore (usa o da app)", e) }
    }

    // ---------------------------------------------------------------- Passo 1: qual é o remédio

    fun editNome(text: String) {
        val query = text.trim()
        val sugestoes = if (query.length < 2) catalogo.take(6)
        else catalogo.filter {
            it.nome.orEmpty().contains(query, ignoreCase = true) ||
                it.principioAtivo.orEmpty().contains(query, ignoreCase = true)
        }.filter { !it.nome.equals(query, ignoreCase = true) }.take(6)

        _uiState.value = _uiState.value.copy(nome = text, sugestoes = sugestoes, error = null)
    }

    fun pick(med: Medicamento) {
        _uiState.value = _uiState.value.copy(
            nome = med.nome.orEmpty(),
            principioAtivo = med.principioAtivo.orEmpty(),
            dosagem = med.dosagem.orEmpty(),
            forma = med.forma ?: "Comprimido",
            paraQueServe = med.paraQueServe.orEmpty(),
            comoTomar = med.comoTomar.orEmpty(),
            sugestoes = emptyList(),
            error = null
        )
    }

    fun editPrincipioAtivo(text: String) { _uiState.value = _uiState.value.copy(principioAtivo = text) }
    fun editDosagem(text: String) { _uiState.value = _uiState.value.copy(dosagem = text) }
    fun setForma(forma: String) { _uiState.value = _uiState.value.copy(forma = forma) }
    fun editParaQueServe(text: String) { _uiState.value = _uiState.value.copy(paraQueServe = text) }
    fun editComoTomar(text: String) { _uiState.value = _uiState.value.copy(comoTomar = text) }

    // ---------------------------------------------------------------- Passo 2: quando toma

    fun setFrequencia(f: Frequencia) {
        val s = _uiState.value
        val horas = when (f) {
            Frequencia.UMA -> listOf("08:00")
            Frequencia.DUAS -> listOf("08:00", "20:00")
            Frequencia.TRES -> listOf("08:00", "14:00", "20:00")
            Frequencia.INTERVALO -> horasDeXemX(s.intervalo, s.inicio)
            Frequencia.NECESSIDADE -> emptyList()
            Frequencia.MANUAL -> s.horas
        }
        _uiState.value = s.copy(frequencia = f, horas = horas, lembrete = f != Frequencia.NECESSIDADE && s.lembrete, error = null)
    }

    fun setIntervalo(h: Int) {
        val s = _uiState.value
        _uiState.value = s.copy(intervalo = h, horas = horasDeXemX(h, s.inicio), frequencia = Frequencia.INTERVALO, error = null)
    }

    fun setInicio(hora: String) {
        val s = _uiState.value
        _uiState.value = s.copy(inicio = hora, horas = horasDeXemX(s.intervalo, hora), frequencia = Frequencia.INTERVALO, error = null)
    }

    /** Mexer numa hora à mão passa para o modo "escolher as horas". */
    fun replaceHora(old: String, new: String) = setManual(_uiState.value.horas - old + new)
    fun addHora(hora: String) = setManual(_uiState.value.horas + hora)
    fun removeHora(hora: String) = setManual(_uiState.value.horas - hora)

    private fun setManual(horas: List<String>) {
        _uiState.value = _uiState.value.copy(
            frequencia = Frequencia.MANUAL,
            horas = horas.distinct().sortedBy { it.toMinutesOfDay() ?: 0 },
            error = null
        )
    }

    private fun horasDeXemX(intervalo: Int, inicio: String): List<String> {
        val start = inicio.toMinutesOfDay() ?: 8 * 60
        val total = (24 / intervalo).coerceAtLeast(1)
        return (0 until total)
            .map { (start + it * intervalo * 60) % (24 * 60) }
            .sorted()
            .map { hourText(it / 60, it % 60) }
    }

    fun setLembrete(value: Boolean) { _uiState.value = _uiState.value.copy(lembrete = value) }

    // ---------------------------------------------------------------- Navegação do assistente

    fun next() {
        val s = _uiState.value
        when (s.step) {
            0 -> if (s.nome.isBlank()) {
                _uiState.value = s.copy(error = "Escreva ou escolha o nome do remédio.")
            } else _uiState.value = s.copy(step = 1, error = null)

            1 -> when {
                s.frequencia == null ->
                    _uiState.value = s.copy(error = "Escolha como toma o remédio.")
                s.frequencia != Frequencia.NECESSIDADE && s.horas.isEmpty() ->
                    _uiState.value = s.copy(error = "Adicione pelo menos uma hora.")
                else -> _uiState.value = s.copy(step = 2, error = null)
            }
        }
    }

    fun back() {
        val s = _uiState.value
        if (s.step > 0) _uiState.value = s.copy(step = s.step - 1, error = null)
    }

    /** Texto que aparece na lista e no detalhe ("De 8 em 8 horas · Às 00:00, às 08:00 e às 16:00"). */
    fun horarioTexto(s: AddMedicationViewState): String = when (s.frequencia) {
        Frequencia.NECESSIDADE -> "Só quando precisar"
        Frequencia.INTERVALO -> "De ${s.intervalo} em ${s.intervalo} horas · " + formatHorario(s.horas)
        else -> formatHorario(s.horas)
    }

    fun save(onSuccess: () -> Unit) {
        val s = _uiState.value
        val uid = Refs.uid
        if (uid == null) {
            _uiState.value = s.copy(error = "Precisa de ter sessão iniciada.")
            return
        }
        if (s.nome.isBlank()) {
            _uiState.value = s.copy(step = 0, error = "Escreva o nome do remédio.")
            return
        }

        _uiState.value = s.copy(isSaving = true, error = null)
        val medicamento = Medicamento(
            nome = s.nome.trim(),
            principioAtivo = s.principioAtivo.trim().ifEmpty { null },
            dosagem = s.dosagem.trim().ifEmpty { null },
            forma = s.forma,
            paraQueServe = s.paraQueServe.trim().ifEmpty { null },
            comoTomar = s.comoTomar.trim().ifEmpty { null },
            horario = horarioTexto(s),
            horas = s.horas,
            intervaloHoras = if (s.frequencia == Frequencia.INTERVALO) s.intervalo else null,
            lembrete = s.lembrete && s.horas.isNotEmpty(),
            suspenderCirurgia = false
        )

        // Não esperamos pela rede: offline a escrita fica na cache e sobe quando houver ligação (RNF07).
        // Os alarmes são agendados pelo MedicationSync assim que a lista muda.
        Refs.medicamentos(uid).add(medicamento)
            .addOnFailureListener { e -> Log.w(TAG, "Erro a guardar medicamento", e) }
            .reportFailure("guardar o remédio")
        onSuccess()
    }
}
