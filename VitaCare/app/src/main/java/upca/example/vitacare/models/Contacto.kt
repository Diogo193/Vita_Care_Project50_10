package upca.example.vitacare.models

// contactos/{id}  (conteúdo da ULSBE)
// Atenção: o campo chama-se "emergencia" (e não "isEmergencia") porque o Firestore
// não mapeia bem propriedades Kotlin Boolean com prefixo "is".
data class Contacto(
    var id: String? = null,
    var titulo: String? = null,
    var numero: String? = null,
    var descricao: String? = null,
    var emergencia: Boolean = false,
    var ordem: Int? = null
)
