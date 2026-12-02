package upca.example.vitacare.models

// servicos/{id}  (conteúdo da ULSBE)
data class Servico(
    var id: String? = null,
    var nome: String? = null,
    var descricao: String? = null,
    var localizacao: String? = null,
    var horario: String? = null,
    var contacto: String? = null,   // texto para mostrar
    var telefone: String? = null,   // só dígitos, para marcar
    var comoMarcar: String? = null,
    var ordem: Int? = null
)
