package pt.upca.vita_care_project5010.data

data class Med(
    val id: String,
    val name: String,
    val purpose: String,
    val how: String,
    val hour: Int,
    val minute: Int,
    val photo: String?,
    val ingredient: String,
    val lastTaken: String,
) {
    val timeText get() = "%02d:%02d".format(hour, minute)
    val label get() = when {
        hour < 11 -> "Manhã"
        hour < 15 -> "Almoço"
        hour < 19 -> "Tarde"
        else -> "Noite"
    }
    fun takenToday() = lastTaken == Store.today()
}

data class Step(val text: String, val done: Boolean)

object MedInfo {
    data class Info(val purpose: String, val how: String, val ingredient: String)

    // Conteúdo provisório: tem de ser validado pela ULSBE.
    private val db = mapOf(
        "metformina" to Info("Ajuda a controlar o açúcar no sangue.", "Com a comida.", "metformina"),
        "paracetamol" to Info("Alivia a dor e baixa a febre.", "Com água. Não passe da dose indicada.", "paracetamol"),
        "ben-u-ron" to Info("Alivia a dor e baixa a febre.", "Com água. Não passe da dose indicada.", "paracetamol"),
        "sinvastatina" to Info("Ajuda a baixar o colesterol.", "À noite, com água.", "sinvastatina"),
        "atorvastatina" to Info("Ajuda a baixar o colesterol.", "Com água, sempre à mesma hora.", "atorvastatina"),
        "omeprazol" to Info("Protege o estômago.", "Em jejum, antes da refeição.", "omeprazol"),
        "losartan" to Info("Ajuda a controlar a tensão arterial.", "Com água, sempre à mesma hora.", "losartan"),
        "ibuprofeno" to Info("Alivia a dor e a inflamação.", "Com comida.", "ibuprofeno"),
        "brufen" to Info("Alivia a dor e a inflamação.", "Com comida.", "ibuprofeno"),
    )

    fun lookup(name: String): Info {
        val k = name.trim().lowercase()
        return db[k] ?: Info("Informação a confirmar com o médico ou farmacêutico.", "Siga a indicação do médico.", k)
    }
}


