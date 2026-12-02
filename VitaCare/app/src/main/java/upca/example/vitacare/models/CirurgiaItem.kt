package upca.example.vitacare.models

// checklistCirurgia/{id}  (modelo de checklist da ULSBE; o que o utente já cumpriu fica em users/{uid})
data class CirurgiaItem(
    var id: String? = null,
    var titulo: String? = null,
    var detalhe: String? = null,
    var fase: String? = null, // "Antes", "No Dia", "Depois"
    var audioTexto: String? = null,
    var ordem: Int? = null
)
