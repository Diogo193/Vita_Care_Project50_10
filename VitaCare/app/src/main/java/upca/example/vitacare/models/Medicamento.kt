package upca.example.vitacare.models

// users/{uid}/medicamentos/{id}  e  catalogoMedicamentos/{id}
data class Medicamento(
    var id: String? = null,
    var nome: String? = null,
    var principioAtivo: String? = null,
    var dosagem: String? = null,
    var forma: String? = null,
    var paraQueServe: String? = null,
    var comoTomar: String? = null,
    var horario: String? = null,          // texto para mostrar: "Às 08:00 e às 20:00"
    var horas: List<String>? = null,      // horas de toma em "HH:mm" (usadas para a próxima toma)
    var intervaloHoras: Int? = null,      // "de X em X horas" (só para mostrar)
    var lembrete: Boolean = true,         // alarme ligado para este remédio
    var suspenderCirurgia: Boolean = false
)
