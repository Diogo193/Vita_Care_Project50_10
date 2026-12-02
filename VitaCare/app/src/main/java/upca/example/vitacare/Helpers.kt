package upca.example.vitacare

import upca.example.vitacare.models.Medicamento
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

val PT: Locale = Locale.forLanguageTag("pt-PT")

// ---------------------------------------------------------------- Datas (funções de extensão)

fun Date.toDisplayDate(): String =
    SimpleDateFormat("d 'de' MMMM 'de' yyyy", PT).format(this)

fun Date.toShortTime(): String =
    SimpleDateFormat("HH:mm", PT).format(this)

private fun startOfToday(): Calendar = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

/** Dias que faltam até esta data (0 = hoje, negativo = já passou). */
fun Date.daysFromToday(): Int {
    val day = Calendar.getInstance().apply {
        time = this@daysFromToday
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return ((day.timeInMillis - startOfToday().timeInMillis) / 86_400_000.0).roundToInt()
}

/** O DatePicker do Material devolve meia-noite UTC: convertemos para o dia local (ao meio-dia). */
fun utcMillisToLocalDate(utcMillis: Long): Date {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    return Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
    }.time
}

/** Operação inversa, para o DatePicker abrir já no dia certo. */
fun Date.toUtcPickerMillis(): Long {
    val local = Calendar.getInstance().apply { time = this@toUtcPickerMillis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
    }.timeInMillis
}

fun greeting(now: Calendar = Calendar.getInstance()): String = when (now.get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Bom dia"
    in 12..19 -> "Boa tarde"
    else -> "Boa noite"
}

// ---------------------------------------------------------------- Medicação

/** "08:00" -> 480 (minutos desde a meia-noite). Devolve null se o texto não for uma hora válida. */
fun String.toMinutesOfDay(): Int? {
    val parts = split(":")
    if (parts.size != 2) return null
    val h = parts[0].trim().toIntOrNull() ?: return null
    val m = parts[1].trim().toIntOrNull() ?: return null
    return if (h in 0..23 && m in 0..59) h * 60 + m else null
}

fun hourText(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

/** "Às 08:00 e às 20:00" */
fun formatHorario(horas: List<String>): String = when (horas.size) {
    0 -> "Sem hora definida"
    1 -> "Às ${horas[0]}"
    else -> "Às " + horas.dropLast(1).joinToString(", às ") + " e às " + horas.last()
}

/** "2 h 15 min", "35 min", "agora". */
fun Int.toHumanDuration(): String = when {
    this <= 0 -> "agora"
    this < 60 -> "$this min"
    this % 60 == 0 -> "${this / 60} h"
    else -> "${this / 60} h ${this % 60} min"
}

data class NextDose(val medicamento: Medicamento, val hora: String, val minutosAte: Int)

/** Próxima toma de toda a lista (se já passaram todas as horas de hoje, é a primeira de amanhã). */
fun List<Medicamento>.nextDose(now: Calendar = Calendar.getInstance()): NextDose? {
    val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    var best: NextDose? = null
    for (med in this) {
        for (hora in med.horas.orEmpty()) {
            val min = hora.toMinutesOfDay() ?: continue
            var delta = min - nowMin
            if (delta < 0) delta += 24 * 60
            if (best == null || delta < best.minutosAte) best = NextDose(med, hora, delta)
        }
    }
    return best
}

/** Princípios ativos que aparecem em mais de um medicamento (RF13), por ordem alfabética. */
fun List<Medicamento>.duplicatedActiveIngredients(): Set<String> =
    mapNotNull { it.principioAtivo?.trim()?.lowercase(PT)?.takeIf { p -> p.isNotEmpty() } }
        .groupingBy { it }
        .eachCount()
        .filterValues { it > 1 }
        .keys
        .sorted()
        .toSet()

fun Medicamento.activeIngredientKey(): String = principioAtivo?.trim()?.lowercase(PT).orEmpty()

/** Texto da contagem decrescente para a cirurgia. */
fun countdownText(days: Int): String = when {
    days > 1 -> "Faltam $days dias"
    days == 1 -> "É amanhã"
    days == 0 -> "É hoje!"
    days == -1 -> "Foi ontem"
    else -> "Foi há ${-days} dias"
}
