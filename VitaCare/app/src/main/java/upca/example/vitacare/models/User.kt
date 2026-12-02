package upca.example.vitacare.models

import java.util.Date

// users/{uid}
data class User(
    var id: String? = null,
    var name: String? = null,
    var email: String? = null,
    var dataCirurgia: Date? = null,
    var perguntasMarcadas: List<String>? = null,
    var checklistConcluida: List<String>? = null,
    var minhasPerguntas: List<String>? = null
)
