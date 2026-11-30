package pt.upca.vita_care_project5010.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("vitacare", Context.MODE_PRIVATE)

    val meds = mutableStateListOf<Med>()
    val steps = mutableStateListOf<Step>()
    var fontScale by mutableFloatStateOf(p.getFloat("font", 1f))
    var voice by mutableStateOf(p.getBoolean("voice", false))
    var reminders by mutableStateOf(p.getBoolean("rem", true))
    var onboarded by mutableStateOf(p.getBoolean("onb", false))
    var pendingPhoto: String? by mutableStateOf(null)
    var pendingCode: String? by mutableStateOf(null)

    init {
        p.getString("meds", null)?.let { s ->
            val a = JSONArray(s)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                meds.add(
                    Med(
                        o.getString("id"), o.getString("name"), o.getString("purpose"), o.getString("how"),
                        o.getInt("h"), o.getInt("m"),
                        if (o.isNull("photo")) null else o.getString("photo"),
                        o.getString("ing"), o.optString("last", ""),
                    ),
                )
            }
        }
        val s = p.getString("steps", null)
        if (s != null) {
            val a = JSONArray(s)
            for (i in 0 until a.length()) {
                val o = a.getJSONObject(i)
                steps.add(Step(o.getString("t"), o.getBoolean("d")))
            }
        } else {
            listOf(
                "Confirme com a equipa a que horas deve começar o jejum",
                "Confirme com a equipa que medicamentos deve suspender",
                "Prepare os documentos e combine quem o acompanha",
                "Escreva as perguntas que quer fazer antes de assinar o consentimento",
                "No dia, confirme o seu nome e a data de nascimento",
            ).forEach { steps.add(Step(it, done = false)) }
        }
    }

    fun saveSettings() {
        p.edit {
            putFloat("font", fontScale)
            putBoolean("voice", voice)
            putBoolean("rem", reminders)
            putBoolean("onb", onboarded)
        }
    }

    private fun save() {
        val a = JSONArray()
        meds.forEach {
            a.put(
                JSONObject().put("id", it.id).put("name", it.name).put("purpose", it.purpose)
                    .put("how", it.how).put("h", it.hour).put("m", it.minute)
                    .put("photo", it.photo ?: JSONObject.NULL).put("ing", it.ingredient).put("last", it.lastTaken),
            )
        }
        val b = JSONArray()
        steps.forEach { b.put(JSONObject().put("t", it.text).put("d", it.done)) }
        p.edit {
            putString("meds", a.toString())
            putString("steps", b.toString())
        }
    }

    fun med(id: String) = meds.firstOrNull { it.id == id }
    fun add(m: Med) { meds.add(m); save() }
    fun remove(id: String) { meds.removeAll { it.id == id }; save() }
    fun update(m: Med) {
        val i = meds.indexOfFirst { it.id == m.id }
        if (i >= 0) { meds[i] = m; save() }
    }
    fun markTaken(id: String) { med(id)?.let { update(it.copy(lastTaken = today())) } }
    fun toggleStep(i: Int) { steps[i] = steps[i].copy(done = !steps[i].done); save() }
    fun addStep(t: String) { steps.add(Step(t, done = false)); save() }
    fun removeStep(i: Int) { steps.removeAt(i); save() }

    companion object {
        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}