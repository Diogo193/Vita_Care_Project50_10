package upca.example.vitacare.models

// perguntas/{id}  (conteúdo da ULSBE)
data class Pergunta(
    var id: String? = null,
    var categoria: String? = null,
    var texto: String? = null,
    var ordem: Int? = null
)
