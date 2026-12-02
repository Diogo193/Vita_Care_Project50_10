package upca.example.vitacare.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import upca.example.vitacare.MainActivity
import upca.example.vitacare.R
import upca.example.vitacare.models.Medicamento
import upca.example.vitacare.settings.AppSettings
import upca.example.vitacare.toMinutesOfDay
import java.util.Calendar

/** Uma toma agendada: um remédio a uma hora do dia ("08:00"). */
data class Dose(val medId: String, val nome: String, val dosagem: String, val hora: String) {
    val key: String get() = "$medId|$hora"
}

/**
 * Alarmes dos remédios.
 *
 *  - Cada toma diária é um alarme exato (AlarmManager.setAlarmClock: toca mesmo com o telemóvel em
 *    repouso e não precisa de permissões especiais). Quando toca, agenda-se logo o do dia seguinte.
 *  - A notificação tem "Já tomei" e "Adiar". Enquanto o utente não carregar em "Já tomei", repete-se
 *    de X em X minutos (10 por defeito) — ver [DoseReceiver].
 *  - A lista de tomas fica guardada no telemóvel para os alarmes serem repostos após reiniciar.
 */
object ReminderScheduler {

    const val CHANNEL_ID = "dose_alarm_v1"
    const val ACTION_FIRE = "upca.example.vitacare.DOSE_FIRE"
    const val ACTION_NAG = "upca.example.vitacare.DOSE_NAG"
    const val ACTION_TAKEN = "upca.example.vitacare.DOSE_TAKEN"
    const val ACTION_SNOOZE = "upca.example.vitacare.DOSE_SNOOZE"

    private const val PREFS = "vitacare_reminders"
    private const val KEY_DOSES = "doses"

    // ---------------------------------------------------------------- sincronização

    /** Recebe a lista atual de remédios e deixa só os alarmes certos agendados. */
    fun sync(context: Context, meds: List<Medicamento>) {
        AppSettings.init(context)
        val novas = if (AppSettings.remindersEnabled.value) {
            meds.filter { it.lembrete && it.id != null }.flatMap { m ->
                m.horas.orEmpty().filter { it.toMinutesOfDay() != null }.map { h ->
                    Dose(m.id!!, m.nome.orEmpty(), m.dosagem.orEmpty(), h)
                }
            }
        } else emptyList()

        val antigas = load(context)
        val chavesNovas = novas.map { it.key }.toSet()
        antigas.filter { it.key !in chavesNovas }.forEach { cancelAll(context, it) }

        save(context, novas)
        novas.forEach { scheduleAt(context, it, ACTION_FIRE, nextTrigger(it.hora)) }
    }

    /** Depois de reiniciar o telemóvel / mudar a hora: volta a agendar o que está guardado. */
    fun rescheduleFromStore(context: Context) {
        AppSettings.init(context)
        if (!AppSettings.remindersEnabled.value) return
        load(context).forEach { scheduleAt(context, it, ACTION_FIRE, nextTrigger(it.hora)) }
    }

    fun isScheduled(context: Context, dose: Dose): Boolean = load(context).any { it.key == dose.key }

    // ---------------------------------------------------------------- agendar / cancelar

    fun nextTrigger(hora: String, after: Long = System.currentTimeMillis()): Long {
        val min = hora.toMinutesOfDay() ?: 0
        val cal = Calendar.getInstance().apply {
            timeInMillis = after
            set(Calendar.HOUR_OF_DAY, min / 60)
            set(Calendar.MINUTE, min % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= after) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    fun scheduleAt(context: Context, dose: Dose, action: String, triggerAt: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val show = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, show), doseIntent(context, action, dose))
        } catch (e: SecurityException) {
            android.util.Log.w("VitaCare", "Sem permissão para agendar o alarme", e)
        }
    }

    fun cancel(context: Context, dose: Dose, action: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(doseIntent(context, action, dose))
    }

    fun cancelAll(context: Context, dose: Dose) {
        cancel(context, dose, ACTION_FIRE)
        cancel(context, dose, ACTION_NAG)
        NotificationManagerCompat.from(context).cancel(dose.key.hashCode())
    }

    /** A identidade do PendingIntent é ação + data, por isso cada remédio/hora/ação tem o seu. */
    fun doseIntent(context: Context, action: String, dose: Dose): PendingIntent {
        val intent = Intent(context, DoseReceiver::class.java)
            .setAction(action)
            .setData(Uri.parse("vitacare://dose/${Uri.encode(dose.medId)}/${dose.hora.replace(":", "")}"))
            .putExtra("medId", dose.medId)
            .putExtra("nome", dose.nome)
            .putExtra("dosagem", dose.dosagem)
            .putExtra("hora", dose.hora)
        return PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    // ---------------------------------------------------------------- notificação

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(CHANNEL_ID, "Alarmes dos remédios", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Toca quando é hora de tomar um remédio"
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 600, 300, 600, 300, 600)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
    }

    fun canNotify(context: Context): Boolean {
        val granted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun showNotification(context: Context, dose: Dose) {
        if (!canNotify(context)) return
        ensureChannel(context)

        val open = PendingIntent.getActivity(
            context, dose.key.hashCode(), alarmScreenIntent(context, dose),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val minutos = AppSettings.snoozeMinutes.value
        val detalhe = listOf(dose.nome, dose.dosagem).filter { it.isNotBlank() }.joinToString(" · ")

        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.outline_medication_24)
            .setContentTitle("💊 Hora do remédio")
            .setContentText("$detalhe · às ${dose.hora}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$detalhe\nÀs ${dose.hora}. Carregue em «Já tomei» quando tomar. " +
                        "Se não carregar, volto a avisar daqui a $minutos minutos."
                )
            )
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)       // não se afasta com o dedo: só com "Já tomei" ou "Adiar"
            .setAutoCancel(false)
            .setContentIntent(open)
            .setFullScreenIntent(open, true)
            .addAction(0, "✔ Já tomei", doseIntent(context, ACTION_TAKEN, dose))
            .addAction(0, "⏰ Adiar $minutos min", doseIntent(context, ACTION_SNOOZE, dose))
            .build()
        n.flags = n.flags or Notification.FLAG_INSISTENT // o som repete-se até a pessoa responder

        try {
            NotificationManagerCompat.from(context).notify(dose.key.hashCode(), n)
        } catch (_: SecurityException) {
            // sem permissão de notificações: nada a fazer
        }
    }

    fun alarmScreenIntent(context: Context, dose: Dose): Intent =
        Intent(context, AlarmActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra("medId", dose.medId)
            .putExtra("nome", dose.nome)
            .putExtra("dosagem", dose.dosagem)
            .putExtra("hora", dose.hora)

    /**
     * Hora de tomar: notificação com som (e ecrã inteiro se o telemóvel estiver bloqueado) e,
     * se o Android deixar, abre logo o ecrã do alarme por cima de tudo.
     */
    fun trigger(context: Context, dose: Dose) {
        showNotification(context, dose)
        try {
            context.startActivity(alarmScreenIntent(context, dose))
        } catch (t: Throwable) {
            android.util.Log.w("VitaCare", "O Android não deixou abrir o ecrã do alarme (fica a notificação)", t)
        }
    }

    /** Botão "Testar alarme" das Definições: toca já, sem agendar nada. */
    fun showTest(context: Context) {
        AppSettings.init(context)
        trigger(context, Dose("teste", "Remédio de teste", "", "agora"))
    }

    // ---------------------------------------------------------------- guardar no telemóvel

    private fun load(context: Context): List<Dose> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_DOSES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Dose(o.getString("medId"), o.optString("nome"), o.optString("dosagem"), o.getString("hora"))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun save(context: Context, doses: List<Dose>) {
        val arr = JSONArray()
        doses.forEach {
            arr.put(JSONObject().put("medId", it.medId).put("nome", it.nome).put("dosagem", it.dosagem).put("hora", it.hora))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_DOSES, arr.toString()).apply()
    }
}
